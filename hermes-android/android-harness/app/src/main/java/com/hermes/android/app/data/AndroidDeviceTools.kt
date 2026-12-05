package com.hermes.android.app.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.hermes.android.core.approval.OutgoingSecretGuard
import com.hermes.android.core.tools.ToolDefinition
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlin.coroutines.resume

/**
 * Native Android device offload tools registered under the `android` toolset
 * (modeled after OpenMinis `offload/` + Hermes's narrow-waist service-gated tools).
 */
class AndroidDeviceTools(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    companion object {
        const val NOTIFY_CHANNEL_ID = "hermes_agent_alerts"
    }

    fun buildTools(): List<ToolDefinition> = listOf(
        deviceInfo(),
        clipboardRead(),
        clipboardWrite(),
        sendNotification(),
        openUrl(),
    )

    private fun schema(props: Map<String, JsonObject>, required: List<String> = emptyList()): JsonObject = buildJsonObject {
        put("type", "object")
        put("properties", buildJsonObject { props.forEach { (k, v) -> put(k, v) } })
        if (required.isNotEmpty()) put("required", buildJsonArray { required.forEach { add(JsonPrimitive(it)) } })
    }

    private fun strProp(desc: String) = buildJsonObject {
        put("type", "string")
        put("description", desc)
    }

    private fun deviceInfo() = ToolDefinition(
        name = "device_info",
        description = "Inspect on-device Android model, OS version, battery percentage, and storage metrics.",
        toolset = "android",
        isReadOnly = true,
        parameters = schema(emptyMap()),
        execute = { _, ctx ->
            val bm = appContext.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            val battery = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
            val charging = bm?.isCharging ?: false
            val freeMb = ctx.scope.workspaceDir.usableSpace / (1024L * 1024L)
            buildJsonObject {
                put("ok", true)
                put("manufacturer", Build.MANUFACTURER)
                put("model", Build.MODEL)
                put("android_release", Build.VERSION.RELEASE)
                put("sdk_int", Build.VERSION.SDK_INT)
                put("battery_percent", battery)
                put("is_charging", charging)
                put("workspace_free_mb", freeMb)
                put("profile", ctx.scope.profileName)
            }.toString()
        }
    )

    private fun clipboardRead() = ToolDefinition(
        name = "clipboard_read",
        description = "Read the current plain text on the Android system clipboard.",
        toolset = "android",
        isReadOnly = true,
        parameters = schema(emptyMap()),
        execute = { _, _ ->
            val text = suspendCancellableCoroutine<String> { cont ->
                mainHandler.post {
                    val cm = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = cm.primaryClip
                    val value = if (clip != null && clip.itemCount > 0) {
                        clip.getItemAt(0).coerceToText(appContext)?.toString().orEmpty()
                    } else ""
                    if (cont.isActive) cont.resume(value)
                }
            }
            buildJsonObject {
                put("ok", true)
                put("text", text)
            }.toString()
        }
    )

    private fun clipboardWrite() = ToolDefinition(
        name = "clipboard_write",
        description = "Copy text to the Android system clipboard.",
        toolset = "android",
        isReadOnly = false,
        parameters = schema(mapOf("text" to strProp("Text to copy")), required = listOf("text")),
        execute = { args, _ ->
            val text = args["text"]!!.jsonPrimitive.content
            suspendCancellableCoroutine<Unit> { cont ->
                mainHandler.post {
                    val cm = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Hermes", text))
                    if (cont.isActive) cont.resume(Unit)
                }
            }
            buildJsonObject {
                put("ok", true)
                put("chars", text.length)
            }.toString()
        }
    )

    private fun sendNotification() = ToolDefinition(
        name = "send_notification",
        description = "Post a local Android notification to the user with title and message body.",
        toolset = "android",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "title" to strProp("Notification title"),
                "body" to strProp("Notification message"),
            ),
            required = listOf("title", "body"),
        ),
        execute = { args, _ ->
            val title = OutgoingSecretGuard.sanitizeOutgoing(args["title"]!!.jsonPrimitive.content)
            val body = OutgoingSecretGuard.sanitizeOutgoing(args["body"]!!.jsonPrimitive.content)
            postNotification(appContext, title, body)
            """{"ok":true}"""
        }
    )

    private fun openUrl() = ToolDefinition(
        name = "open_url",
        description = "Open a public https:// URL in the user's Android browser.",
        toolset = "android",
        isReadOnly = false,
        requiresExplicitApproval = true,
        parameters = schema(mapOf("url" to strProp("Public http/https URL")), required = listOf("url")),
        execute = { args, _ ->
            val url = args["url"]!!.jsonPrimitive.content.trim()
            val parsed = runCatching { Uri.parse(url) }.getOrNull()
            val scheme = parsed?.scheme?.lowercase()
            if (parsed == null || (scheme != "http" && scheme != "https") || parsed.host.isNullOrBlank()) {
                return@ToolDefinition """{"ok":false,"error":"Only valid http:// or https:// URLs can be opened externally."}"""
            }
            if (OutgoingSecretGuard.containsSensitiveData(url)) {
                return@ToolDefinition """{"ok":false,"error":"Blocked opening URL because query string appears to contain a raw secret or card number."}"""
            }
            val intent = Intent(Intent.ACTION_VIEW, parsed).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { appContext.startActivity(intent) }.fold(
                onSuccess = { """{"ok":true,"opened":true}""" },
                onFailure = { """{"ok":false,"error":${Json.encodeToString(it.message ?: "No browser available to open URL")}}""" },
            )
        }
    )

    fun postNotification(context: Context, title: String, body: String, id: Int = (System.currentTimeMillis() % 100_000).toInt()) {
        val safeTitle = OutgoingSecretGuard.sanitizeOutgoing(title)
        val safeBody = OutgoingSecretGuard.sanitizeOutgoing(body)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(NOTIFY_CHANNEL_ID, "Hermes Assistant Alerts", NotificationManager.IMPORTANCE_DEFAULT)
            nm.createNotificationChannel(ch)
        }
        val n = NotificationCompat.Builder(context, NOTIFY_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(safeTitle)
            .setContentText(safeBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(safeBody))
            .setAutoCancel(true)
            .build()
        runCatching { nm.notify(id, n) }
    }
}
