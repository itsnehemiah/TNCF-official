package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.staticCompositionLocalOf
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Accent palettes for Dream's UI mode.
 * Pure Jetpack Compose color metadata — zero extra APK assets or RAM bloat.
 */
enum class DreamAccentStyle(
    val label: String,
    val primaryDarkHex: Long,
    val primaryLightHex: Long,
    val darkBackgroundHex: Long,
    val darkSurfaceHex: Long,
    val darkSurfaceVariantHex: Long,
    val lightBackgroundHex: Long,
    val lightSurfaceVariantHex: Long
) {
    EMERALD(
        label = "Emerald",
        primaryDarkHex = 0xFF00E676L,
        primaryLightHex = 0xFF00994DL,
        darkBackgroundHex = 0xFF070D0BL,
        darkSurfaceHex = 0xFF0F1916L,
        darkSurfaceVariantHex = 0xFF162621L,
        lightBackgroundHex = 0xFFF2FBF6L,
        lightSurfaceVariantHex = 0xFFDCF5E7L
    ),
    DIAMOND(
        label = "Diamond",
        primaryDarkHex = 0xFF2FE8E0L,
        primaryLightHex = 0xFF00838FL,
        darkBackgroundHex = 0xFF070C0FL,
        darkSurfaceHex = 0xFF0E181EL,
        darkSurfaceVariantHex = 0xFF15252EL,
        lightBackgroundHex = 0xFFF1FAFDL,
        lightSurfaceVariantHex = 0xFFD9F2F7L
    ),
    NETHERITE(
        label = "Netherite",
        primaryDarkHex = 0xFFCFD8DCL,
        primaryLightHex = 0xFF37474FL,
        darkBackgroundHex = 0xFF09090BL,
        darkSurfaceHex = 0xFF141418L,
        darkSurfaceVariantHex = 0xFF1F1F26L,
        lightBackgroundHex = 0xFFF4F5F7L,
        lightSurfaceVariantHex = 0xFFE3E6EBL
    ),
    GLOWSTONE(
        label = "Glowstone",
        primaryDarkHex = 0xFFFFD54FL,
        primaryLightHex = 0xFFC17900L,
        darkBackgroundHex = 0xFF0D0B07L,
        darkSurfaceHex = 0xFF1A160FL,
        darkSurfaceVariantHex = 0xFF262015L,
        lightBackgroundHex = 0xFFFFFAF0L,
        lightSurfaceVariantHex = 0xFFFAEDD0L
    ),
    AMETHYST(
        label = "Amethyst",
        primaryDarkHex = 0xFFCE93D8L,
        primaryLightHex = 0xFF7B1FA2L,
        darkBackgroundHex = 0xFF0B0810L,
        darkSurfaceHex = 0xFF171122L,
        darkSurfaceVariantHex = 0xFF221933L,
        lightBackgroundHex = 0xFFF8F3FCL,
        lightSurfaceVariantHex = 0xFFEBDCF8L
    );

    companion object {
        fun fromName(raw: String?): DreamAccentStyle =
            entries.firstOrNull { it.name == raw } ?: EMERALD
    }
}

data class DreamsUiConfig(
    val enabled: Boolean = false,
    val avatarPath: String = "",
    val pixelCrisp: Boolean = true,
    val showHudPill: Boolean = true,
    val playerTag: String = "",
    val accentStyle: DreamAccentStyle = DreamAccentStyle.EMERALD
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("enabled", enabled)
        put("avatarPath", avatarPath)
        put("pixelCrisp", pixelCrisp)
        put("showHudPill", showHudPill)
        put("playerTag", playerTag)
        put("accentStyle", accentStyle.name)
    }

    companion object {
        fun fromJson(raw: String): DreamsUiConfig {
            if (raw.isBlank()) return DreamsUiConfig()
            return runCatching {
                val obj = JSONObject(raw)
                DreamsUiConfig(
                    enabled = obj.optBoolean("enabled", false),
                    avatarPath = obj.optString("avatarPath", "").trim(),
                    pixelCrisp = obj.optBoolean("pixelCrisp", true),
                    showHudPill = obj.optBoolean("showHudPill", true),
                    playerTag = obj.optString("playerTag", "").trim().take(20),
                    accentStyle = DreamAccentStyle.fromName(obj.optString("accentStyle"))
                )
            }.getOrElse { DreamsUiConfig() }
        }
    }
}

val LocalDreamsUiConfig = staticCompositionLocalOf { DreamsUiConfig() }

object DreamsUiPinGate {
    // SHA-256 digest of the configured 6-digit Dream's UI unlock PIN.
    private const val PIN_SHA256 = "1f5a959ed9b939acbac7fd97a826c2f9b32707ac272f0f812ede4fa4bc3e6965"

    fun verify(input: String): Boolean {
        val cleaned = input.trim()
        if (cleaned.length != 6 || !cleaned.all { it.isDigit() }) return false
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(cleaned.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }
        return hex == PIN_SHA256
    }
}

object DreamsAvatarStore {
    private const val DIR_NAME = "dreams_ui"
    private const val MAX_DIMENSION_PX = 256

    private fun avatarDir(context: Context): File =
        File(context.filesDir, DIR_NAME).apply { mkdirs() }

    /**
     * Copies a user-picked image URI (from the zero-permission Android Photo Picker)
     * into app-private storage, safely downsampled to max 256x256 PNG for razor-sharp
     * Minecraft skins and near-zero RAM/storage usage.
     */
    suspend fun saveAvatar(context: Context, sourceUri: Uri, previousPath: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(sourceUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

                val sample = computeInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION_PX * 2)
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val decoded = resolver.openInputStream(sourceUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@runCatching null

                val maxSide = maxOf(decoded.width, decoded.height)
                val finalBitmap = if (maxSide > MAX_DIMENSION_PX) {
                    val scale = MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
                    val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
                    val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
                    Bitmap.createScaledBitmap(decoded, targetW, targetH, false).also {
                        if (it !== decoded) decoded.recycle()
                    }
                } else {
                    decoded
                }

                val dir = avatarDir(context)
                val targetFile = File(dir, "mc_avatar_${System.currentTimeMillis()}.png")
                FileOutputStream(targetFile).use { out ->
                    finalBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                finalBitmap.recycle()

                // Remove older avatar inside dreams_ui/ so storage never grows.
                if (previousPath.isNotBlank() && previousPath != targetFile.absolutePath) {
                    deleteAvatarFile(context, previousPath)
                }
                targetFile.absolutePath
            }.getOrNull()
        }

    fun deleteAvatarFile(context: Context, path: String) {
        if (path.isBlank()) return
        runCatching {
            val dir = File(context.filesDir, DIR_NAME).canonicalFile
            val target = File(path).canonicalFile
            if (target.parentFile == dir && target.isFile) {
                target.delete()
            }
        }
    }

    private fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        var halfW = width / 2
        var halfH = height / 2
        while (halfW / inSampleSize >= maxDim && halfH / inSampleSize >= maxDim) {
            inSampleSize *= 2
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
