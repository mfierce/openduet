package com.openduet.app.engine

import android.annotation.SuppressLint
import android.app.Presentation
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.ColorDrawable
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Base64
import android.util.DisplayMetrics
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.MimeTypeMap
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.CopyOnWriteArraySet
import kotlin.coroutines.resume

/**
 * Interactive on-device Multi-Tab Browser Agent & Take-Control Host for OpenDuet.
 *
 * Combines patterns adapted from:
 * - Kimi WebBridge (`trusted_click`, `clickAt`, `actionability`, `fillNative`, `hover`,
 *   `selectOption`, Shadow-DOM-piercing `upload`, `file_chooser_intercept`, and per-tab refs)
 * - OpenMinis `HeadlessRenderHost.kt` (off-screen `VirtualDisplay` + `ImageReader` + `Presentation`
 *   GPU compositing with software Canvas fallback and synchronized image acquisition)
 * - OpenDuet `ComputerView` / `LiveScreen` (screenshot capture, saved page frames, control takeover,
 *   cookie persistence via `CookieManager.flush()`, and WebSocket frame streaming)
 */
@SuppressLint("SetJavaScriptEnabled")
class BrowserAgent(private val context: Context) {
    companion object {
        private const val TAG = "BrowserAgent"
        private const val VIEW_WIDTH = 1024
        private const val VIEW_HEIGHT = 640
        private const val STREAM_FPS_DELAY_MS = 180L
        private const val MAX_JS_UPLOAD_BYTES = 6 * 1024 * 1024L

        private val BRIDGE_DOM_HELPERS = """
            window.__odDeepWalk = function(root, cb, seen) {
                if (!root) return;
                seen = seen || new Set();
                if (seen.has(root)) return;
                seen.add(root);
                var list;
                try { list = root.querySelectorAll('*'); } catch (_) { return; }
                for (var i = 0; i < list.length; i++) {
                    var el = list[i];
                    cb(el, root);
                    if (el.shadowRoot) {
                        window.__odDeepWalk(el.shadowRoot, cb, seen);
                    }
                }
            };
            window.__odDeepQuery = function(selector) {
                var found = null;
                window.__odDeepWalk(document, function(el) {
                    if (found) return;
                    try {
                        if (el.matches && el.matches(selector)) found = el;
                    } catch (_) {}
                });
                return found;
            };
            window.__odResolveTarget = function(ref, selector) {
                if (ref) {
                    var clean = String(ref).replace(/^@/, '');
                    if (window.__odRefs) {
                        if (window.__odRefs[clean]) return window.__odRefs[clean];
                        if (window.__odRefs['@' + clean]) return window.__odRefs['@' + clean];
                    }
                    var direct = document.querySelector('[data-od-ref="' + clean.replace(/"/g, '') + '"]');
                    if (direct) return direct;
                    var deep = window.__odDeepQuery('[data-od-ref="' + clean.replace(/"/g, '') + '"]');
                    if (deep) return deep;
                }
                if (selector) {
                    return window.__odDeepQuery(selector);
                }
                return null;
            };
            window.__odIsVisible = function(el) {
                if (!el || !el.isConnected) return false;
                var st = window.getComputedStyle(el);
                if (!st || st.display === 'none' || st.visibility === 'hidden' || parseFloat(st.opacity || '1') === 0) return false;
                var r = el.getBoundingClientRect();
                return r.width > 0 && r.height > 0;
            };
            window.__odLabelOf = function(el) {
                if (!el) return '';
                return (
                    el.getAttribute('aria-label') ||
                    el.getAttribute('placeholder') ||
                    el.getAttribute('title') ||
                    el.innerText ||
                    el.value ||
                    el.name ||
                    ''
                ).replace(/\s+/g, ' ').trim().slice(0, 90);
            };
        """.trimIndent()
    }

    private data class BrowserTab(
        val id: String,
        val webView: WebView,
        @Volatile var url: String = "about:blank",
        @Volatile var title: String = "",
        @Volatile var snapshotCounter: Int = 0,
    )

    private val appContext = context.applicationContext
    private val workspaceRoot = File(appContext.filesDir, "workspace").apply {
        if (!exists()) mkdirs()
    }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val actionMutex = Mutex()

    private val tabs = LinkedHashMap<String, BrowserTab>()
    private var tabSequence = 0
    @Volatile private var activeTabId: String = ""
    @Volatile private var webView: WebView? = null
    @Volatile private var currentUrl: String = "about:blank"
    @Volatile private var currentTitle: String = ""
    @Volatile private var lastScreenshotBase64: String = ""
    @Volatile private var lastJpegBase64: String = ""
    @Volatile private var lastCaptureAt: String = OpenDuetDatabase.nowIso()

    // VirtualDisplay + ImageReader off-screen GPU render host
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var presentation: Presentation? = null
    private var hostContainer: FrameLayout? = null
    private val imageLock = Any()
    @Volatile private var gpuLatestImage: Image? = null
    @Volatile private var gpuFrameCount: Long = 0
    @Volatile private var activeNavigateToolCallId: String? = null
    private val savedFrames = LinkedHashMap<String, Triple<String, String, String>>(48, 0.75f, true)

    // File chooser interception & pending upload callback state (Kimi WebBridge pattern)
    @Volatile private var fileChooserInterceptEnabled: Boolean = false
    @Volatile private var queuedInterceptUris: List<Uri> = emptyList()
    @Volatile private var queuedInterceptConsumed: Boolean = false
    @Volatile private var pendingFileChooserCallback: ValueCallback<Array<Uri>>? = null

    // Control / Takeover & Secret state matching OpenDuet ControlState contract
    private val controlLock = Any()
    @Volatile private var controlHolder: String = "bot" // "bot" | "human"
    @Volatile private var controlRequestId: String? = null
    @Volatile private var controlReason: String? = null
    @Volatile private var controlRequested: Boolean = false
    @Volatile private var controlStatus: String? = null // "waiting" | "taken" | "completed" | "cancelled"
    @Volatile private var secretWantedLabel: String? = null
    @Volatile private var humanTakeoverWaiter: CompletableDeferred<Unit>? = null

    private val streamListeners = CopyOnWriteArraySet<(String) -> Unit>()
    private var streamCastJob: Job? = null

    private suspend fun <T> onMain(block: () -> T): T = suspendCancellableCoroutine { cont ->
        if (Looper.myLooper() == Looper.getMainLooper()) {
            try {
                cont.resume(block())
            } catch (t: Throwable) {
                cont.cancel(t)
            }
        } else {
            mainHandler.post {
                if (!cont.isActive) return@post
                try {
                    cont.resume(block())
                } catch (t: Throwable) {
                    cont.cancel(t)
                }
            }
        }
    }

    private fun createTabOnMain(): BrowserTab {
        val tabId = "tab_${++tabSequence}"
        lateinit var tabRef: BrowserTab
        ensureOffscreenHostOnMain()
        val wvContext = presentation?.context ?: appContext
        val createdView = try {
            WebView(wvContext)
        } catch (_: Throwable) {
            WebView(appContext)
        }
        val wv = createdView.apply {
            layoutParams = ViewGroup.LayoutParams(VIEW_WIDTH, VIEW_HEIGHT)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = false
                builtInZoomControls = false
                displayZoomControls = false
                allowFileAccess = true
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                userAgentString = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
            }
            setInitialScale(100)
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            webChromeClient = object : WebChromeClient() {
                override fun onReceivedTitle(view: WebView?, title: String?) {
                    if (!title.isNullOrBlank()) {
                        tabRef.title = title
                        if (activeTabId == tabRef.id) currentTitle = title
                    }
                }

                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?,
                ): Boolean {
                    if (filePathCallback == null) return false
                    val queued = queuedInterceptUris
                    if (queued.isNotEmpty()) {
                        queuedInterceptUris = emptyList()
                        queuedInterceptConsumed = true
                        filePathCallback.onReceiveValue(queued.toTypedArray())
                        Log.d(TAG, "Supplied ${queued.size} workspace file(s) via intercepted chooser")
                        return true
                    }
                    if (fileChooserInterceptEnabled) {
                        queuedInterceptConsumed = true
                        filePathCallback.onReceiveValue(null)
                        Log.d(TAG, "Suppressed native file picker via file_chooser_intercept")
                        return true
                    }
                    pendingFileChooserCallback?.onReceiveValue(null)
                    pendingFileChooserCallback = filePathCallback
                    return true
                }
            }
            webViewClient = buildTabClient(tabId, null)
            measure(
                View.MeasureSpec.makeMeasureSpec(VIEW_WIDTH, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(VIEW_HEIGHT, View.MeasureSpec.EXACTLY),
            )
            layout(0, 0, VIEW_WIDTH, VIEW_HEIGHT)
        }
        tabRef = BrowserTab(id = tabId, webView = wv)
        tabs[tabId] = tabRef
        return tabRef
    }

    private fun buildTabClient(tabId: String, pageFinished: CompletableDeferred<Unit>?): WebViewClient {
        return object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val scheme = request?.url?.scheme?.lowercase() ?: ""
                return scheme != "http" && scheme != "https" && scheme != "about" && scheme != "data"
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                val tab = tabs[tabId]
                if (!url.isNullOrBlank()) {
                    tab?.url = url
                    if (activeTabId == tabId) currentUrl = url
                }
                view?.title?.takeIf { it.isNotBlank() }?.let { t ->
                    tab?.title = t
                    if (activeTabId == tabId) currentTitle = t
                }
                flushCookiesQuietly()
                pageFinished?.complete(Unit)
                if (activeTabId == tabId) scheduleFrameCapture()
            }
        }
    }

    private fun flushCookiesQuietly() {
        try {
            CookieManager.getInstance().flush()
        } catch (_: Throwable) {}
    }

    private suspend fun ensureWebView(): WebView = onMain {
        val current = tabs[activeTabId]
        if (current != null) {
            webView = current.webView
            attachToOffscreenHost(current.webView)
            return@onMain current.webView
        }
        val created = createTabOnMain()
        activeTabId = created.id
        webView = created.webView
        attachToOffscreenHost(created.webView)
        created.webView
    }

    private fun ensureOffscreenHostOnMain() {
        try {
            if (hostContainer != null) return
            val reader = ImageReader.newInstance(VIEW_WIDTH, VIEW_HEIGHT, PixelFormat.RGBA_8888, 4)
            reader.setOnImageAvailableListener({ r ->
                val img = try { r.acquireLatestImage() } catch (_: Throwable) { null } ?: return@setOnImageAvailableListener
                synchronized(imageLock) {
                    try { gpuLatestImage?.close() } catch (_: Throwable) {}
                    gpuLatestImage = img
                    gpuFrameCount++
                }
            }, mainHandler)
            imageReader = reader
            val dm = appContext.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
            val vd = dm.createVirtualDisplay(
                "openduet_browser_vd",
                VIEW_WIDTH,
                VIEW_HEIGHT,
                DisplayMetrics.DENSITY_MEDIUM,
                reader.surface,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY,
            )
            virtualDisplay = vd
            val pres = Presentation(
                appContext,
                vd.display,
                android.R.style.Theme_NoTitleBar_Fullscreen,
            )
            val presCtx = pres.context
            val frame = FrameLayout(presCtx).apply {
                setBackgroundColor(Color.WHITE)
                layoutParams = ViewGroup.LayoutParams(VIEW_WIDTH, VIEW_HEIGHT)
            }
            pres.apply {
                window?.apply {
                    requestFeature(Window.FEATURE_NO_TITLE)
                    setBackgroundDrawable(ColorDrawable(Color.WHITE))
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        setDecorFitsSystemWindows(false)
                    }
                    addFlags(
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    )
                    decorView.setPadding(0, 0, 0, 0)
                }
                setContentView(frame, ViewGroup.LayoutParams(VIEW_WIDTH, VIEW_HEIGHT))
                show()
                window?.apply {
                    setLayout(VIEW_WIDTH, VIEW_HEIGHT)
                    setGravity(Gravity.TOP or Gravity.START)
                    attributes = attributes?.apply {
                        width = VIEW_WIDTH
                        height = VIEW_HEIGHT
                        x = 0
                        y = 0
                        gravity = Gravity.TOP or Gravity.START
                        dimAmount = 0f
                    }
                    decorView.setPadding(0, 0, 0, 0)
                }
            }
            presentation = pres
            hostContainer = frame
        } catch (t: Throwable) {
            Log.w(TAG, "Offscreen Presentation setup unavailable, using software bitmap fallback: ${t.message}")
        }
    }

    private fun attachToOffscreenHost(wv: WebView) {
        try {
            ensureOffscreenHostOnMain()
            val host = hostContainer ?: return
            for (i in 0 until host.childCount) {
                val child = host.getChildAt(i)
                if (child !== wv) {
                    host.removeView(child)
                }
            }
            if (wv.parent !== host) {
                (wv.parent as? ViewGroup)?.removeView(wv)
                host.addView(wv, FrameLayout.LayoutParams(VIEW_WIDTH, VIEW_HEIGHT))
            }
            wv.measure(
                View.MeasureSpec.makeMeasureSpec(VIEW_WIDTH, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(VIEW_HEIGHT, View.MeasureSpec.EXACTLY),
            )
            wv.layout(0, 0, VIEW_WIDTH, VIEW_HEIGHT)
        } catch (t: Throwable) {
            Log.w(TAG, "Offscreen host attach failed: ${t.message}")
        }
    }

    private fun scheduleFrameCapture() {
        scope.launch {
            delay(180)
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
        }
    }

    private suspend fun awaitBotControl() {
        val waiter = synchronized(controlLock) {
            if (controlHolder == "human") humanTakeoverWaiter else null
        } ?: return
        withTimeoutOrNull(180_000L) { waiter.await() }
    }

    private fun normalizeUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        return when {
            trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true) -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=${java.net.URLEncoder.encode(trimmed, "UTF-8")}"
        }
    }

    // ─── Multi-Tab Management (Kimi WebBridge browserActions & snapshot-refs) ─

    suspend fun listTabs(): JSONObject = onMain {
        ensureWebViewSync()
        val arr = JSONArray()
        for ((id, tab) in tabs) {
            arr.put(
                JSONObject().apply {
                    put("tabId", id)
                    put("url", tab.url)
                    put("title", tab.title)
                    put("active", id == activeTabId)
                },
            )
        }
        JSONObject().apply {
            put("ok", true)
            put("activeTabId", activeTabId)
            put("total", arr.length())
            put("tabs", arr)
        }
    }

    private fun ensureWebViewSync(): WebView {
        tabs[activeTabId]?.let { return it.webView }
        val created = createTabOnMain()
        activeTabId = created.id
        webView = created.webView
        attachToOffscreenHost(created.webView)
        return created.webView
    }

    suspend fun openTab(rawUrl: String? = null): JSONObject {
        awaitBotControl()
        val newId = actionMutex.withLock {
            onMain {
                val created = createTabOnMain()
                activeTabId = created.id
                webView = created.webView
                currentUrl = created.url
                currentTitle = created.title
                attachToOffscreenHost(created.webView)
                created.id
            }
        }
        return if (!rawUrl.isNullOrBlank()) {
            navigate(rawUrl).put("tabId", newId)
        } else {
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
            JSONObject().put("ok", true).put("tabId", newId).put("url", currentUrl).put("title", currentTitle)
        }
    }

    suspend fun switchTab(tabId: String): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            val info = onMain {
                val target = tabs[tabId] ?: return@onMain null
                activeTabId = target.id
                webView = target.webView
                currentUrl = target.url
                currentTitle = target.title
                attachToOffscreenHost(target.webView)
                Triple(target.id, target.url, target.title)
            } ?: return@withLock JSONObject().put("ok", false).put("error", "Unknown tabId: $tabId")
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
            JSONObject().apply {
                put("ok", true)
                put("tabId", info.first)
                put("url", info.second)
                put("title", info.third)
            }
        }
    }

    suspend fun closeTab(tabId: String): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            val res = onMain {
                if (tabs.size <= 1) {
                    return@onMain JSONObject().put("ok", false).put("error", "Cannot close the last open tab")
                }
                val removed = tabs.remove(tabId)
                    ?: return@onMain JSONObject().put("ok", false).put("error", "Unknown tabId: $tabId")
                removed.webView.destroy()
                val next = tabs.values.last()
                activeTabId = next.id
                webView = next.webView
                currentUrl = next.url
                currentTitle = next.title
                attachToOffscreenHost(next.webView)
                JSONObject().put("ok", true).put("closedTabId", tabId).put("activeTabId", next.id).put("url", next.url)
            }
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
            res
        }
    }

    // ─── Bot Browser Actions ──────────────────────────────────────────────────

    suspend fun navigate(rawUrl: String, toolCallId: String? = null): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            if (!toolCallId.isNullOrBlank()) {
                activeNavigateToolCallId = toolCallId
            }
            val normalized = normalizeUrl(rawUrl)
            val pageFinished = CompletableDeferred<Unit>()
            val wv = ensureWebView()
            val tabId = activeTabId
            onMain {
                wv.webViewClient = buildTabClient(tabId, pageFinished)
                currentUrl = normalized
                tabs[tabId]?.url = normalized
                wv.loadUrl(normalized)
            }
            withTimeoutOrNull(14_000L) { pageFinished.await() }
            delay(850)
            val info = evalJs(
                wv,
                """
                (function() {
                    var text = (document.body && (document.body.innerText || document.body.textContent) || '')
                        .replace(/\n{3,}/g, '\n\n')
                        .trim();
                    if (text.length > 12000) text = text.substring(0, 12000) + '\n...[truncated]';
                    return JSON.stringify({ url: location.href || '', title: document.title || '', text: text });
                })()
                """.trimIndent(),
            )
            val parsed = try { JSONObject(info) } catch (_: Throwable) { JSONObject() }
            currentUrl = parsed.optString("url").ifBlank { currentUrl }
            currentTitle = parsed.optString("title").ifBlank { currentTitle }
            tabs[tabId]?.let {
                it.url = currentUrl
                it.title = currentTitle
            }
            val pageText = parsed.optString("text")
            flushCookiesQuietly()
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
            if (!toolCallId.isNullOrBlank() && lastScreenshotBase64.isNotBlank()) {
                synchronized(savedFrames) {
                    savedFrames[toolCallId] = Triple(currentUrl, currentTitle, lastScreenshotBase64)
                    while (savedFrames.size > 40) {
                        val oldest = savedFrames.keys.iterator().next()
                        savedFrames.remove(oldest)
                    }
                }
            }
            JSONObject().apply {
                put("ok", true)
                put("tabId", tabId)
                put("url", currentUrl)
                put("title", currentTitle)
                put("text", pageText)
            }
        }
    }

    suspend fun readPage(): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            val wv = ensureWebView()
            val js = """
                (function() {
                    var title = document.title || '';
                    var url = location.href || '';
                    var text = (document.body && (document.body.innerText || document.body.textContent) || '')
                        .replace(/\n{3,}/g, '\n\n')
                        .trim();
                    if (text.length > 14000) text = text.substring(0, 14000) + '\n...[truncated]';
                    var links = Array.from(document.querySelectorAll('a[href]')).slice(0, 25).map(function(a) {
                        return { text: (a.innerText || '').trim().slice(0, 80), href: a.href };
                    });
                    return JSON.stringify({ url: url, title: title, text: text, links: links });
                })()
            """.trimIndent()
            val raw = evalJs(wv, js)
            val obj = try { JSONObject(raw) } catch (_: Throwable) { JSONObject().put("text", raw) }
            currentUrl = obj.optString("url").ifBlank { currentUrl }
            currentTitle = obj.optString("title").ifBlank { currentTitle }
            obj.put("ok", true).put("tabId", activeTabId)
        }
    }

    suspend fun snapshot(): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            val wv = ensureWebView()
            val tab = tabs[activeTabId]
            val snapId = ((tab?.snapshotCounter ?: 0) + 1).also { tab?.snapshotCounter = it }
            val js = """
                (function(sid) {
                    $BRIDGE_DOM_HELPERS
                    window.__odSnapId = sid;
                    window.__odRefs = {};
                    var interactiveSel = 'a, button, input, textarea, select, summary, [role="button"], [role="link"], [role="textbox"], [role="checkbox"], [role="radio"], [role="option"], [role="tab"], [role="menuitem"], [role="combobox"], [contenteditable="true"], [onclick]';
                    var elements = [];
                    var counter = 0;
                    window.__odDeepWalk(document, function(el) {
                        if (counter >= 100) return;
                        if (!el.matches || !el.matches(interactiveSel)) return;
                        var tag = (el.tagName || '').toLowerCase();
                        var isFile = tag === 'input' && el.type === 'file';
                        var rect = el.getBoundingClientRect();
                        var st = window.getComputedStyle(el);
                        if (!isFile && (rect.width < 4 || rect.height < 4 || st.display === 'none' || st.visibility === 'hidden' || parseFloat(st.opacity || '1') === 0)) return;
                        if (!isFile && (rect.bottom < -40 || rect.top > window.innerHeight + 100)) return;
                        var ref = 'e' + (++counter);
                        el.setAttribute('data-od-ref', ref);
                        window.__odRefs[ref] = el;
                        window.__odRefs['@' + ref] = el;
                        var role = el.getAttribute('role') || (tag === 'a' ? 'link' : (tag === 'input' || tag === 'textarea' ? 'textbox' : tag));
                        var name = window.__odLabelOf(el);
                        elements.push({
                            ref: ref,
                            role: role,
                            tag: tag,
                            name: name,
                            type: el.type || null,
                            disabled: !!(el.disabled || el.getAttribute('aria-disabled') === 'true'),
                            value: (el.type === 'password' ? '***' : (el.value || '').slice(0, 60)),
                            x: Math.round(rect.left + rect.width / 2),
                            y: Math.round(rect.top + rect.height / 2)
                        });
                    });
                    var bodyText = (document.body && document.body.innerText || '').replace(/\s+/g, ' ').trim().slice(0, 3500);
                    return JSON.stringify({
                        snapshotId: sid,
                        url: location.href,
                        title: document.title || '',
                        scrollY: Math.round(window.scrollY || 0),
                        viewportWidth: window.innerWidth,
                        viewportHeight: window.innerHeight,
                        textExcerpt: bodyText,
                        elements: elements
                    });
                })($snapId)
            """.trimIndent()
            val raw = evalJs(wv, js)
            val obj = try { JSONObject(raw) } catch (_: Throwable) { JSONObject().put("raw", raw) }
            currentUrl = obj.optString("url").ifBlank { currentUrl }
            currentTitle = obj.optString("title").ifBlank { currentTitle }
            tabs[activeTabId]?.let {
                it.url = currentUrl
                it.title = currentTitle
            }
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
            obj.put("ok", true).put("tabId", activeTabId)
        }
    }

    suspend fun clickRef(ref: String, snapshotId: Int? = null, force: Boolean = false): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            val wv = ensureWebView()
            val qRef = JSONObject.quote(ref)
            val jsLocate = """
                (function() {
                    $BRIDGE_DOM_HELPERS
                    var el = window.__odResolveTarget($qRef, null);
                    if (!el || !el.isConnected) {
                        return JSON.stringify({ ok: false, staleRefs: true, error: 'Stale or missing ref: ' + $qRef });
                    }
                    el.scrollIntoView({ behavior: 'instant', block: 'center', inline: 'center' });
                    var r = el.getBoundingClientRect();
                    if (r.width <= 0 || r.height <= 0 || !window.__odIsVisible(el)) {
                        return JSON.stringify({ ok: false, error: 'ELEMENT_NOT_VISIBLE: ' + $qRef });
                    }
                    if (el.disabled || el.getAttribute('aria-disabled') === 'true') {
                        return JSON.stringify({ ok: false, error: 'ELEMENT_DISABLED: ' + $qRef });
                    }
                    var cx = r.left + r.width / 2;
                    var cy = r.top + r.height / 2;
                    var root = el.getRootNode ? el.getRootNode() : document;
                    var top = (root && root.elementFromPoint ? root : document).elementFromPoint(cx, cy);
                    var hitOk = !top || top === el || el.contains(top) || top.contains(el);
                    var coverDesc = top ? ((top.tagName || '').toLowerCase() + ' ' + window.__odLabelOf(top)).trim() : '';
                    return JSON.stringify({
                        ok: true,
                        x: cx,
                        y: cy,
                        vw: window.innerWidth || $VIEW_WIDTH,
                        vh: window.innerHeight || $VIEW_HEIGHT,
                        hitOk: !!hitOk,
                        coverDesc: coverDesc,
                        tag: (el.tagName || '').toLowerCase(),
                        role: el.getAttribute('role') || (el.tagName || '').toLowerCase(),
                        name: window.__odLabelOf(el),
                        beforeUrl: location.href
                    });
                })()
            """.trimIndent()
            val res = try { JSONObject(evalJs(wv, jsLocate)) } catch (_: Throwable) { JSONObject() }
            if (!res.optBoolean("ok", false)) return@withLock res

            if (!res.optBoolean("hitOk", true) && !force) {
                return@withLock JSONObject().apply {
                    put("ok", false)
                    put("covered", true)
                    put("error", "ELEMENT_COVERED: covered by ${res.optString("coverDesc").ifBlank { "overlay" }}. Dismiss overlay or pass force=true.")
                }
            }

            val vw = res.optDouble("vw", VIEW_WIDTH.toDouble()).coerceAtLeast(1.0)
            val vh = res.optDouble("vh", VIEW_HEIGHT.toDouble()).coerceAtLeast(1.0)
            val cssX = res.optDouble("x", 0.0)
            val cssY = res.optDouble("y", 0.0)
            val px = ((cssX / vw) * VIEW_WIDTH).toFloat()
            val py = ((cssY / vh) * VIEW_HEIGHT).toFloat()

            performTrustedTapOrFallback(wv, px, py, cssX, cssY, targetRef = ref)

            delay(600)
            flushCookiesQuietly()
            val after = try { JSONObject(evalJs(wv, "JSON.stringify({url: location.href, title: document.title || ''})")) } catch (_: Throwable) { JSONObject() }
            currentUrl = after.optString("url").ifBlank { currentUrl }
            currentTitle = after.optString("title").ifBlank { currentTitle }
            tabs[activeTabId]?.let {
                it.url = currentUrl
                it.title = currentTitle
            }
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()

            JSONObject().apply {
                put("ok", true)
                put("clicked", ref)
                put("x", cssX.toInt())
                put("y", cssY.toInt())
                put("hit", res.optBoolean("hitOk", true))
                put("element", JSONObject().apply {
                    put("tag", res.optString("tag"))
                    put("role", res.optString("role"))
                    put("name", res.optString("name"))
                })
                put("url", currentUrl)
                put("title", currentTitle)
                put("navigated", currentUrl != res.optString("beforeUrl"))
            }
        }
    }

    /**
     * Kimi WebBridge `clickAt` coordinate click tool with trusted native MotionEvent + MouseEvent fallback.
     */
    suspend fun clickAt(x: Float, y: Float, button: String = "left", clickCount: Int = 1): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            val wv = ensureWebView()
            val dims = try {
                JSONObject(evalJs(wv, "JSON.stringify({vw: window.innerWidth || $VIEW_WIDTH, vh: window.innerHeight || $VIEW_HEIGHT, beforeUrl: location.href})"))
            } catch (_: Throwable) {
                JSONObject().put("vw", VIEW_WIDTH).put("vh", VIEW_HEIGHT)
            }
            val vw = dims.optDouble("vw", VIEW_WIDTH.toDouble()).coerceAtLeast(1.0)
            val vh = dims.optDouble("vh", VIEW_HEIGHT.toDouble()).coerceAtLeast(1.0)
            val px = ((x / vw) * VIEW_WIDTH).toFloat().coerceIn(0f, VIEW_WIDTH.toFloat())
            val py = ((y / vh) * VIEW_HEIGHT).toFloat().coerceIn(0f, VIEW_HEIGHT.toFloat())

            if (button == "left") {
                for (n in 1..clickCount.coerceIn(1, 3)) {
                    performTrustedTapOrFallback(wv, px, py, x.toDouble(), y.toDouble(), clickCount = n)
                    if (n < clickCount) delay(55)
                }
            } else {
                dispatchSyntheticMouseClick(wv, x.toDouble(), y.toDouble(), button, clickCount, targetRef = null)
            }

            delay(500)
            flushCookiesQuietly()
            val info = try {
                JSONObject(
                    evalJs(
                        wv,
                        "(function(){var el=document.elementFromPoint($x,$y);return JSON.stringify({url:location.href,title:document.title||'',tag:el?(el.tagName||'').toLowerCase():'',text:el?(el.innerText||el.value||'').trim().slice(0,100):''});})()",
                    ),
                )
            } catch (_: Throwable) { JSONObject() }
            currentUrl = info.optString("url").ifBlank { currentUrl }
            currentTitle = info.optString("title").ifBlank { currentTitle }
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()

            JSONObject().apply {
                put("ok", true)
                put("x", x.toInt())
                put("y", y.toInt())
                put("button", button)
                put("tag", info.optString("tag"))
                put("text", info.optString("text"))
                put("url", currentUrl)
            }
        }
    }

    /**
     * Kimi WebBridge `hover` tool dispatching pointerover/mouseover/mouseenter/mousemove.
     */
    suspend fun hover(ref: String? = null, selector: String? = null): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            val wv = ensureWebView()
            val qRef = if (ref != null) JSONObject.quote(ref) else "null"
            val qSel = if (selector != null) JSONObject.quote(selector) else "null"
            val raw = evalJs(
                wv,
                """
                (function() {
                    $BRIDGE_DOM_HELPERS
                    var el = window.__odResolveTarget($qRef, $qSel);
                    if (!el || !el.isConnected) return JSON.stringify({ ok: false, error: 'Target not found for hover' });
                    el.scrollIntoView({ behavior: 'instant', block: 'center', inline: 'center' });
                    var r = el.getBoundingClientRect();
                    var cx = r.left + r.width / 2, cy = r.top + r.height / 2;
                    ['pointerover', 'mouseover', 'mouseenter', 'mousemove'].forEach(function(type) {
                        el.dispatchEvent(new MouseEvent(type, { bubbles: type !== 'mouseenter', cancelable: true, clientX: cx, clientY: cy, view: window }));
                    });
                    return JSON.stringify({ ok: true, tag: (el.tagName || '').toLowerCase(), name: window.__odLabelOf(el), x: Math.round(cx), y: Math.round(cy) });
                })()
                """.trimIndent(),
            )
            delay(180)
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
            try { JSONObject(raw) } catch (_: Throwable) { JSONObject().put("ok", true) }
        }
    }

    suspend fun typeIntoRef(
        text: String,
        ref: String? = null,
        clearFirst: Boolean = false,
        submit: Boolean = false,
    ): JSONObject {
        awaitBotControl()
        val res = actionMutex.withLock {
            val wv = ensureWebView()
            val qRef = if (ref != null) JSONObject.quote(ref) else "null"
            val qText = JSONObject.quote(text)
            val js = """
                (function() {
                    $BRIDGE_DOM_HELPERS
                    var el = $qRef ? window.__odResolveTarget($qRef, null) : document.activeElement;
                    if (!el || el === document.body || !el.isConnected) {
                        return JSON.stringify({ ok: false, error: 'Target input element not found' });
                    }
                    el.scrollIntoView({ behavior: 'instant', block: 'center' });
                    el.focus();
                    if (el.isContentEditable || el.getAttribute('contenteditable') === 'true') {
                        if ($clearFirst) {
                            var sel = window.getSelection();
                            sel.removeAllRanges();
                            var range = document.createRange();
                            range.selectNodeContents(el);
                            sel.addRange(range);
                            document.execCommand('insertText', false, $qText);
                        } else {
                            document.execCommand('insertText', false, $qText);
                        }
                        el.dispatchEvent(new InputEvent('input', { bubbles: true, cancelable: true, inputType: 'insertText', data: $qText }));
                        el.dispatchEvent(new Event('change', { bubbles: true, cancelable: true }));
                    } else {
                        var tag = (el.tagName || '').toLowerCase();
                        var proto = tag === 'textarea' ? window.HTMLTextAreaElement.prototype : window.HTMLInputElement.prototype;
                        var setter = Object.getOwnPropertyDescriptor(proto, 'value');
                        if ($clearFirst && el.select) { try { el.select(); } catch (_) {} }
                        var val = $clearFirst ? $qText : ((el.value || '') + $qText);
                        if (setter && setter.set) setter.set.call(el, val); else el.value = val;
                        el.dispatchEvent(new InputEvent('input', { bubbles: true, cancelable: true, inputType: 'insertText', data: $qText }));
                        el.dispatchEvent(new Event('change', { bubbles: true, cancelable: true }));
                    }
                    return JSON.stringify({
                        ok: true,
                        typedLength: $qText.length,
                        element: { role: 'textbox', name: window.__odLabelOf(el) },
                        url: location.href
                    });
                })()
            """.trimIndent()
            val out = try { JSONObject(evalJs(wv, js)) } catch (_: Throwable) { JSONObject().put("ok", true) }
            delay(200)
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
            out
        }
        if (submit && res.optBoolean("ok", true)) {
            pressKey("Enter", ref)
        }
        return res
    }

    /**
     * Kimi WebBridge `selectOption` tool selecting <select> options by value, label, or index.
     */
    suspend fun selectOption(
        ref: String? = null,
        selector: String? = null,
        values: List<String> = emptyList(),
        labels: List<String> = emptyList(),
        indices: List<Int> = emptyList(),
        clear: Boolean = true,
    ): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            val wv = ensureWebView()
            val qRef = if (ref != null) JSONObject.quote(ref) else "null"
            val qSel = if (selector != null) JSONObject.quote(selector) else "null"
            val valsJson = JSONArray(values).toString()
            val lblsJson = JSONArray(labels).toString()
            val idxsJson = JSONArray(indices).toString()
            val raw = evalJs(
                wv,
                """
                (function() {
                    $BRIDGE_DOM_HELPERS
                    var el = window.__odResolveTarget($qRef, $qSel);
                    if (!el || (el.tagName || '').toLowerCase() !== 'select') {
                        return JSON.stringify({ ok: false, error: 'Target <select> element not found' });
                    }
                    if ($clear) {
                        for (var i = 0; i < el.options.length; i++) el.options[i].selected = false;
                    }
                    var matched = 0;
                    var vals = $valsJson, lbls = $lblsJson, idxs = $idxsJson;
                    vals.forEach(function(v) {
                        for (var i = 0; i < el.options.length; i++) {
                            if (el.options[i].value === v) { el.options[i].selected = true; matched++; break; }
                        }
                    });
                    lbls.forEach(function(l) {
                        for (var i = 0; i < el.options.length; i++) {
                            if ((el.options[i].text || '').trim() === l) { el.options[i].selected = true; matched++; break; }
                        }
                    });
                    idxs.forEach(function(idx) {
                        if (el.options[idx]) { el.options[idx].selected = true; matched++; }
                    });
                    el.dispatchEvent(new Event('input', { bubbles: true, cancelable: true }));
                    el.dispatchEvent(new Event('change', { bubbles: true, cancelable: true }));
                    return JSON.stringify({ ok: matched > 0, matched: matched, value: el.value });
                })()
                """.trimIndent(),
            )
            delay(250)
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
            try { JSONObject(raw) } catch (_: Throwable) { JSONObject().put("ok", false) }
        }
    }

    /**
     * Kimi WebBridge `file_chooser_intercept` adapted for Android WebChromeClient.onShowFileChooser.
     */
    fun setFileChooserIntercept(enabled: Boolean): JSONObject {
        fileChooserInterceptEnabled = enabled
        if (!enabled) queuedInterceptUris = emptyList()
        return JSONObject().put("ok", true).put("enabled", enabled)
    }

    /**
     * Kimi WebBridge `upload` adapted for Android WebView: validates files inside workspace,
     * fulfills pending `onShowFileChooser` OR stages intercept & clicks `<input type="file">`,
     * OR populates `input.files` directly via `DataTransfer` JS fallback.
     */
    suspend fun uploadFiles(
        paths: List<String>,
        ref: String? = null,
        selector: String? = null,
    ): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            if (paths.isEmpty()) {
                return@withLock JSONObject().put("ok", false).put("error", "No workspace file paths specified")
            }
            val canonRoot = workspaceRoot.canonicalFile
            val resolvedFiles = ArrayList<File>(paths.size)
            for (p in paths) {
                val rel = p.trim().removePrefix("/")
                val candidate = File(canonRoot, rel).canonicalFile
                if (!candidate.path.startsWith(canonRoot.path + File.separator) || !candidate.exists() || !candidate.isFile) {
                    return@withLock JSONObject()
                        .put("ok", false)
                        .put("refused", true)
                        .put("error", "Workspace file not found or escapes workspace: $p")
                }
                resolvedFiles.add(candidate)
            }

            val uris = resolvedFiles.map { Uri.fromFile(it) }
            val wv = ensureWebView()

            // Path 1: Fulfill an already-open WebChromeClient chooser callback immediately
            val pending = pendingFileChooserCallback
            if (pending != null) {
                pendingFileChooserCallback = null
                onMain { pending.onReceiveValue(uris.toTypedArray()) }
                delay(400)
                captureScreenshotBytes(forceRefresh = true)
                broadcastCurrentFrame()
                return@withLock JSONObject()
                    .put("ok", true)
                    .put("via", "pending_chooser")
                    .put("fileCount", resolvedFiles.size)
            }

            // Path 2: Stage queued URIs and trigger <input type="file"> (light DOM or Shadow DOM)
            val qRef = if (ref != null) JSONObject.quote(ref) else "null"
            val qSel = if (selector != null) JSONObject.quote(selector) else "null"
            queuedInterceptConsumed = false
            queuedInterceptUris = uris

            val locateRes = try {
                JSONObject(
                    evalJs(
                        wv,
                        """
                        (function() {
                            $BRIDGE_DOM_HELPERS
                            var el = window.__odResolveTarget($qRef, $qSel || 'input[type="file"]');
                            if (!el) return JSON.stringify({ found: false });
                            el.scrollIntoView({ behavior: 'instant', block: 'center' });
                            el.click();
                            return JSON.stringify({ found: true, tag: (el.tagName || '').toLowerCase(), type: el.type || '' });
                        })()
                        """.trimIndent(),
                    ),
                )
            } catch (_: Throwable) { JSONObject() }

            if (!locateRes.optBoolean("found", false)) {
                queuedInterceptUris = emptyList()
                return@withLock JSONObject().put("ok", false).put("error", "No <input type=\"file\"> found on page")
            }

            // Wait up to 350ms for WebChromeClient.onShowFileChooser to fire and consume URIs
            var waited = 0
            while (!queuedInterceptConsumed && waited < 350) {
                delay(50)
                waited += 50
            }
            if (queuedInterceptConsumed) {
                queuedInterceptUris = emptyList()
                delay(400)
                captureScreenshotBytes(forceRefresh = true)
                broadcastCurrentFrame()
                return@withLock JSONObject()
                    .put("ok", true)
                    .put("via", "chooser_intercept")
                    .put("fileCount", resolvedFiles.size)
            }

            // Path 3: JS DataTransfer + File fallback (bypasses native chooser if click didn't invoke one)
            queuedInterceptUris = emptyList()
            val totalBytes = resolvedFiles.sumOf { it.length() }
            if (totalBytes > MAX_JS_UPLOAD_BYTES) {
                return@withLock JSONObject().put("ok", false).put("error", "File exceeds 6 MB DataTransfer fallback limit")
            }
            val filesSpec = JSONArray()
            for (f in resolvedFiles) {
                val b64 = Base64.encodeToString(f.readBytes(), Base64.NO_WRAP)
                val ext = f.extension.lowercase()
                val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
                filesSpec.put(JSONObject().put("name", f.name).put("mime", mime).put("b64", b64))
            }
            val dtRes = try {
                JSONObject(
                    evalJs(
                        wv,
                        """
                        (function() {
                            $BRIDGE_DOM_HELPERS
                            var el = window.__odResolveTarget($qRef, $qSel || 'input[type="file"]');
                            if (!el) return JSON.stringify({ ok: false, error: 'Input element lost' });
                            var specs = $filesSpec;
                            var dt = new DataTransfer();
                            for (var i = 0; i < specs.length; i++) {
                                var bin = atob(specs[i].b64);
                                var arr = new Uint8Array(bin.length);
                                for (var j = 0; j < bin.length; j++) arr[j] = bin.charCodeAt(j);
                                dt.items.add(new File([arr], specs[i].name, { type: specs[i].mime }));
                            }
                            el.files = dt.files;
                            el.dispatchEvent(new Event('input', { bubbles: true }));
                            el.dispatchEvent(new Event('change', { bubbles: true }));
                            return JSON.stringify({ ok: true, fileCount: el.files.length });
                        })()
                        """.trimIndent(),
                    ),
                )
            } catch (t: Throwable) {
                JSONObject().put("ok", false).put("error", t.message ?: "Upload injection failed")
            }
            delay(400)
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
            dtRes.put("via", "data_transfer")
        }
    }

    suspend fun pressKey(key: String, ref: String? = null): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            val wv = ensureWebView()
            if (key.equals("BrowserBack", ignoreCase = true) || key.equals("Back", ignoreCase = true)) {
                val wentBack = onMain {
                    if (wv.canGoBack()) {
                        wv.goBack()
                        true
                    } else false
                }
                delay(450)
                captureScreenshotBytes(forceRefresh = true)
                broadcastCurrentFrame()
                return@withLock JSONObject().put("ok", true).put("wentBack", wentBack).put("url", currentUrl)
            }
            val keyCode = when (key.lowercase()) {
                "enter", "return" -> KeyEvent.KEYCODE_ENTER
                "tab" -> KeyEvent.KEYCODE_TAB
                "escape", "esc" -> KeyEvent.KEYCODE_ESCAPE
                "backspace" -> KeyEvent.KEYCODE_DEL
                "arrowdown", "down" -> KeyEvent.KEYCODE_DPAD_DOWN
                "arrowup", "up" -> KeyEvent.KEYCODE_DPAD_UP
                else -> KeyEvent.KEYCODE_UNKNOWN
            }
            val qRef = if (ref != null) JSONObject.quote(ref) else "null"
            val qKey = JSONObject.quote(key)
            val js = """
                (function() {
                    $BRIDGE_DOM_HELPERS
                    var el = ($qRef ? window.__odResolveTarget($qRef, null) : document.activeElement) || document.body;
                    el.focus && el.focus();
                    el.dispatchEvent(new KeyboardEvent('keydown', { key: $qKey, bubbles: true, cancelable: true }));
                    el.dispatchEvent(new KeyboardEvent('keypress', { key: $qKey, bubbles: true, cancelable: true }));
                    if ($qKey.toLowerCase() === 'enter' && el.form) {
                        if (typeof el.form.requestSubmit === 'function') el.form.requestSubmit();
                        else el.form.submit();
                    }
                    el.dispatchEvent(new KeyboardEvent('keyup', { key: $qKey, bubbles: true }));
                    return JSON.stringify({ ok: true, key: $qKey });
                })()
            """.trimIndent()
            evalJs(wv, js)
            if (keyCode != KeyEvent.KEYCODE_UNKNOWN) {
                onMain {
                    wv.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
                    wv.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
                }
            }
            delay(400)
            val after = try { JSONObject(evalJs(wv, "JSON.stringify({url: location.href, title: document.title || ''})")) } catch (_: Throwable) { JSONObject() }
            currentUrl = after.optString("url").ifBlank { currentUrl }
            currentTitle = after.optString("title").ifBlank { currentTitle }
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
            JSONObject().put("ok", true).put("key", key).put("url", currentUrl)
        }
    }

    suspend fun scroll(deltaY: Int): JSONObject {
        awaitBotControl()
        return actionMutex.withLock {
            val wv = ensureWebView()
            val dir = if (deltaY >= 0) BrowserJsScroll.DOWN else BrowserJsScroll.UP
            val amount = kotlin.math.abs(deltaY)
            val raw = evalJs(wv, BrowserJsScroll.script(dir, amount))
            delay(180)
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
            try { JSONObject(raw).put("ok", true) } catch (_: Throwable) { JSONObject().put("ok", true) }
        }
    }

    // ─── Human Take Control & Secret Entry ────────────────────────────────────

    fun getControlStateJson(): JSONObject = synchronized(controlLock) {
        JSONObject().apply {
            put("holder", controlHolder)
            put("transitioning", false)
            put("requested", controlRequested)
            if (controlReason != null) put("reason", controlReason)
            if (secretWantedLabel != null) put("secretWanted", secretWantedLabel)
            put("recoveryRequired", false)
            if (controlRequestId != null) {
                put(
                    "request",
                    JSONObject().apply {
                        put("id", controlRequestId)
                        put("status", controlStatus ?: "waiting")
                        if (controlReason != null) put("reason", controlReason)
                    },
                )
            }
        }
    }

    fun requestHelp(reason: String, requestId: String = OpenDuetDatabase.newId("ctrl")): JSONObject {
        synchronized(controlLock) {
            controlRequested = true
            controlRequestId = requestId
            controlReason = reason
            controlStatus = "waiting"
        }
        return getControlStateJson().put("ok", true)
    }

    fun requestSecret(label: String, ref: String): JSONObject {
        synchronized(controlLock) {
            secretWantedLabel = label
        }
        return getControlStateJson().put("ok", true)
    }

    suspend fun supplyHumanSecret(secretValue: String): JSONObject {
        val label = synchronized(controlLock) { secretWantedLabel } ?: "secret"
        val wv = ensureWebView()
        val qVal = JSONObject.quote(secretValue)
        evalJs(
            wv,
            """
            (function() {
                var el = document.activeElement;
                if (!el || el === document.body) el = document.querySelector('input[type="password"], input:not([type="hidden"])');
                if (!el) return 'none';
                var setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value');
                if (setter && setter.set) setter.set.call(el, $qVal); else el.value = $qVal;
                el.dispatchEvent(new InputEvent('input', { bubbles: true, cancelable: true, inputType: 'insertText', data: $qVal }));
                el.dispatchEvent(new Event('change', { bubbles: true }));
                return 'filled';
            })()
            """.trimIndent(),
        )
        synchronized(controlLock) {
            secretWantedLabel = null
        }
        Log.d(TAG, "Supplied secret directly into page field for $label")
        captureScreenshotBytes(forceRefresh = true)
        broadcastCurrentFrame()
        return JSONObject().put("ok", true)
    }

    fun takeControl(requestId: String? = null): JSONObject {
        synchronized(controlLock) {
            controlHolder = "human"
            controlRequestId = requestId ?: controlRequestId ?: OpenDuetDatabase.newId("ctrl")
            controlRequested = false
            controlStatus = "taken"
            if (humanTakeoverWaiter == null || humanTakeoverWaiter?.isCompleted == true) {
                humanTakeoverWaiter = CompletableDeferred()
            }
        }
        Log.i(TAG, "takeControl -> human (requestId=$controlRequestId)")
        scope.launch {
            ensureWebView()
            captureScreenshotBytes(forceRefresh = true)
            broadcastCurrentFrame()
        }
        startStreamLoop()
        return getControlStateJson()
    }

    fun releaseControl(requestId: String? = null): JSONObject {
        synchronized(controlLock) {
            controlHolder = "bot"
            controlRequested = false
            controlStatus = "completed"
            humanTakeoverWaiter?.complete(Unit)
            humanTakeoverWaiter = null
        }
        Log.i(TAG, "releaseControl -> bot (requestId=$requestId)")
        flushCookiesQuietly()
        return getControlStateJson()
    }

    fun cancelControl(requestId: String? = null): JSONObject {
        synchronized(controlLock) {
            controlHolder = "bot"
            controlRequested = false
            controlReason = null
            controlStatus = "cancelled"
            humanTakeoverWaiter?.complete(Unit)
            humanTakeoverWaiter = null
            secretWantedLabel = null
        }
        Log.i(TAG, "cancelControl -> bot (requestId=$requestId)")
        return getControlStateJson()
    }

    suspend fun handleHumanWsMessage(jsonStr: String) {
        val msg = try { JSONObject(jsonStr) } catch (_: Throwable) { return }
        if (synchronized(controlLock) { controlHolder != "human" }) return
        val wv = ensureWebView()
        when (msg.optString("type")) {
            "mouse" -> {
                val ev = msg.optString("event")
                val x = msg.optDouble("x", 0.0).toFloat()
                val y = msg.optDouble("y", 0.0).toFloat()
                if (ev == "released") {
                    val normX = (x / VIEW_WIDTH).coerceIn(0f, 1f)
                    val normY = (y / VIEW_HEIGHT).coerceIn(0f, 1f)
                    val dims = try {
                        JSONObject(evalJs(wv, "JSON.stringify({vw: window.innerWidth || $VIEW_WIDTH, vh: window.innerHeight || $VIEW_HEIGHT})"))
                    } catch (_: Throwable) { JSONObject() }
                    val cssX = dims.optDouble("vw", VIEW_WIDTH.toDouble()) * normX
                    val cssY = dims.optDouble("vh", VIEW_HEIGHT.toDouble()) * normY
                    performTrustedTapOrFallback(wv, x, y, cssX, cssY)
                    flushCookiesQuietly()
                    scheduleFrameCapture()
                }
            }
            "wheel" -> {
                val dx = msg.optDouble("deltaX", 0.0).toInt()
                val dy = msg.optDouble("deltaY", 0.0).toInt()
                evalJs(wv, "window.scrollBy($dx, $dy)")
                scheduleFrameCapture()
            }
            "text" -> {
                val text = msg.optString("text")
                if (text.isNotEmpty()) humanTypeText(text)
            }
            "key" -> {
                if (msg.optString("event") == "down") {
                    val key = msg.optString("key")
                    val text = msg.optString("text")
                    if (text.isNotEmpty()) {
                        humanTypeText(text)
                    } else if (key.isNotEmpty()) {
                        humanPressKey(key)
                    }
                }
            }
        }
    }

    suspend fun humanNavigate(url: String): JSONObject {
        val normalized = normalizeUrl(url)
        val wv = ensureWebView()
        val tabId = activeTabId
        onMain {
            currentUrl = normalized
            tabs[tabId]?.url = normalized
            wv.loadUrl(normalized)
        }
        delay(800)
        captureScreenshotBytes(forceRefresh = true)
        broadcastCurrentFrame()
        return JSONObject().put("ok", true).put("url", currentUrl)
    }

    suspend fun humanTypeText(text: String): JSONObject {
        val wv = ensureWebView()
        val qText = JSONObject.quote(text)
        evalJs(
            wv,
            """
            (function() {
                var el = document.activeElement;
                if (!el || el === document.body) el = document.querySelector('input:not([type="hidden"]), textarea, [contenteditable="true"]');
                if (!el) return;
                el.focus();
                if (el.isContentEditable) {
                    document.execCommand('insertText', false, $qText);
                } else {
                    var proto = el.tagName === 'TEXTAREA' ? window.HTMLTextAreaElement.prototype : window.HTMLInputElement.prototype;
                    var setter = Object.getOwnPropertyDescriptor(proto, 'value');
                    var val = (el.value || '') + $qText;
                    if (setter && setter.set) setter.set.call(el, val); else el.value = val;
                }
                el.dispatchEvent(new InputEvent('input', { bubbles: true, cancelable: true, inputType: 'insertText', data: $qText }));
                el.dispatchEvent(new Event('change', { bubbles: true, cancelable: true }));
            })()
            """.trimIndent(),
        )
        scheduleFrameCapture()
        return JSONObject().put("ok", true)
    }

    suspend fun humanPressKey(key: String): JSONObject {
        val wv = ensureWebView()
        if (key.equals("BrowserBack", true)) {
            onMain { if (wv.canGoBack()) wv.goBack() }
            scheduleFrameCapture()
            return JSONObject().put("ok", true)
        }
        val qKey = JSONObject.quote(key)
        evalJs(
            wv,
            """
            (function() {
                var el = document.activeElement || document.body;
                if ($qKey.toLowerCase() === 'backspace' && el && typeof el.value === 'string' && el.value.length > 0) {
                    el.value = el.value.slice(0, -1);
                    el.dispatchEvent(new InputEvent('input', { bubbles: true, cancelable: true, inputType: 'deleteContentBackward' }));
                    return;
                }
                el.dispatchEvent(new KeyboardEvent('keydown', { key: $qKey, bubbles: true, cancelable: true }));
                if ($qKey.toLowerCase() === 'enter' && el.form) {
                    if (typeof el.form.requestSubmit === 'function') el.form.requestSubmit(); else el.form.submit();
                }
            })()
            """.trimIndent(),
        )
        scheduleFrameCapture()
        return JSONObject().put("ok", true)
    }

    // ─── Frame Capture & Streaming ────────────────────────────────────────────

    fun registerStreamListener(listener: (String) -> Unit): () -> Unit {
        streamListeners.add(listener)
        if (lastJpegBase64.isNotBlank()) {
            listener(buildWsFrameJson(lastJpegBase64))
        }
        startStreamLoop()
        return {
            streamListeners.remove(listener)
            if (streamListeners.isEmpty()) {
                streamCastJob?.cancel()
                streamCastJob = null
            }
        }
    }

    private fun startStreamLoop() {
        if (streamCastJob?.isActive == true) return
        streamCastJob = scope.launch {
            while (streamListeners.isNotEmpty() || synchronized(controlLock) { controlHolder == "human" }) {
                captureScreenshotBytes(forceRefresh = true)
                broadcastCurrentFrame()
                delay(STREAM_FPS_DELAY_MS)
            }
        }
    }

    private fun broadcastCurrentFrame() {
        val b64 = lastJpegBase64
        if (b64.isBlank() || streamListeners.isEmpty()) return
        val payload = buildWsFrameJson(b64)
        for (listener in streamListeners) {
            try { listener(payload) } catch (_: Throwable) {}
        }
    }

    private fun buildWsFrameJson(jpegB64: String): String = JSONObject().apply {
        put("type", "frame")
        put("data", jpegB64)
        put("width", VIEW_WIDTH)
        put("height", VIEW_HEIGHT)
    }.toString()

    suspend fun getScreenshotJson(): JSONObject {
        if (lastScreenshotBase64.isBlank() && webView != null) {
            captureScreenshotBytes(forceRefresh = true)
        }
        val hasRealPage = currentUrl.isNotBlank() && currentUrl != "about:blank"
        if (!hasRealPage && lastScreenshotBase64.isBlank()) {
            return JSONObject().put("frame", JSONObject.NULL)
        }
        return JSONObject().put(
            "frame",
            JSONObject().apply {
                put("base64", lastScreenshotBase64)
                put("width", VIEW_WIDTH)
                put("height", VIEW_HEIGHT)
                put("capturedAt", lastCaptureAt)
                put("url", currentUrl)
            },
        )
    }

    fun getPageFrameJson(toolCallId: String): JSONObject {
        val cached = synchronized(savedFrames) { savedFrames[toolCallId] }
        if (cached != null) {
            return JSONObject().put(
                "frame",
                JSONObject()
                    .put("url", cached.first)
                    .put("title", cached.second.ifBlank { JSONObject.NULL })
                    .put("frame", cached.third),
            )
        }
        val b64 = lastScreenshotBase64
        val url = currentUrl
        if (url.isNotBlank() && url != "about:blank" && b64.isNotBlank()) {
            return JSONObject().put(
                "frame",
                JSONObject()
                    .put("url", url)
                    .put("title", currentTitle.ifBlank { JSONObject.NULL })
                    .put("frame", b64),
            )
        }
        return JSONObject().put("frame", JSONObject.NULL)
    }

    fun getCurrentPageInfo(): Pair<String, String> = currentUrl to currentTitle

    private suspend fun captureScreenshotBytes(forceRefresh: Boolean = false) {
        val wv = webView ?: return
        if (!forceRefresh && lastScreenshotBase64.isNotBlank()) return

        if (gpuLatestImage == null && forceRefresh) {
            onMain { wv.invalidate() }
            for (attempt in 0 until 9) {
                if (gpuLatestImage != null) break
                delay(50)
            }
        }

        val gpuImg: Image? = synchronized(imageLock) {
            val cur = gpuLatestImage
            gpuLatestImage = null
            cur
        }

        var bmp: Bitmap? = null
        var source = "none"
        if (gpuImg != null) {
            try {
                bmp = imageToBitmap(gpuImg)
                if (bmp != null) source = "gpu"
            } finally {
                try { gpuImg.close() } catch (_: Throwable) {}
            }
        }

        if (bmp == null && gpuFrameCount > 0L && lastScreenshotBase64.isNotBlank()) {
            Log.i(TAG, "captureFrame: keeping previous GPU frame (gpuFrames=$gpuFrameCount)")
            return
        }

        if (bmp == null && gpuFrameCount == 0L) {
            bmp = onMain {
                try {
                    val out = Bitmap.createBitmap(VIEW_WIDTH, VIEW_HEIGHT, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(out)
                    canvas.drawColor(Color.WHITE)
                    wv.draw(canvas)
                    out
                } catch (_: Throwable) {
                    null
                }
            }
            if (bmp != null) source = "sw"
        }

        if (bmp != null) {
            val wvMetrics = onMain {
                val dec = presentation?.window?.decorView?.let { "${it.left},${it.top},${it.width}x${it.height}" } ?: "none"
                "wv=${wv.width}x${wv.height} pos=(${wv.left},${wv.top}) decor=$dec"
            }
            withContext(Dispatchers.Default) {
                val stepX = (bmp.width / 16).coerceAtLeast(1)
                val stepY = (bmp.height / 10).coerceAtLeast(1)
                var nonWhite = 0
                var y = stepY / 2
                while (y < bmp.height) {
                    var x = stepX / 2
                    while (x < bmp.width) {
                        if ((bmp.getPixel(x, y) and 0x00FFFFFF) != 0x00FFFFFF) {
                            nonWhite++
                        }
                        x += stepX
                    }
                    y += stepY
                }
                Log.i(TAG, "captureFrame: src=$source gpuFrames=$gpuFrameCount nonWhite=$nonWhite/160 $wvMetrics")

                val pngOut = ByteArrayOutputStream()
                bmp.compress(Bitmap.CompressFormat.PNG, 85, pngOut)
                lastScreenshotBase64 = Base64.encodeToString(pngOut.toByteArray(), Base64.NO_WRAP)

                val jpgOut = ByteArrayOutputStream()
                bmp.compress(Bitmap.CompressFormat.JPEG, 72, jpgOut)
                lastJpegBase64 = Base64.encodeToString(jpgOut.toByteArray(), Base64.NO_WRAP)

                lastCaptureAt = OpenDuetDatabase.nowIso()
                val activeNavId = activeNavigateToolCallId
                if (!activeNavId.isNullOrBlank() && lastScreenshotBase64.isNotBlank() && currentUrl != "about:blank") {
                    synchronized(savedFrames) {
                        savedFrames[activeNavId] = Triple(currentUrl, currentTitle, lastScreenshotBase64)
                    }
                }
                bmp.recycle()
            }
        }
    }

    private fun imageToBitmap(image: Image): Bitmap? {
        return try {
            val plane = image.planes[0]
            val buffer = plane.buffer
            buffer.rewind()
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride
            val rowPadding = rowStride - pixelStride * image.width
            val full = Bitmap.createBitmap(
                image.width + rowPadding / pixelStride,
                image.height,
                Bitmap.Config.ARGB_8888,
            )
            full.copyPixelsFromBuffer(buffer)
            if (rowPadding == 0) full else Bitmap.createBitmap(full, 0, 0, image.width, image.height).also { full.recycle() }
        } catch (_: Throwable) {
            null
        }
    }

    // ─── Unified Trusted Mouse Simulation & WebBridge Fallback ────────────────

    private suspend fun performTrustedTapOrFallback(
        wv: WebView,
        px: Float,
        py: Float,
        cssX: Double,
        cssY: Double,
        targetRef: String? = null,
        clickCount: Int = 1,
    ) {
        val qRef = if (targetRef != null) JSONObject.quote(targetRef) else "null"
        // Arm a single-shot trusted click probe + capture URL before native tap
        val beforeHref = evalJs(wv, """
            (function() {
                $BRIDGE_DOM_HELPERS
                window.__odTrustedClickHit = false;
                if (!window.__odClickProbeArmed) {
                    window.__odClickProbeArmed = true;
                    document.addEventListener('click', function() {
                        window.__odTrustedClickHit = true;
                    }, true);
                }
                var el = $qRef ? window.__odResolveTarget($qRef, null) : document.elementFromPoint($cssX, $cssY);
                if (el) {
                    ['pointerover', 'mouseover', 'mouseenter', 'mousemove'].forEach(function(ev) {
                        el.dispatchEvent(new MouseEvent(ev, { bubbles: ev !== 'mouseenter', cancelable: true, clientX: $cssX, clientY: $cssY, view: window }));
                    });
                }
                return location.href;
            })()
        """.trimIndent())
        dispatchTouchTap(wv, px, py)
        delay(95)
        val probe = evalJs(wv, "JSON.stringify({hit: !!window.__odTrustedClickHit, href: location.href})")
        val probeObj = try { JSONObject(probe) } catch (_: Throwable) { JSONObject() }
        val navigated = beforeHref.isNotBlank() && probeObj.optString("href").let { it.isNotBlank() && it != beforeHref }
        val gotTrusted = probeObj.optBoolean("hit", false) || navigated
        if (!gotTrusted) {
            dispatchSyntheticMouseClick(wv, cssX, cssY, "left", clickCount, targetRef)
        }
    }

    private suspend fun dispatchSyntheticMouseClick(
        wv: WebView,
        cssX: Double,
        cssY: Double,
        button: String,
        clickCount: Int,
        targetRef: String?,
    ) {
        val btnNum = when (button) {
            "right" -> 2
            "middle" -> 1
            else -> 0
        }
        val qRef = if (targetRef != null) JSONObject.quote(targetRef) else "null"
        evalJs(
            wv,
            """
            (function() {
                $BRIDGE_DOM_HELPERS
                var el = $qRef ? window.__odResolveTarget($qRef, null) : document.elementFromPoint($cssX, $cssY);
                var target = el || document;
                var init = {
                    bubbles: true, cancelable: true, view: window,
                    clientX: $cssX, clientY: $cssY,
                    screenX: (window.screenX || 0) + $cssX,
                    screenY: (window.screenY || 0) + $cssY,
                    button: $btnNum
                };
                target.dispatchEvent(new MouseEvent('mousemove', Object.assign({}, init, { detail: 0 })));
                target.dispatchEvent(new MouseEvent('mousedown', Object.assign({}, init, { detail: $clickCount })));
                target.dispatchEvent(new MouseEvent('mouseup', Object.assign({}, init, { detail: $clickCount })));
                if ($btnNum === 2) {
                    target.dispatchEvent(new MouseEvent('contextmenu', Object.assign({}, init, { detail: $clickCount })));
                } else {
                    target.dispatchEvent(new MouseEvent('click', Object.assign({}, init, { detail: $clickCount })));
                    if (el && el.click) el.click();
                }
                if (el && el.focus) el.focus();
            })()
            """.trimIndent(),
        )
    }

    private suspend fun dispatchTouchTap(wv: WebView, x: Float, y: Float) {
        onMain {
            val downTime = SystemClock.uptimeMillis()
            val down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0)
            val up = MotionEvent.obtain(downTime, downTime + 45, MotionEvent.ACTION_UP, x, y, 0)
            wv.dispatchTouchEvent(down)
            wv.dispatchTouchEvent(up)
            down.recycle()
            up.recycle()
        }
    }

    private suspend fun evalJs(wv: WebView, script: String): String = suspendCancellableCoroutine { cont ->
        mainHandler.post {
            wv.evaluateJavascript(script) { value ->
                if (!cont.isActive) return@evaluateJavascript
                val decoded = decodeEvaluateJavascriptResult(value)
                cont.resume(decoded)
            }
        }
    }

    private fun decodeEvaluateJavascriptResult(raw: String?): String {
        if (raw == null || raw == "null") return ""
        return if (raw.startsWith("\"") && raw.endsWith("\"")) {
            try {
                JSONObject("{\"v\":$raw}").optString("v")
            } catch (_: Throwable) {
                raw.trim('"')
            }
        } else {
            raw
        }
    }
}

private object BrowserJsScroll {
    const val DOWN = "down"
    const val UP = "up"

    fun script(direction: String, amount: Int): String {
        val pixels = if (direction == DOWN) amount else -amount
        return """
            (function() {
                var before = window.scrollY;
                window.scrollBy(0, $pixels);
                if (window.scrollY !== before) {
                    return JSON.stringify({ scrolled: true, scrollY: window.scrollY, scrollHeight: document.body.scrollHeight });
                }
                var best = null, bestArea = 0;
                document.querySelectorAll('*').forEach(function(el) {
                    var oy = getComputedStyle(el).overflowY;
                    if ((oy === 'auto' || oy === 'scroll') && el.scrollHeight > el.clientHeight + 5) {
                        var area = el.clientWidth * el.clientHeight;
                        if (area > bestArea) { best = el; bestArea = area; }
                    }
                });
                if (best) { best.scrollBy(0, $pixels); return JSON.stringify({ scrolled: true, scrollTop: best.scrollTop }); }
                document.documentElement.scrollTop += $pixels;
                return JSON.stringify({ scrolled: true, scrollTop: document.documentElement.scrollTop });
            })()
        """.trimIndent()
    }
}
