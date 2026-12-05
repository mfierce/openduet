package com.hermes.android.app.data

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
import android.media.ImageReader
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.util.DisplayMetrics
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import com.hermes.android.core.tools.BrowserBackend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import kotlin.coroutines.resume

data class BrowserPreviewState(
    val url: String = "about:blank",
    val title: String = "",
    val lastScreenshotBitmap: Bitmap? = null,
    val lastUpdatedMs: Long = 0L,
)

/**
 * Serverless on-device Headless Browser Backend adapted from OpenMinis (`HeadlessRenderHost.kt` +
 * `BrowserUseJS.kt`) and OpenDuet (`BrowserAgent.kt`):
 * Renders an off-screen Android `WebView` into a `VirtualDisplay` + `ImageReader` + `Presentation`
 * (with software `Canvas` fallback), assigns `@e1`, `@e2` Shadow-DOM-piercing refs, supports
 * click/type/JS evaluation, and publishes live screenshots for the Compose UI preview sheet.
 */
@SuppressLint("SetJavaScriptEnabled")
class AndroidBrowserAgent(context: Context) : BrowserBackend {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val mutex = Mutex()

    private var webView: WebView? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var presentation: Presentation? = null
    private var lastGpuBitmap: Bitmap? = null

    private val _preview = MutableStateFlow(BrowserPreviewState())
    val preview: StateFlow<BrowserPreviewState> = _preview.asStateFlow()

    override val isAvailable: Boolean = true

    companion object {
        private const val WIDTH = 1024
        private const val HEIGHT = 640

        private fun isBlockedNavigationUrl(rawUrl: String): Boolean {
            if (rawUrl == "about:blank") return false
            val uri = runCatching { java.net.URI(rawUrl.trim()) }.getOrNull() ?: return true
            val scheme = uri.scheme?.lowercase() ?: return true
            if (scheme != "http" && scheme != "https") return true
            val host = uri.host?.lowercase() ?: return true
            if (host == "localhost" || host == "127.0.0.1" || host == "0.0.0.0" || host == "::1" ||
                host.startsWith("10.") || host.startsWith("192.168.") || host.startsWith("169.254.") ||
                host.endsWith(".local") || host.endsWith(".internal")
            ) return true
            return false
        }
    }

    private suspend fun <T> onMain(block: () -> T): T = suspendCancellableCoroutine { cont ->
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runCatching(block).fold(
                onSuccess = { if (cont.isActive) cont.resume(it) },
                onFailure = { if (cont.isActive) cont.resumeWith(Result.failure(it)) },
            )
        } else {
            mainHandler.post {
                if (cont.isActive) {
                    runCatching(block).fold(
                        onSuccess = { if (cont.isActive) cont.resume(it) },
                        onFailure = { if (cont.isActive) cont.resumeWith(Result.failure(it)) },
                    )
                }
            }
        }
    }

    private fun ensureWebViewOnMain(): WebView {
        webView?.let { return it }
        runCatching {
            if (virtualDisplay == null) {
                val reader = ImageReader.newInstance(WIDTH, HEIGHT, PixelFormat.RGBA_8888, 2)
                reader.setOnImageAvailableListener(
                    ImageReader.OnImageAvailableListener { r ->
                        val img = r.acquireLatestImage() ?: return@OnImageAvailableListener
                        try {
                            val plane = img.planes.firstOrNull()
                            if (plane != null) {
                                val pixelStride = plane.pixelStride
                                val rowStride = plane.rowStride
                                val rowPadding = rowStride - pixelStride * WIDTH
                                val bitmapWidth = WIDTH + rowPadding / pixelStride
                                val bmp = Bitmap.createBitmap(bitmapWidth, HEIGHT, Bitmap.Config.ARGB_8888)
                                bmp.copyPixelsFromBuffer(plane.buffer)
                                lastGpuBitmap?.recycle()
                                lastGpuBitmap = Bitmap.createBitmap(bmp, 0, 0, WIDTH, HEIGHT)
                                bmp.recycle()
                            }
                        } catch (_: Throwable) {
                        } finally {
                            img.close()
                        }
                    },
                    mainHandler,
                )
                imageReader = reader
                val dm = appContext.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
                val vd = dm.createVirtualDisplay(
                    "HermesBrowser",
                    WIDTH, HEIGHT, DisplayMetrics.DENSITY_MEDIUM,
                    reader.surface,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY
                )
                virtualDisplay = vd
                val displayCtx = appContext.createDisplayContext(vd.display)
                val pres = Presentation(displayCtx, vd.display)
                pres.window?.setBackgroundDrawable(ColorDrawable(Color.WHITE))
                val container = FrameLayout(pres.context)
                pres.setContentView(container)
                pres.show()
                presentation = pres
            }
        }

        val hostCtx = presentation?.context ?: appContext
        val wv = WebView(hostCtx).apply {
            layoutParams = ViewGroup.LayoutParams(WIDTH, HEIGHT)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                allowFileAccess = false
                allowContentAccess = false
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            }
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            measure(
                android.view.View.MeasureSpec.makeMeasureSpec(WIDTH, android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(HEIGHT, android.view.View.MeasureSpec.EXACTLY)
            )
            layout(0, 0, WIDTH, HEIGHT)
        }
        presentation?.findViewById<FrameLayout>(android.R.id.content)?.addView(wv)
        webView = wv
        return wv
    }

    /** Exposes the live WebView on the main thread for OpenMuse/OpenDot interactive Takeover mode. */
    fun obtainWebViewForTakeover(): WebView = ensureWebViewOnMain()

    fun detachWebViewAfterTakeover() {
        mainHandler.post {
            val wv = webView ?: return@post
            (wv.parent as? ViewGroup)?.removeView(wv)
            presentation?.findViewById<FrameLayout>(android.R.id.content)?.addView(wv)
            wv.measure(
                android.view.View.MeasureSpec.makeMeasureSpec(WIDTH, android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(HEIGHT, android.view.View.MeasureSpec.EXACTLY)
            )
            wv.layout(0, 0, WIDTH, HEIGHT)
            runCatching { CookieManager.getInstance().flush() }
        }
    }

    suspend fun refreshSnapshotAndPreview() {
        capturePreviewBitmap()
    }

    override suspend fun navigate(url: String): String = mutex.withLock {
        val loaded = CompletableDeferred<String>()
        onMain {
            val wv = ensureWebViewOnMain()
            wv.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val target = request?.url?.toString().orEmpty()
                    return isBlockedNavigationUrl(target)
                }
                override fun onPageFinished(view: WebView?, finishedUrl: String?) {
                    runCatching { CookieManager.getInstance().flush() }
                    val title = view?.title.orEmpty()
                    val finalUrl = finishedUrl ?: url
                    _preview.value = _preview.value.copy(
                        url = finalUrl,
                        title = title,
                        lastUpdatedMs = System.currentTimeMillis()
                    )
                    if (!loaded.isCompleted) loaded.complete(finalUrl)
                }
            }
            wv.loadUrl(url)
        }
        withTimeoutOrNull(15_000L) { loaded.await() }
        capturePreviewBitmap()
        snapshotInternal()
    }

    override suspend fun snapshot(): String = mutex.withLock {
        snapshotInternal()
    }

    private suspend fun snapshotInternal(): String {
        val js = """
            (function() {
              window.__hermesRefs = {};
              var idx = 0;
              var items = [];
              function walk(root) {
                if (!root || items.length >= 60) return;
                var els = [];
                try { els = root.querySelectorAll('a,button,input,textarea,select,[role=button],[role=link],[role=tab]'); } catch(_) {}
                for (var i = 0; i < els.length && items.length < 60; i++) {
                  var el = els[i];
                  var r = el.getBoundingClientRect();
                  if (r.width <= 0 || r.height <= 0) continue;
                  var ref = 'e' + (++idx);
                  window.__hermesRefs[ref] = el;
                  var label = (el.getAttribute('aria-label') || el.placeholder || el.innerText || el.value || el.name || el.tagName).replace(/\s+/g, ' ').trim().slice(0, 80);
                  items.push({ ref: '@' + ref, tag: el.tagName.toLowerCase(), type: el.type || '', label: label });
                }
                var all = [];
                try { all = root.querySelectorAll('*'); } catch(_) {}
                for (var j = 0; j < all.length && items.length < 60; j++) {
                  if (all[j].shadowRoot) walk(all[j].shadowRoot);
                }
              }
              walk(document);
              return JSON.stringify({
                ok: true,
                url: location.href,
                title: document.title,
                scrollY: Math.round(window.scrollY || 0),
                pageHeight: Math.round(document.documentElement ? document.documentElement.scrollHeight : 0),
                text: (document.body ? document.body.innerText : '').replace(/\s+\n/g, '\n').trim().slice(0, 5000),
                interactive: items
              });
            })()
        """.trimIndent()
        return evalRaw(js)
    }

    override suspend fun scroll(deltaY: Int): String = mutex.withLock {
        val res = evalRaw(
            """
            (function() {
              window.scrollBy(0, $deltaY);
              return JSON.stringify({ ok: true, scrollY: Math.round(window.scrollY || 0), pageHeight: Math.round(document.documentElement ? document.documentElement.scrollHeight : 0) });
            })()
            """.trimIndent()
        )
        capturePreviewBitmap()
        res
    }

    override suspend fun pressKey(key: String): String = mutex.withLock {
        val qKey = JSONObject.quote(key.trim())
        val res = evalRaw(
            """
            (function() {
              var active = document.activeElement || document.body;
              if (!active) return JSON.stringify({ ok: false, error: 'No active element' });
              active.dispatchEvent(new KeyboardEvent('keydown', { key: $qKey, bubbles: true }));
              active.dispatchEvent(new KeyboardEvent('keyup', { key: $qKey, bubbles: true }));
              if ($qKey === 'Enter' && active.form) {
                if (active.form.requestSubmit) active.form.requestSubmit(); else active.form.submit();
              }
              return JSON.stringify({ ok: true, key: $qKey });
            })()
            """.trimIndent()
        )
        capturePreviewBitmap()
        res
    }

    override suspend fun goBack(): String = mutex.withLock {
        val wentBack = onMain {
            val wv = ensureWebViewOnMain()
            if (wv.canGoBack()) {
                wv.goBack()
                true
            } else false
        }
        if (!wentBack) return@withLock """{"ok":false,"error":"No previous page in browser history."}"""
        capturePreviewBitmap()
        snapshotInternal()
    }

    override suspend fun fillLogin(username: String, password: String): String = mutex.withLock {
        val qUser = JSONObject.quote(username)
        val qPass = JSONObject.quote(password)
        val js = """
            (function() {
              var passEl = document.querySelector('input[type="password"]');
              if (!passEl) return JSON.stringify({ ok: false, error: 'No password input found on current page. Navigate to the login form first.' });
              var userEl = document.querySelector('input[type="email"], input[autocomplete="username"], input[name*="user" i], input[name*="email" i], input[name*="login" i], input[type="text"]');
              function setNativeValue(el, val) {
                el.focus();
                var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value');
                if (setter && setter.set) setter.set.call(el, val); else el.value = val;
                el.dispatchEvent(new Event('input', { bubbles: true }));
                el.dispatchEvent(new Event('change', { bubbles: true }));
              }
              if (userEl) setNativeValue(userEl, $qUser);
              setNativeValue(passEl, $qPass);
              return JSON.stringify({ ok: true, filled_username: Boolean(userEl), filled_password: true, url: location.href });
            })()
        """.trimIndent()
        val res = evalRaw(js)
        runCatching { CookieManager.getInstance().flush() }
        capturePreviewBitmap()
        res
    }

    override suspend fun click(refOrSelector: String): String = mutex.withLock {
        val q = JSONObject.quote(refOrSelector.trim())
        val js = """
            (function() {
              var k = $q.replace(/^@/, '');
              var el = (window.__hermesRefs && window.__hermesRefs[k]) || document.querySelector($q);
              if (!el) return JSON.stringify({ ok: false, error: 'Element not found: ' + $q });
              el.scrollIntoView({ block: 'center' });
              el.click();
              return JSON.stringify({ ok: true, clicked: $q, url: location.href });
            })()
        """.trimIndent()
        val res = evalRaw(js)
        capturePreviewBitmap()
        res
    }

    override suspend fun type(refOrSelector: String, text: String, clearFirst: Boolean): String = mutex.withLock {
        val qTarget = JSONObject.quote(refOrSelector.trim())
        val qText = JSONObject.quote(text)
        val js = """
            (function() {
              var k = $qTarget.replace(/^@/, '');
              var el = (window.__hermesRefs && window.__hermesRefs[k]) || document.querySelector($qTarget);
              if (!el) return JSON.stringify({ ok: false, error: 'Input not found: ' + $qTarget });
              el.focus();
              if ($clearFirst) el.value = '';
              el.value = el.value + $qText;
              el.dispatchEvent(new Event('input', { bubbles: true }));
              el.dispatchEvent(new Event('change', { bubbles: true }));
              return JSON.stringify({ ok: true, typed_into: $qTarget });
            })()
        """.trimIndent()
        val res = evalRaw(js)
        capturePreviewBitmap()
        res
    }

    override suspend fun evaluate(script: String): String = mutex.withLock {
        val res = evalRaw(
            """
            (function() {
              try {
                var r = eval(${JSONObject.quote(script)});
                return JSON.stringify({ ok: true, result: r === undefined ? null : r });
              } catch (e) {
                return JSON.stringify({ ok: false, error: String(e && e.message ? e.message : e) });
              }
            })()
            """.trimIndent()
        )
        capturePreviewBitmap()
        res
    }

    override suspend fun captureScreenshotBase64(): String? {
        val bmp = capturePreviewBitmap() ?: return null
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 85, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    private suspend fun capturePreviewBitmap(): Bitmap? = onMain {
        val wv = webView ?: return@onMain null
        val bmp = lastGpuBitmap?.copy(Bitmap.Config.ARGB_8888, false) ?: run {
            val canvasBmp = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(canvasBmp)
            wv.measure(
                android.view.View.MeasureSpec.makeMeasureSpec(WIDTH, android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(HEIGHT, android.view.View.MeasureSpec.EXACTLY)
            )
            wv.layout(0, 0, WIDTH, HEIGHT)
            wv.draw(canvas)
            canvasBmp
        }
        _preview.value = _preview.value.copy(
            url = wv.url ?: _preview.value.url,
            title = wv.title ?: _preview.value.title,
            lastScreenshotBitmap = bmp,
            lastUpdatedMs = System.currentTimeMillis()
        )
        bmp
    }

    private suspend fun evalRaw(js: String): String {
        val out = withTimeoutOrNull(8_000L) {
            suspendCancellableCoroutine<String> { cont ->
                mainHandler.post {
                    try {
                        val wv = ensureWebViewOnMain()
                        wv.evaluateJavascript(js) { raw ->
                            if (!cont.isActive) return@evaluateJavascript
                            val decoded = if (raw != null && raw.startsWith("\"") && raw.endsWith("\"")) {
                                runCatching { JSONObject("{\"v\":$raw}").optString("v") }.getOrDefault(raw)
                            } else raw.orEmpty()
                            cont.resume(decoded)
                        }
                    } catch (error: Throwable) {
                        if (cont.isActive) cont.resumeWith(Result.failure(error))
                    }
                }
            }
        }
        return out ?: """{"ok":false,"error":"Browser evaluation timed out."}"""
    }

    fun close() {
        mainHandler.post {
            runCatching { webView?.stopLoading() }
            runCatching { webView?.destroy() }
            webView = null
            runCatching { presentation?.dismiss() }
            presentation = null
            runCatching { virtualDisplay?.release() }
            virtualDisplay = null
            runCatching { imageReader?.close() }
            imageReader = null
            runCatching { lastGpuBitmap?.recycle() }
            lastGpuBitmap = null
        }
    }
}
