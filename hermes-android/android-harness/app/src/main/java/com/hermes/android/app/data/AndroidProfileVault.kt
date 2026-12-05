package com.hermes.android.app.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.hermes.android.core.model.SavedSiteCredentialMeta
import com.hermes.android.core.provider.ProviderRegistry
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Port of `agent/secret_scope.py`:
 * Stores API keys strictly scoped per `(profileName, providerId)` encrypted at rest
 * with an Android Keystore AES-256-GCM key in `MODE_PRIVATE` preferences.
 */
class AndroidProfileVault(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("hermes_secret_vault", Context.MODE_PRIVATE)
    private val activePrefs = context.applicationContext.getSharedPreferences("hermes_active_state", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ALIAS = "hermes_profile_vault_aes"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }

    fun getActiveProfileName(): String =
        activePrefs.getString("active_profile", "default") ?: "default"

    fun setActiveProfileName(name: String) {
        activePrefs.edit().putString("active_profile", name).apply()
    }

    fun getApiKey(profileName: String, providerId: String): String {
        val raw = prefs.getString("key_${profileName}_${providerId}", null) ?: return ""
        return decryptOrFallback(raw)
    }

    fun setApiKey(profileName: String, providerId: String, apiKey: String) {
        val cleaned = apiKey.trim()
        val keyName = "key_${profileName}_${providerId}"
        if (cleaned.isEmpty()) {
            prefs.edit().remove(keyName).apply()
        } else {
            val encrypted = encrypt(cleaned)
            prefs.edit().putString(keyName, encrypted).apply()
        }
    }

    fun hasAnyConfiguredKey(profileName: String, providerId: String): Boolean {
        val profile = ProviderRegistry.byId(providerId)
        if (profile.supportsLocalNoKey) return true
        return getApiKey(profileName, providerId).isNotBlank()
    }

    // ---- Zero-knowledge encrypted site login vault (Open Dot `vault.ts` + `sign_in` pattern) ----
    // Passwords are encrypted via Android Keystore AES-256-GCM and NEVER returned to the LLM or UI;
    // only (site, username) metadata is listed, and decrypted secrets go straight into WebView fillLogin.

    private fun normalizeSiteDomain(raw: String): String =
        raw.trim().lowercase()
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore('/')
            .removePrefix("www.")
            .trim()

    fun saveSiteCredential(profileName: String, site: String, username: String, password: String) {
        val domain = normalizeSiteDomain(site)
        require(domain.isNotBlank()) { "Site domain cannot be empty." }
        require(username.isNotBlank() && password.isNotEmpty()) { "Username and password are required." }
        val payload = JSONObject()
            .put("site", domain)
            .put("username", username.trim())
            .put("password", password)
            .put("updatedAt", System.currentTimeMillis())
            .toString()
        prefs.edit().putString("sitecred_${profileName}_$domain", encrypt(payload)).apply()
    }

    fun deleteSiteCredential(profileName: String, site: String) {
        val domain = normalizeSiteDomain(site)
        prefs.edit().remove("sitecred_${profileName}_$domain").apply()
    }

    fun listSiteCredentials(profileName: String): List<SavedSiteCredentialMeta> {
        val prefix = "sitecred_${profileName}_"
        return prefs.all.keys
            .filter { it.startsWith(prefix) }
            .mapNotNull { key ->
                val raw = prefs.getString(key, null) ?: return@mapNotNull null
                val plain = decryptOrFallback(raw).takeIf { it.isNotBlank() } ?: return@mapNotNull null
                runCatching {
                    val obj = JSONObject(plain)
                    SavedSiteCredentialMeta(
                        site = obj.optString("site"),
                        username = obj.optString("username"),
                        updatedAt = obj.optLong("updatedAt", 0L),
                    )
                }.getOrNull()?.takeIf { it.site.isNotBlank() }
            }
            .sortedBy { it.site }
    }

    fun resolveSiteSecretForWebViewOnly(profileName: String, siteQuery: String): Pair<String, String>? {
        val target = normalizeSiteDomain(siteQuery)
        if (target.isBlank()) return null
        val prefix = "sitecred_${profileName}_"
        val exactKey = "$prefix$target"
        val candidateKey = if (prefs.contains(exactKey)) {
            exactKey
        } else {
            prefs.all.keys.firstOrNull { k ->
                if (!k.startsWith(prefix)) return@firstOrNull false
                val dom = k.removePrefix(prefix)
                target.endsWith(".$dom") || dom.endsWith(".$target")
            }
        } ?: return null
        val raw = prefs.getString(candidateKey, null) ?: return null
        val plain = decryptOrFallback(raw).takeIf { it.isNotBlank() } ?: return null
        return runCatching {
            val obj = JSONObject(plain)
            val u = obj.optString("username")
            val p = obj.optString("password")
            if (u.isNotBlank() && p.isNotEmpty()) u to p else null
        }.getOrNull()
    }

    private fun getOrCreateAesKey(): SecretKey? = runCatching {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return@runCatching existing
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        gen.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        gen.generateKey()
    }.getOrNull()

    private fun encrypt(plaintext: String): String {
        val key = getOrCreateAesKey() ?: throw IllegalStateException("Android Keystore is unavailable; API key was not saved.")
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val ctB64 = Base64.encodeToString(ciphertext, Base64.NO_WRAP)
        return "gcm:$ivB64:$ctB64"
    }

    private fun decryptOrFallback(stored: String): String {
        if (stored.startsWith("plain:")) {
            return runCatching {
                String(Base64.decode(stored.removePrefix("plain:"), Base64.NO_WRAP), Charsets.UTF_8)
            }.getOrDefault("")
        }
        if (!stored.startsWith("gcm:")) return ""
        val parts = stored.split(':')
        if (parts.size != 3) return ""
        val key = getOrCreateAesKey() ?: return ""
        return runCatching {
            val iv = Base64.decode(parts[1], Base64.NO_WRAP)
            val ct = Base64.decode(parts[2], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            String(cipher.doFinal(ct), Charsets.UTF_8)
        }.getOrDefault("")
    }
}
