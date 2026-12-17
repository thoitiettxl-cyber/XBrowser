package com.xbrowser.turbo

import android.app.Activity
import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Hỗ trợ xác thực Vân tay / Khuôn mặt gốc Android (BiometricPrompt API 28+, không cần thư viện ngoài).
 */
object BiometricAuthHelper {

    fun isBiometricAvailable(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val bm = context.getSystemService(BiometricManager::class.java)
                val status = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    bm.canAuthenticate(
                        BiometricManager.Authenticators.BIOMETRIC_WEAK or
                            BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    )
                } else {
                    @Suppress("DEPRECATION")
                    bm.canAuthenticate()
                }
                status == BiometricManager.BIOMETRIC_SUCCESS
            } else {
                true
            }
        }.getOrDefault(false)
    }

    fun authenticate(
        activity: Activity,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            onError("Thiết bị không hỗ trợ sinh trắc học")
            return
        }
        runCatching {
            val builder = BiometricPrompt.Builder(activity)
                .setTitle(title)
                .setSubtitle(subtitle)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            } else {
                builder.setNegativeButton("Dùng mã PIN", activity.mainExecutor) { _, _ ->
                    onError("Chuyển sang nhập PIN")
                }
            }

            val prompt = builder.build()
            val signal = CancellationSignal()
            prompt.authenticate(
                signal,
                activity.mainExecutor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        onSuccess()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                        onError(errString?.toString().orEmpty().ifBlank { "Đã hủy xác thực sinh trắc học" })
                    }

                    override fun onAuthenticationFailed() {
                        // Cho phép thử lại trực tiếp trên hộp thoại hệ thống
                    }
                }
            )
        }.onFailure { err ->
            onError(err.message ?: "Không thể mở xác thực vân tay")
        }
    }
}

/**
 * Mã hóa tệp Kho Ẩn chuẩn AES-256-GCM (khóa bảo vệ trong AndroidKeyStore).
 * Định dạng tệp: [6 byte header "XBENC1"] + [12 byte IV] + [AES-256-GCM Ciphertext].
 */
object VaultCryptoEngine {
    private const val KEY_ALIAS = "xbrowser_vault_aes256_v1"
    private const val FALLBACK_PREFS = "xb_vault_crypto_v1"
    private const val FALLBACK_KEY = "aes_fallback_b64"
    private val MAGIC_HEADER = "XBENC1".toByteArray(Charsets.US_ASCII)
    private const val GCM_IV_LEN = 12
    private const val GCM_TAG_BITS = 128

    fun isVaultEncryptionEnabled(context: Context): Boolean =
        context.getSharedPreferences("xb_vault_prefs", Context.MODE_PRIVATE)
            .getBoolean("aes256_enabled", false)

    fun setVaultEncryptionEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences("xb_vault_prefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("aes256_enabled", enabled)
            .apply()
    }

    fun isEncryptedFile(file: File): Boolean {
        if (!file.isFile || file.length() < MAGIC_HEADER.size + GCM_IV_LEN + 16) return false
        return runCatching {
            val head = ByteArray(MAGIC_HEADER.size)
            FileInputStream(file).use { inp ->
                if (inp.read(head) != MAGIC_HEADER.size) return false
            }
            head.contentEquals(MAGIC_HEADER)
        }.getOrDefault(false)
    }

    private fun getOrCreateKey(context: Context): SecretKey {
        // Ưu tiên khóa phần cứng AndroidKeyStore
        runCatching {
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
            if (existing != null) return existing

            val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            kg.init(spec)
            return kg.generateKey()
        }

        // Dự phòng khóa 256-bit cục bộ trong MODE_PRIVATE
        val prefs = context.getSharedPreferences(FALLBACK_PREFS, Context.MODE_PRIVATE)
        val saved = prefs.getString(FALLBACK_KEY, null)
        if (!saved.isNullOrBlank()) {
            val raw = Base64.decode(saved, Base64.NO_WRAP)
            if (raw.size == 32) return SecretKeySpec(raw, "AES")
        }
        val keyBytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        prefs.edit().putString(FALLBACK_KEY, Base64.encodeToString(keyBytes, Base64.NO_WRAP)).apply()
        return SecretKeySpec(keyBytes, "AES")
    }

    fun encryptFileInPlace(context: Context, file: File): Boolean {
        if (!file.isFile || isEncryptedFile(file)) return true
        // Giới hạn an toàn bộ nhớ 120 MB cho mã hóa 1 bước GCM
        if (file.length() > 120L * 1024L * 1024L) return false
        return runCatching {
            val plain = file.readBytes()
            val key = getOrCreateKey(context)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = cipher.iv
            val encrypted = cipher.doFinal(plain)

            val tmp = File(file.parentFile, "${file.name}.enc.tmp")
            FileOutputStream(tmp).use { out ->
                out.write(MAGIC_HEADER)
                out.write(iv)
                out.write(encrypted)
                out.flush()
            }
            if (file.delete() && tmp.renameTo(file)) {
                true
            } else {
                tmp.copyTo(file, overwrite = true)
                tmp.delete()
                true
            }
        }.getOrDefault(false)
    }

    fun decryptToTempFile(context: Context, source: File): File {
        if (!isEncryptedFile(source)) return source
        val tmpDir = File(context.cacheDir, "vault_dec_tmp").apply { mkdirs() }
        val outFile = File(tmpDir, "dec_${System.currentTimeMillis()}_${source.name}")
        val allBytes = source.readBytes()
        val ivStart = MAGIC_HEADER.size
        val cipherStart = ivStart + GCM_IV_LEN
        val iv = allBytes.copyOfRange(ivStart, cipherStart)
        val cipherBytes = allBytes.copyOfRange(cipherStart, allBytes.size)
        val key = getOrCreateKey(context)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val plain = cipher.doFinal(cipherBytes)
        FileOutputStream(outFile).use { it.write(plain) }
        return outFile
    }

    fun decryptFileInPlace(context: Context, file: File): Boolean {
        if (!isEncryptedFile(file)) return true
        return runCatching {
            val dec = decryptToTempFile(context, file)
            if (dec.absolutePath == file.absolutePath) return true
            dec.copyTo(file, overwrite = true)
            dec.delete()
            true
        }.getOrDefault(false)
    }

    fun clearTempDecryptedCache(context: Context) {
        runCatching {
            File(context.cacheDir, "vault_dec_tmp").deleteRecursively()
        }
    }
}

/**
 * Cài đặt quyền & tùy biến riêng cho từng tên miền website (Per-Site Controls).
 */
data class SiteSettingsRule(
    val host: String,
    val adBlockOverride: Boolean? = null, // null = theo mặc định toàn app
    val javascriptEnabled: Boolean = true,
    val cookiesEnabled: Boolean = true,
    val desktopOverride: Boolean? = null,
    val textZoomOverride: Int? = null
)

object SiteSettingsManager {
    private const val PREFS_NAME = "xb_site_settings_v1"
    private const val KEY_RULES = "rules_map_json"

    fun normalizeHost(rawUrl: String): String {
        return AdBlockEngine.extractBaseDomain(rawUrl).lowercase().trim()
    }

    fun loadAllRules(context: Context): Map<String, SiteSettingsRule> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_RULES, null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val map = LinkedHashMap<String, SiteSettingsRule>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val host = keys.next()
                val o = root.optJSONObject(host) ?: continue
                map[host] = SiteSettingsRule(
                    host = host,
                    adBlockOverride = if (o.has("adBlock")) o.optBoolean("adBlock") else null,
                    javascriptEnabled = o.optBoolean("js", true),
                    cookiesEnabled = o.optBoolean("cookies", true),
                    desktopOverride = if (o.has("desktop")) o.optBoolean("desktop") else null,
                    textZoomOverride = if (o.has("textZoom")) o.optInt("textZoom").coerceIn(80, 150) else null
                )
            }
            map
        }.getOrDefault(emptyMap())
    }

    fun getRuleForUrl(context: Context, url: String): SiteSettingsRule? {
        val host = normalizeHost(url)
        if (host.isBlank()) return null
        return loadAllRules(context)[host]
    }

    fun saveRule(context: Context, rule: SiteSettingsRule) {
        val host = rule.host.lowercase().trim()
        if (host.isBlank()) return
        val current = loadAllRules(context).toMutableMap()
        val isDefault = rule.adBlockOverride == null &&
            rule.javascriptEnabled &&
            rule.cookiesEnabled &&
            rule.desktopOverride == null &&
            rule.textZoomOverride == null
        if (isDefault) {
            current.remove(host)
        } else {
            current[host] = rule.copy(host = host)
        }
        val root = JSONObject()
        current.forEach { (h, r) ->
            root.put(h, JSONObject().apply {
                r.adBlockOverride?.let { put("adBlock", it) }
                put("js", r.javascriptEnabled)
                put("cookies", r.cookiesEnabled)
                r.desktopOverride?.let { put("desktop", it) }
                r.textZoomOverride?.let { put("textZoom", it) }
            })
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_RULES, root.toString())
            .apply()
    }

    fun resetRule(context: Context, host: String) {
        saveRule(context, SiteSettingsRule(host = host))
    }
}
