package com.example.data

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class SkyThemePreset(
    val label: String,
    val subtitle: String,
    val badge: String
) {
    CLASSIC("Celestial Sky", "Blue day clouds & starry night moon", "Auto"),
    GOLDEN_HOUR("Golden Hour", "Amber sunset rays & backlit clouds", "Warm"),
    NORTHERN_LIGHTS("Northern Lights", "Flowing aurora ribbons & arctic stars", "Vivid"),
    SUNRISE_DAWN("Sunrise Dawn", "Soft rose-gold horizon & morning mist", "Soft"),
    STAINED_GLASS("Cathedral Light", "Jewel-toned sanctuary prism shafts", "Sacred"),
    MINIMAL_SOLID("Minimal Paper", "Clean distraction-free solid canvas", "Focus");

    companion object {
        fun fromName(raw: String?): SkyThemePreset =
            entries.firstOrNull { it.name == raw } ?: CLASSIC
    }
}

enum class CornerStyle(
    val label: String,
    val xs: Int,
    val sm: Int,
    val md: Int,
    val lg: Int,
    val xl: Int
) {
    SOFT("Soft", 8, 12, 16, 22, 28),
    PILL("Pill", 12, 18, 24, 30, 36),
    EDITORIAL("Crisp", 4, 6, 8, 12, 16),
    SHARP("Sharp", 0, 2, 4, 6, 8);

    companion object {
        fun fromName(raw: String?): CornerStyle =
            entries.firstOrNull { it.name == raw } ?: SOFT
    }
}

enum class SurfaceStyle(
    val label: String,
    val subtitle: String
) {
    GLASS("Frosted Glass", "Translucent layers over sky"),
    SOLID("Solid", "Opaque high-clarity cards"),
    OUTLINED("Outlined", "Subtle tint & accent borders");

    companion object {
        fun fromName(raw: String?): SurfaceStyle =
            entries.firstOrNull { it.name == raw } ?: GLASS
    }
}

enum class TypographyStyle(
    val label: String,
    val subtitle: String
) {
    SANCTUARY("Sanctuary", "Playfair headings + Jakarta body"),
    MODERN_SANS("Modern", "Clean geometric sans everywhere"),
    CLASSIC_SERIF("Editorial", "Refined serif headings & titles");

    companion object {
        fun fromName(raw: String?): TypographyStyle =
            entries.firstOrNull { it.name == raw } ?: SANCTUARY
    }
}

enum class ContrastMode(
    val label: String,
    val subtitle: String
) {
    STANDARD("Standard", "Balanced editorial contrast"),
    HIGH("High Contrast", "Crisper inks & bolder outlines");

    companion object {
        fun fromName(raw: String?): ContrastMode =
            entries.firstOrNull { it.name == raw } ?: STANDARD
    }
}

data class AdvancedThemeConfig(
    val skyPreset: SkyThemePreset = SkyThemePreset.CLASSIC,
    val cornerStyle: CornerStyle = CornerStyle.SOFT,
    val surfaceStyle: SurfaceStyle = SurfaceStyle.GLASS,
    val typographyStyle: TypographyStyle = TypographyStyle.SANCTUARY,
    val contrastMode: ContrastMode = ContrastMode.STANDARD,
    val amoledTrueBlack: Boolean = false,
    val glassOpacity: Float = 0.84f,
    val motionEnabled: Boolean = true,
    val ambientGlowIntensity: Float = 0.72f,
    val fontScale: Float = 1.0f
) {
    fun effectiveSurfaceAlpha(isDark: Boolean): Float = when (surfaceStyle) {
        SurfaceStyle.SOLID -> 1.0f
        SurfaceStyle.OUTLINED -> if (contrastMode == ContrastMode.HIGH) {
            if (isDark) 0.90f else 0.94f
        } else {
            (glassOpacity - 0.16f).coerceIn(0.45f, 0.88f)
        }
        SurfaceStyle.GLASS -> if (contrastMode == ContrastMode.HIGH) {
            glassOpacity.coerceIn(0.88f, 0.98f)
        } else {
            glassOpacity.coerceIn(0.55f, 1.0f)
        }
    }

    fun toJson(): String = JSONObject().apply {
        put("skyPreset", skyPreset.name)
        put("cornerStyle", cornerStyle.name)
        put("surfaceStyle", surfaceStyle.name)
        put("typographyStyle", typographyStyle.name)
        put("contrastMode", contrastMode.name)
        put("amoledTrueBlack", amoledTrueBlack)
        put("glassOpacity", glassOpacity.toDouble())
        put("motionEnabled", motionEnabled)
        put("ambientGlowIntensity", ambientGlowIntensity.toDouble())
        put("fontScale", fontScale.toDouble())
    }.toString()

    companion object {
        fun fromJson(raw: String): AdvancedThemeConfig {
            if (raw.isBlank()) return AdvancedThemeConfig()
            return runCatching {
                val obj = JSONObject(raw)
                AdvancedThemeConfig(
                    skyPreset = SkyThemePreset.fromName(obj.optString("skyPreset")),
                    cornerStyle = CornerStyle.fromName(obj.optString("cornerStyle")),
                    surfaceStyle = SurfaceStyle.fromName(obj.optString("surfaceStyle")),
                    typographyStyle = TypographyStyle.fromName(obj.optString("typographyStyle")),
                    contrastMode = ContrastMode.fromName(obj.optString("contrastMode")),
                    amoledTrueBlack = obj.optBoolean("amoledTrueBlack", false),
                    glassOpacity = obj.optDouble("glassOpacity", 0.84).toFloat().coerceIn(0.55f, 1.0f),
                    motionEnabled = obj.optBoolean("motionEnabled", true),
                    ambientGlowIntensity = obj.optDouble("ambientGlowIntensity", 0.72).toFloat().coerceIn(0f, 1.0f),
                    fontScale = obj.optDouble("fontScale", 1.0).toFloat().coerceIn(0.9f, 1.35f)
                )
            }.getOrDefault(AdvancedThemeConfig())
        }
    }
}

val LocalThemeConfig = staticCompositionLocalOf { AdvancedThemeConfig() }

fun encodeCustomPaletteList(items: List<CustomThemePalette>): String {
    val array = JSONArray()
    items.forEach { palette ->
        runCatching { array.put(JSONObject(palette.toJson())) }
    }
    return array.toString()
}

fun decodeCustomPaletteList(raw: String): List<CustomThemePalette> {
    if (raw.isBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(raw)
        buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                CustomThemePalette.fromJson(obj.toString())?.let(::add)
            }
        }
    }.getOrDefault(emptyList())
}

/**
 * Calculates WCAG 2.1 contrast ratio between two opaque colors (1.0 to 21.0).
 */
fun wcagContrastRatio(foreground: Color, background: Color): Float {
    val l1 = foreground.luminance()
    val l2 = background.luminance()
    val bright = max(l1, l2)
    val dark = min(l1, l2)
    return (bright + 0.05f) / (dark + 0.05f)
}

fun wcagGradeLabel(ratio: Float): String = when {
    ratio >= 7.0f -> "AAA"
    ratio >= 4.5f -> "AA"
    ratio >= 3.0f -> "AA+"
    else -> "Low"
}

fun Color.toHexLabel(): String {
    val r = (red * 255f).roundToInt().coerceIn(0, 255)
    val g = (green * 255f).roundToInt().coerceIn(0, 255)
    val b = (blue * 255f).roundToInt().coerceIn(0, 255)
    return "#%02X%02X%02X".format(r, g, b)
}

fun Long.toHexLabel(): String =
    "#${(this and 0xFFFFFFL).toString(16).uppercase().padStart(6, '0')}"

/**
 * Suggests a harmonious [SkyThemePreset] matching a palette's vibe or id.
 */
fun recommendedSkyForPalette(palette: CustomThemePalette): SkyThemePreset {
    val text = "${palette.id} ${palette.name} ${palette.description}".lowercase()
    return when {
        listOf("aurora", "northern", "emerald", "arctic", "mint").any { it in text } -> SkyThemePreset.NORTHERN_LIGHTS
        listOf("sunset", "amber", "harvest", "warm", "terracotta", "gold", "honey").any { it in text } -> SkyThemePreset.GOLDEN_HOUR
        listOf("rose", "dawn", "blush", "lavender", "lilac", "morning").any { it in text } -> SkyThemePreset.SUNRISE_DAWN
        listOf("cathedral", "plum", "royal", "sapphire", "sacred", "chapel", "crimson").any { it in text } -> SkyThemePreset.STAINED_GLASS
        listOf("minimal", "paper", "obsidian", "mono", "cedar", "ivory").any { it in text } -> SkyThemePreset.MINIMAL_SOLID
        else -> SkyThemePreset.CLASSIC
    }
}

/**
 * Generates a readable companion palette from 3 user-picked RGB colors.
 */
fun buildPaletteFromTriad(
    name: String,
    description: String,
    primary: Color,
    secondary: Color,
    tertiary: Color,
    prefersDark: Boolean = false
): CustomThemePalette {
    fun mix(a: Color, b: Color, fraction: Float): Color = Color(
        red = a.red + (b.red - a.red) * fraction,
        green = a.green + (b.green - a.green) * fraction,
        blue = a.blue + (b.blue - a.blue) * fraction,
        alpha = 1f
    )
    fun Color.toArgbLong(): Long {
        val r = (red * 255f).roundToInt().coerceIn(0, 255)
        val g = (green * 255f).roundToInt().coerceIn(0, 255)
        val b = (blue * 255f).roundToInt().coerceIn(0, 255)
        return 0xFF000000L or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
    }

    val lightBg = mix(Color(0xFFFFFFFF), primary, 0.04f)
    val lightVar = mix(Color(0xFFF6F7FA), primary, 0.11f)
    val darkBg = mix(Color(0xFF070A10), primary, 0.14f)
    val darkSurf = mix(Color(0xFF10151F), primary, 0.18f)

    val cleanName = name.trim().ifBlank { "Custom Studio" }.take(36)
    return CustomThemePalette(
        id = "lab_${System.currentTimeMillis()}",
        name = cleanName,
        description = description.trim().ifBlank { "Handcrafted in Color Lab" }.take(120),
        primaryHex = primary.toArgbLong(),
        secondaryHex = secondary.toArgbLong(),
        tertiaryHex = tertiary.toArgbLong(),
        lightBackgroundHex = lightBg.toArgbLong(),
        lightSurfaceVariantHex = lightVar.toArgbLong(),
        darkBackgroundHex = darkBg.toArgbLong(),
        darkSurfaceHex = darkSurf.toArgbLong(),
        prefersDark = prefersDark
    )
}
