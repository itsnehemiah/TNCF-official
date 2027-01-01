package com.example.data

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Lightweight, zero-overhead built-in mod loader profiles inspired by Minecraft's
 * loader ecosystem. No external code or binaries are ever downloaded or loaded —
 * each profile tunes pure Jetpack Compose UI tokens and tracks compact boolean overrides.
 */
enum class ModLoaderProfile(
    val displayName: String,
    val tierLabel: String,
    val uiDetailLevel: Int,
    val ramLevel: Int,
    val uiQualityBadge: String,
    val tagline: String,
    val description: String,
    val isDefaultRecommended: Boolean
) {
    FABRIC(
        displayName = "Fabric",
        tierLabel = "Lite",
        uiDetailLevel = 3,
        ramLevel = 1,
        uiQualityBadge = "High UI • Lite",
        tagline = "Built-in default · Built for every phone",
        description = "Maximum UI clarity with crisp borders, fast surfaces, and ultra-lite RAM & storage overhead.",
        isDefaultRecommended = true
    ),
    QUILT(
        displayName = "Quilt",
        tierLabel = "Medium",
        uiDetailLevel = 2,
        ramLevel = 1,
        uiQualityBadge = "Balanced UI • Lite",
        tagline = "Smooth layered cards · Low footprint",
        description = "Balanced tonal depth and gentle transitions while staying featherweight on memory and battery.",
        isDefaultRecommended = false
    ),
    NEOFORGE(
        displayName = "NeoForge",
        tierLabel = "High",
        uiDetailLevel = 3,
        ramLevel = 1,
        uiQualityBadge = "Rich UI • Lite",
        tagline = "Expressive accent styling · Zero bloat",
        description = "Bold outlines, richer container contrast, and high-craft accents using pure vector UI with no heavy shaders.",
        isDefaultRecommended = false
    );

    companion object {
        fun fromName(raw: String?): ModLoaderProfile =
            entries.firstOrNull { it.name == raw } ?: FABRIC
    }
}

enum class ModCategory(val label: String) {
    ALL("All"),
    UI_POLISH("UI Polish"),
    PERFORMANCE("Performance"),
    MEMORY("Memory & RAM"),
    STORAGE("Storage Saver"),
    TYPOGRAPHY("Typography"),
    MOTION("Motion & FPS"),
    READING("Bible & Reading"),
    AUDIO("Songs & Audio"),
    BATTERY("Battery"),
    ACCESSIBILITY("Accessibility")
}

data class BuiltInMod(
    val id: String,
    val number: Int,
    val name: String,
    val summary: String,
    val category: ModCategory,
    val loader: ModLoaderProfile,
    val defaultEnabled: Boolean,
    val estimatedBytes: Int
) {
    val codeLabel: String
        get() = "#${number.toString().padStart(4, '0')}"

    val footprintLabel: String
        get() = if (estimatedBytes < 1024) "${estimatedBytes} B" else "${estimatedBytes / 1024.0} KB"
}

val LocalModLoaderProfile = staticCompositionLocalOf { ModLoaderProfile.FABRIC }

object ModLoaderCatalog {
    const val TOTAL_MOD_COUNT = 1_000

    private val categoryPrefixes: Map<ModCategory, List<String>> = mapOf(
        ModCategory.UI_POLISH to listOf(
            "Sodium UI", "Iris Contrast", "Indium Borders", "Continuity Cards", "Crisp Outline",
            "Refined Pill", "Clean Elevation", "Vector Crest", "Glassless Sheen", "Sanctuary Chrome"
        ),
        ModCategory.PERFORMANCE to listOf(
            "Lithium Core", "Krypton Fast", "ImmediatelyFast", "EntityTrim", "DrawBatch",
            "FrameGuard", "FastLayout", "ComposeSkip", "RenderLite", "SmoothScroll"
        ),
        ModCategory.MEMORY to listOf(
            "FerriteCore", "HydrogenTrim", "ModernFix", "LeakShield", "PoolReuse",
            "CompactState", "ZeroCopy", "SlimCache", "LowHeap", "TinyBitmaps"
        ),
        ModCategory.STORAGE to listOf(
            "SlimStore", "DeltaPrefs", "AssetPack", "TinyLogs", "TrimTemp",
            "CompactIndex", "PruneCache", "LightDB", "CleanDisk", "EcoSave"
        ),
        ModCategory.TYPOGRAPHY to listOf(
            "ClearType", "SerifCrisp", "KerningTune", "LineHeight", "SubpixelPro",
            "VerseFont", "GlyphClean", "SharpHeading", "ReadableBody", "HintingLite"
        ),
        ModCategory.MOTION to listOf(
            "MotionLite", "SpringSoft", "VSyncLock", "TickSmooth", "FadeTrim",
            "SnapScroll", "EasingCurve", "NoJank", "RefreshSync", "CalmGlide"
        ),
        ModCategory.READING to listOf(
            "VerseFocus", "ChapterPin", "RedLetter", "QuietMargin", "NightPaper",
            "ScrollAnchor", "PageMark", "SplitRead", "CleanQuote", "WarmLamp"
        ),
        ModCategory.AUDIO to listOf(
            "ChimeLite", "LowLatency", "SoundTrim", "FocusGuard", "LyricSync",
            "HymnClear", "PitchSafe", "MuteFade", "CleanMix", "ZeroPop"
        ),
        ModCategory.BATTERY to listOf(
            "IdleSleep", "DozeFriendly", "DarkEco", "HeatGuard", "WakeTrim",
            "SyncThrottle", "ScreenDim", "QuietPoll", "CoolFrame", "EcoIdle"
        ),
        ModCategory.ACCESSIBILITY to listOf(
            "Touch48", "HighContrast", "TalkBackTag", "FocusRing", "BoldLabel",
            "ColorSafe", "CalmFlash", "LargeTap", "ClearIcon", "ZoomSafe"
        )
    )

    private val variantSuffixes = listOf(
        "Core", "Lite", "Plus", "Pro", "Ultra",
        "Boost", "Guard", "Edge", "Refine", "Prime"
    )

    private val categoryDescriptions: Map<ModCategory, String> = mapOf(
        ModCategory.UI_POLISH to "Sharpens card borders, pill contrast, and header alignment with pure Compose vectors.",
        ModCategory.PERFORMANCE to "Keeps recompositions minimal and scrolling locked smoothly on entry-level devices.",
        ModCategory.MEMORY to "Reduces retained object churn and trims unnecessary in-memory caches for low RAM.",
        ModCategory.STORAGE to "Compacts saved preferences to tiny delta keys with zero downloaded asset bloat.",
        ModCategory.TYPOGRAPHY to "Balances spacing, hierarchy, and contrast so scripture and lyrics stay crisp.",
        ModCategory.MOTION to "Prefers lightweight fade and spring timings that avoid dropped frames.",
        ModCategory.READING to "Keeps chapter navigation, verse spacing, and reading surfaces calm and uncluttered.",
        ModCategory.AUDIO to "Keeps startup chimes and playback lifecycle clean with rapid resource release.",
        ModCategory.BATTERY to "Limits background work and encourages calm, low-heat rendering on every phone.",
        ModCategory.ACCESSIBILITY to "Reinforces readable labels, clear touch bounds, and high-contrast visual cues."
    )

    private val activeCategories = listOf(
        ModCategory.UI_POLISH,
        ModCategory.PERFORMANCE,
        ModCategory.MEMORY,
        ModCategory.STORAGE,
        ModCategory.TYPOGRAPHY,
        ModCategory.MOTION,
        ModCategory.READING,
        ModCategory.AUDIO,
        ModCategory.BATTERY,
        ModCategory.ACCESSIBILITY
    )

    /**
     * Exact 1,000 deterministic built-in mods:
     * - 500 Fabric (Lite + High UI Clarity, indices 0..499)
     * - 300 Quilt (Medium Balanced, indices 500..799)
     * - 200 NeoForge (High Rich UI, indices 800..999)
     * Every mod stays featherweight (0 extra APK assets / 0 background RAM).
     */
    val allMods: List<BuiltInMod> by lazy {
        val list = ArrayList<BuiltInMod>(TOTAL_MOD_COUNT)
        for (i in 0 until TOTAL_MOD_COUNT) {
            val number = i + 1
            val category = activeCategories[i % activeCategories.size]
            val slot = i / activeCategories.size // 0..99 within category
            val prefixes = categoryPrefixes.getValue(category)
            val prefix = prefixes[slot / variantSuffixes.size]
            val suffix = variantSuffixes[slot % variantSuffixes.size]

            val loader = when {
                number <= 500 -> ModLoaderProfile.FABRIC
                number <= 800 -> ModLoaderProfile.QUILT
                else -> ModLoaderProfile.NEOFORGE
            }
            val defaultEnabled = loader == ModLoaderProfile.FABRIC && slot < 4
            val estimatedBytes = when (loader) {
                ModLoaderProfile.FABRIC -> 8 + (slot % 7) * 4
                ModLoaderProfile.QUILT -> 12 + (slot % 9) * 4
                ModLoaderProfile.NEOFORGE -> 16 + (slot % 10) * 4
            }
            val modId = "mod_${number.toString().padStart(4, '0')}"
            val tierTag = when (loader) {
                ModLoaderProfile.FABRIC -> "Lite High-UI"
                ModLoaderProfile.QUILT -> "Medium Lite"
                ModLoaderProfile.NEOFORGE -> "High Lite"
            }
            list.add(
                BuiltInMod(
                    id = modId,
                    number = number,
                    name = "$prefix $suffix",
                    summary = "${categoryDescriptions.getValue(category)} ($tierTag)",
                    category = category,
                    loader = loader,
                    defaultEnabled = defaultEnabled,
                    estimatedBytes = estimatedBytes
                )
            )
        }
        list
    }

    val fabricCount: Int = 500
    val quiltCount: Int = 300
    val neoforgeCount: Int = 200

    private val defaultById: Map<String, Boolean> by lazy {
        allMods.associate { it.id to it.defaultEnabled }
    }

    fun defaultFor(modId: String): Boolean = defaultById[modId] ?: false

    fun resolveModEnabled(modId: String, overrides: Set<String>, defaultEnabled: Boolean = defaultFor(modId)): Boolean =
        when {
            "$modId:1" in overrides -> true
            "$modId:0" in overrides -> false
            else -> defaultEnabled
        }

    fun isModModified(modId: String, overrides: Set<String>): Boolean =
        "$modId:1" in overrides || "$modId:0" in overrides

    fun countEnabled(overrides: Set<String>, loader: ModLoaderProfile? = null): Int =
        allMods.count { mod ->
            (loader == null || mod.loader == loader) &&
                resolveModEnabled(mod.id, overrides, mod.defaultEnabled)
        }

    fun estimateOverridesBytes(overrides: Set<String>): Int =
        overrides.sumOf { it.length + 2 }
}

fun Set<String>.withModOverride(modId: String, enabled: Boolean, defaultEnabled: Boolean): Set<String> {
    val cleaned = this - "$modId:1" - "$modId:0"
    return if (enabled == defaultEnabled) cleaned else cleaned + "$modId:${if (enabled) "1" else "0"}"
}
