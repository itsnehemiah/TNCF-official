package com.example.data

import androidx.compose.runtime.staticCompositionLocalOf
import org.json.JSONArray
import org.json.JSONObject

/**
 * Selectable UI elements that a user-created built-in mod can control.
 * Pure lightweight Compose styling metadata — zero external code loading.
 */
enum class ModUiElement(val label: String) {
    CARD_BORDERS("Card Borders"),
    BUTTON_CORNERS("Button Corners"),
    SURFACE_STYLE("Surface Style"),
    TYPOGRAPHY_SCALE("Typography Scale"),
    FONT_WEIGHT("Bold Headings"),
    NAV_BAR("Nav Bar Style"),
    MOTION("Motion & Speed"),
    CONTRAST("Contrast Boost"),
    HEADER_TINT("Header Tint"),
    CARD_DENSITY("Card Density"),
    FAB_STYLE("FAB Accent"),
    BADGE_STYLE("Badges & Chips");

    companion object {
        fun fromName(raw: String): ModUiElement? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class ModCornerPreset(val label: String, val mediumDp: Int, val largeDp: Int) {
    SHARP("Sharp", 6, 10),
    SOFT("Soft", 12, 16),
    ROUNDED("Rounded", 18, 24),
    PILL("Pill", 24, 28);

    companion object {
        fun fromName(raw: String?): ModCornerPreset =
            entries.firstOrNull { it.name == raw } ?: ROUNDED
    }
}

enum class ModBorderPreset(val label: String, val widthDp: Float) {
    HAIRLINE("0.5 dp", 0.5f),
    STANDARD("1 dp", 1.0f),
    CRISP("1.5 dp", 1.5f),
    BOLD("2 dp", 2.0f);

    companion object {
        fun fromName(raw: String?): ModBorderPreset =
            entries.firstOrNull { it.name == raw } ?: STANDARD
    }
}

enum class ModTextScalePreset(val label: String, val multiplier: Float) {
    COMPACT("95%", 0.95f),
    STANDARD("100%", 1.0f),
    COMFORT("108%", 1.08f),
    LARGE("115%", 1.15f);

    companion object {
        fun fromName(raw: String?): ModTextScalePreset =
            entries.firstOrNull { it.name == raw } ?: STANDARD
    }
}

enum class ModMotionPreset(val label: String, val animateColors: Boolean) {
    INSTANT("Instant Lite", false),
    CALM("Calm Fade", true),
    SMOOTH("Smooth Spring", true);

    companion object {
        fun fromName(raw: String?): ModMotionPreset =
            entries.firstOrNull { it.name == raw } ?: INSTANT
    }
}

enum class ModAccentPreset(val label: String, val hex: Long?) {
    DEFAULT("Default", null),
    NAVY("Navy", 0xFF1A3A5CL),
    GOLD("Gold", 0xFFB6832AL),
    ROSE("Rose", 0xFF8B2E3AL),
    OCEAN("Ocean", 0xFF156585L),
    EMERALD("Emerald", 0xFF1E6F50L);

    companion object {
        fun fromName(raw: String?): ModAccentPreset =
            entries.firstOrNull { it.name == raw } ?: DEFAULT
    }
}

data class CustomMod(
    val id: String,
    val name: String,
    val summary: String = "",
    val loader: ModLoaderProfile = ModLoaderProfile.FABRIC,
    val category: ModCategory = ModCategory.UI_POLISH,
    val uiElements: Set<ModUiElement> = setOf(ModUiElement.CARD_BORDERS, ModUiElement.BUTTON_CORNERS),
    val cornerPreset: ModCornerPreset = ModCornerPreset.ROUNDED,
    val borderPreset: ModBorderPreset = ModBorderPreset.CRISP,
    val textScalePreset: ModTextScalePreset = ModTextScalePreset.STANDARD,
    val motionPreset: ModMotionPreset = ModMotionPreset.INSTANT,
    val accentPreset: ModAccentPreset = ModAccentPreset.DEFAULT,
    val highContrast: Boolean = false,
    val enabled: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val estimatedBytes: Int
        get() = toJson().toString().toByteArray().size
}

/**
 * Merged lightweight UI effect computed from all enabled CustomMods.
 */
data class CustomModUiEffect(
    val hasActiveOverride: Boolean = false,
    val cornerPreset: ModCornerPreset? = null,
    val borderWidthDp: Float? = null,
    val textScaleMultiplier: Float? = null,
    val disableMotion: Boolean = false,
    val highContrast: Boolean = false,
    val boldHeadings: Boolean = false,
    val accentHex: Long? = null,
    val applyToHeader: Boolean = false,
    val applyToFab: Boolean = false,
    val applyToBadges: Boolean = false,
    val applyToCards: Boolean = false
)

val LocalCustomModUiEffect = staticCompositionLocalOf { CustomModUiEffect() }

fun resolveActiveCustomModEffect(customMods: List<CustomMod>): CustomModUiEffect {
    val active = customMods.filter { it.enabled && it.uiElements.isNotEmpty() }
    if (active.isEmpty()) return CustomModUiEffect()

    var corner: ModCornerPreset? = null
    var borderDp: Float? = null
    var textScale: Float? = null
    var disableMotion = false
    var highContrast = false
    var boldHeadings = false
    var accentHex: Long? = null
    var applyToHeader = false
    var applyToFab = false
    var applyToBadges = false
    var applyToCards = false

    for (mod in active) {
        if (ModUiElement.BUTTON_CORNERS in mod.uiElements) {
            corner = mod.cornerPreset
        }
        if (ModUiElement.CARD_BORDERS in mod.uiElements) {
            borderDp = mod.borderPreset.widthDp
            applyToCards = true
        }
        if (ModUiElement.SURFACE_STYLE in mod.uiElements) {
            applyToCards = true
        }
        if (ModUiElement.TYPOGRAPHY_SCALE in mod.uiElements) {
            textScale = mod.textScalePreset.multiplier
        }
        if (ModUiElement.FONT_WEIGHT in mod.uiElements) {
            boldHeadings = true
        }
        if (ModUiElement.MOTION in mod.uiElements && !mod.motionPreset.animateColors) {
            disableMotion = true
        }
        if (ModUiElement.CONTRAST in mod.uiElements && mod.highContrast) {
            highContrast = true
        }
        if (mod.accentPreset.hex != null) {
            if (ModUiElement.HEADER_TINT in mod.uiElements) {
                accentHex = mod.accentPreset.hex
                applyToHeader = true
            }
            if (ModUiElement.FAB_STYLE in mod.uiElements) {
                accentHex = mod.accentPreset.hex
                applyToFab = true
            }
            if (ModUiElement.BADGE_STYLE in mod.uiElements) {
                accentHex = mod.accentPreset.hex
                applyToBadges = true
            }
            if (accentHex == null) {
                accentHex = mod.accentPreset.hex
            }
        }
    }

    return CustomModUiEffect(
        hasActiveOverride = true,
        cornerPreset = corner,
        borderWidthDp = borderDp,
        textScaleMultiplier = textScale,
        disableMotion = disableMotion,
        highContrast = highContrast,
        boldHeadings = boldHeadings,
        accentHex = accentHex,
        applyToHeader = applyToHeader,
        applyToFab = applyToFab,
        applyToBadges = applyToBadges,
        applyToCards = applyToCards
    )
}

fun CustomMod.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("summary", summary)
    put("loader", loader.name)
    put("category", category.name)
    put("uiElements", JSONArray().apply { uiElements.forEach { put(it.name) } })
    put("cornerPreset", cornerPreset.name)
    put("borderPreset", borderPreset.name)
    put("textScalePreset", textScalePreset.name)
    put("motionPreset", motionPreset.name)
    put("accentPreset", accentPreset.name)
    put("highContrast", highContrast)
    put("enabled", enabled)
    put("createdAtMillis", createdAtMillis)
}

fun customModFromJson(obj: JSONObject): CustomMod? {
    val id = obj.optString("id").trim()
    val name = obj.optString("name").trim()
    if (id.isEmpty() || name.isEmpty()) return null
    val elementsArr = obj.optJSONArray("uiElements")
    val elements = buildSet {
        if (elementsArr != null) {
            for (i in 0 until elementsArr.length()) {
                ModUiElement.fromName(elementsArr.optString(i))?.let { add(it) }
            }
        }
    }.ifEmpty { setOf(ModUiElement.CARD_BORDERS) }
    val catName = obj.optString("category", ModCategory.UI_POLISH.name)
    val category = ModCategory.entries.firstOrNull { it != ModCategory.ALL && it.name == catName }
        ?: ModCategory.UI_POLISH
    return CustomMod(
        id = id,
        name = name.take(48),
        summary = obj.optString("summary", "").trim().take(120),
        loader = ModLoaderProfile.fromName(obj.optString("loader")),
        category = category,
        uiElements = elements,
        cornerPreset = ModCornerPreset.fromName(obj.optString("cornerPreset")),
        borderPreset = ModBorderPreset.fromName(obj.optString("borderPreset")),
        textScalePreset = ModTextScalePreset.fromName(obj.optString("textScalePreset")),
        motionPreset = ModMotionPreset.fromName(obj.optString("motionPreset")),
        accentPreset = ModAccentPreset.fromName(obj.optString("accentPreset")),
        highContrast = obj.optBoolean("highContrast", false),
        enabled = obj.optBoolean("enabled", true),
        createdAtMillis = obj.optLong("createdAtMillis", 0L)
    )
}

fun encodeCustomModList(mods: List<CustomMod>): String {
    val arr = JSONArray()
    mods.forEach { arr.put(it.toJson()) }
    return arr.toString()
}

fun decodeCustomModList(raw: String): List<CustomMod> {
    if (raw.isBlank()) return emptyList()
    return runCatching {
        val arr = JSONArray(raw)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                customModFromJson(obj)?.let { add(it) }
            }
        }
    }.getOrElse { emptyList() }
}
