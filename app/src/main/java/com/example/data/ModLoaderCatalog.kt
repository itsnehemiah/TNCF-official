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
    val estimatedBytes: Int,
    val uiElementsLabel: String,
    val isClassic: Boolean = false
) {
    val codeLabel: String
        get() = "${loader.shortCode}-${number.toString().padStart(4, '0')}"

    val footprintLabel: String
        get() = if (estimatedBytes < 1024) "${estimatedBytes} B" else "${estimatedBytes / 1024.0} KB"
}

private data class ClassicModSeed(
    val name: String,
    val summary: String,
    val category: ModCategory,
    val loader: ModLoaderProfile,
    val estimatedBytes: Int = 12
)

val ModLoaderProfile.shortCode: String
    get() = when (this) {
        ModLoaderProfile.FABRIC -> "FAB"
        ModLoaderProfile.QUILT -> "QLT"
        ModLoaderProfile.NEOFORGE -> "NEO"
    }

val LocalModLoaderProfile = staticCompositionLocalOf { ModLoaderProfile.FABRIC }

object ModLoaderCatalog {
    const val MODS_PER_LOADER = 1_000
    const val TOTAL_MOD_COUNT = MODS_PER_LOADER * 3

    private val classicSeeds: List<ClassicModSeed> = listOf(
        // --- Fabric Performance Classics (20 — ON by default) ---
        ClassicModSeed("Sodium", "Lightweight card & surface rendering clarity tuned for every phone.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("Lithium", "Low-overhead layout & recomposition guard that keeps frames steady.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("Phosphor", "Balanced contrast & tonal lighting pass without heavy shaders.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("Starlight", "Ultra-fast theme token lookup with zero-jank screen paints.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("FerriteCore", "Compact state footprint that keeps memory usage extra lean.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 8),
        ClassicModSeed("Krypton", "Slim sync & lightweight update batching for snappy controls.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("ImmediatelyFast", "Crisp icon & text draw batching cues for smooth scrolling.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("EntityCulling", "Skips off-screen Compose list work so long lists stay instant.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("ModernFix", "Streamlined startup & tidy preference defaults with zero bloat.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("Dynamic FPS", "Calm low-power rendering when menus and dialogs sit idle.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 8),
        ClassicModSeed("LazyDFU", "Defers catalog creation until Developer Options → Mods opens.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 8),
        ClassicModSeed("MemoryLeakFix", "Prompt cleanup of transient dialog state and listeners.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("SmoothBoot", "Even frame pacing during cold app launch on budget devices.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("FastLoad", "Quick tab switching without redundant layout recalculations.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("Cull Leaves", "Trims unnecessary decorative redraws on compact screens.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 8),
        ClassicModSeed("Very Many Players", "Keeps large 3,000-mod lists responsive while filtering.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("Alternate Current", "Predictable state flow updates with minimal object churn.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("ThreadTweak", "Keeps background preference I/O cleanly off the UI thread.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("DashLoader", "Reuses shared style strings and tokens for instant redraws.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("Exordium", "Calm HUD chrome update rhythm that helps save battery.", ModCategory.PERFORMANCE, ModLoaderProfile.FABRIC, 8),

        // --- Fabric UI & QoL Classics (15 — OFF by default) ---
        ClassicModSeed("Iris Shaders Lite", "Crisp tonal depth with zero heavy GPU shader overhead.", ModCategory.UI_POLISH, ModLoaderProfile.FABRIC, 16),
        ClassicModSeed("Indium", "Sharp vector card borders and clean section dividers.", ModCategory.UI_POLISH, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("Continuity", "Seamless rounded card corners matched across every screen.", ModCategory.UI_POLISH, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("Sodium Extra", "Extra spacing, pill, and density polish options.", ModCategory.UI_POLISH, ModLoaderProfile.FABRIC, 14),
        ClassicModSeed("Reese's Mod Grid", "Tidy scrollable filter strip for browsing huge catalogs.", ModCategory.UI_POLISH, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("ModMenu Lite", "Compact mod summary cards with crisp status badges.", ModCategory.UI_POLISH, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("Cloth Config UI", "Clean dialog spacing and grouped toggle sections.", ModCategory.UI_POLISH, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("BetterF3", "Clear monospace diagnostics and byte-size readouts.", ModCategory.ACCESSIBILITY, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("Zoomify", "Comfortable larger text scale presets for reading.", ModCategory.TYPOGRAPHY, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("LambDynamicLights", "Warm evening reading tint cues without extra cost.", ModCategory.READING, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("AppleSkin", "Clear mini-meters and progress indicators.", ModCategory.UI_POLISH, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("Jade", "Concise inline captions showing linked UI elements.", ModCategory.ACCESSIBILITY, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("Mouse Tweaks", "Effortless scroll rhythm and generous 48 dp taps.", ModCategory.ACCESSIBILITY, ModLoaderProfile.FABRIC, 10),
        ClassicModSeed("Blur Lite", "Soft calm scrim behind modal popups and dialogs.", ModCategory.MOTION, ModLoaderProfile.FABRIC, 12),
        ClassicModSeed("Logical Zoom", "Focused scripture view with minimal screen clutter.", ModCategory.READING, ModLoaderProfile.FABRIC, 10),

        // --- Quilt Classics (15 — OFF by default) ---
        ClassicModSeed("Quilt Standard Lib", "Balanced tonal layer tokens tuned for Quilt.", ModCategory.UI_POLISH, ModLoaderProfile.QUILT, 16),
        ClassicModSeed("Quilted Fabric API", "Consistent cross-loader UI preset naming.", ModCategory.PERFORMANCE, ModLoaderProfile.QUILT, 14),
        ClassicModSeed("QSL Core Lite", "Featherweight defaults balanced for mid-tier phones.", ModCategory.MEMORY, ModLoaderProfile.QUILT, 12),
        ClassicModSeed("Presence Footsteps", "Subtle tap polish paired cleanly with gentle chimes.", ModCategory.AUDIO, ModLoaderProfile.QUILT, 14),
        ClassicModSeed("AmbientSounds Lite", "Clean MediaPlayer lifecycle for startup chimes.", ModCategory.AUDIO, ModLoaderProfile.QUILT, 14),
        ClassicModSeed("Effective Lite", "Gentle fade transitions across dialog open and close.", ModCategory.MOTION, ModLoaderProfile.QUILT, 14),
        ClassicModSeed("Visuality Lite", "Soft accent highlights and refined badge dots.", ModCategory.UI_POLISH, ModLoaderProfile.QUILT, 14),
        ClassicModSeed("Falling Leaves", "Calm seasonal mood preset with low motion cost.", ModCategory.MOTION, ModLoaderProfile.QUILT, 16),
        ClassicModSeed("Wakes Lite", "Subtle scroll-edge polish for long reading lists.", ModCategory.MOTION, ModLoaderProfile.QUILT, 14),
        ClassicModSeed("Sound Physics Lite", "Balanced audio focus handling and quick release.", ModCategory.AUDIO, ModLoaderProfile.QUILT, 14),
        ClassicModSeed("Euphoria Contrast", "Vibrant daylight-readable highlights on cards.", ModCategory.ACCESSIBILITY, ModLoaderProfile.QUILT, 14),
        ClassicModSeed("Detail Armor Bar", "Crisp visual meters on loader profile cards.", ModCategory.UI_POLISH, ModLoaderProfile.QUILT, 12),
        ClassicModSeed("Advancement Plaques", "Tidy celebratory streak banners in challenges.", ModCategory.TYPOGRAPHY, ModLoaderProfile.QUILT, 12),
        ClassicModSeed("Chat Heads Lite", "Compact author initials on prayer request cards.", ModCategory.UI_POLISH, ModLoaderProfile.QUILT, 12),
        ClassicModSeed("Bookshelf UI", "Calm library layout spacing for Bible chapters.", ModCategory.READING, ModLoaderProfile.QUILT, 12),

        // --- NeoForge Classics (15 — OFF by default) ---
        ClassicModSeed("NeoForge Core UI", "Expressive outlines & richer container contrast.", ModCategory.UI_POLISH, ModLoaderProfile.NEOFORGE, 18),
        ClassicModSeed("Embeddium Lite", "High-clarity NeoForge rendering clarity preset.", ModCategory.PERFORMANCE, ModLoaderProfile.NEOFORGE, 16),
        ClassicModSeed("Oculus Contrast", "Deep sanctuary contrast without heavy shader lag.", ModCategory.UI_POLISH, ModLoaderProfile.NEOFORGE, 18),
        ClassicModSeed("Rubidium Fast", "Responsive list recycling tuned for NeoForge.", ModCategory.PERFORMANCE, ModLoaderProfile.NEOFORGE, 16),
        ClassicModSeed("Create Kinetic", "Lively spring feel that stays gentle on RAM.", ModCategory.MOTION, ModLoaderProfile.NEOFORGE, 18),
        ClassicModSeed("Quark Tweaks", "Thoughtful small polish touches across tabs.", ModCategory.UI_POLISH, ModLoaderProfile.NEOFORGE, 16),
        ClassicModSeed("Curios Badges", "Refined pill badges and compact metadata chips.", ModCategory.UI_POLISH, ModLoaderProfile.NEOFORGE, 16),
        ClassicModSeed("Waystones Nav", "Quick jump shortcuts across core app screens.", ModCategory.MOTION, ModLoaderProfile.NEOFORGE, 16),
        ClassicModSeed("Comforts Night", "Cozy low-glare reading tones for evening use.", ModCategory.READING, ModLoaderProfile.NEOFORGE, 16),
        ClassicModSeed("Farmer's Paper", "Warm parchment-inspired calm card surface preset.", ModCategory.READING, ModLoaderProfile.NEOFORGE, 16),
        ClassicModSeed("Sophisticated Store", "Tidy delta preference view with tiny storage use.", ModCategory.STORAGE, ModLoaderProfile.NEOFORGE, 14),
        ClassicModSeed("JEI Quick Index", "Instant search across all 3,000 built-in mods.", ModCategory.STORAGE, ModLoaderProfile.NEOFORGE, 14),
        ClassicModSeed("Journey Waypoints", "Clear bookmarks for favorite verses & songs.", ModCategory.READING, ModLoaderProfile.NEOFORGE, 16),
        ClassicModSeed("Xaero Mini Layout", "Compact header overview with balanced cards.", ModCategory.UI_POLISH, ModLoaderProfile.NEOFORGE, 16),
        ClassicModSeed("Litematica Grid", "Precision 8 dp alignment cues across lists.", ModCategory.TYPOGRAPHY, ModLoaderProfile.NEOFORGE, 14)
    )

    val classicCount: Int = classicSeeds.size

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

    private val loaderStylePrefix: Map<ModLoaderProfile, String> = mapOf(
        ModLoaderProfile.FABRIC to "Lite High-UI",
        ModLoaderProfile.QUILT to "Medium Balanced",
        ModLoaderProfile.NEOFORGE to "High Rich-UI"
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

    private val categoryUiElementsLabel: Map<ModCategory, String> = mapOf(
        ModCategory.UI_POLISH to "Card Borders · Surface Style · Badges & Chips",
        ModCategory.PERFORMANCE to "Motion & Speed · Card Density",
        ModCategory.MEMORY to "Surface Style · Motion & Speed",
        ModCategory.STORAGE to "Badges & Chips · Card Density",
        ModCategory.TYPOGRAPHY to "Typography Scale · Bold Headings",
        ModCategory.MOTION to "Motion & Speed · Nav Bar Style",
        ModCategory.READING to "Card Density · Typography Scale · Surface Style",
        ModCategory.AUDIO to "FAB Accent · Motion & Speed",
        ModCategory.BATTERY to "Contrast Boost · Header Tint · Motion & Speed",
        ModCategory.ACCESSIBILITY to "Contrast Boost · Bold Headings · Button Corners"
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
     * Exact 3,000 deterministic built-in mods (1,000 per loader, 100 per category):
     * - 65 curated classic fan-favorite presets placed right at the top of their loader.
     * - Default enabled state: ALL mods OFF except ALL 100 Fabric PERFORMANCE mods ON.
     * Summary and UI element labels are shared per (loader, category) to keep RAM ultra-low.
     */
    val allMods: List<BuiltInMod> by lazy {
        val list = ArrayList<BuiltInMod>(TOTAL_MOD_COUNT)
        val loaders = ModLoaderProfile.entries
        val sharedSummaries = HashMap<Pair<ModLoaderProfile, ModCategory>, String>(loaders.size * activeCategories.size)
        for (loader in loaders) {
            val tierTag = loaderStylePrefix.getValue(loader)
            for (category in activeCategories) {
                sharedSummaries[loader to category] = "${categoryDescriptions.getValue(category)} ($tierTag)"
            }
        }

        val perCategoryTarget = MODS_PER_LOADER / activeCategories.size // 100
        for (loader in loaders) {
            val idPrefix = loader.name.lowercase()
            val loaderClassics = classicSeeds.filter { it.loader == loader }
            val emittedByCategory = HashMap<ModCategory, Int>(activeCategories.size)
            var nextNumber = 1

            // 1. Emit curated classic fan-favorite mods first so they appear right at the top.
            for (seed in loaderClassics) {
                val number = nextNumber++
                emittedByCategory[seed.category] = (emittedByCategory[seed.category] ?: 0) + 1
                val defaultEnabled = loader == ModLoaderProfile.FABRIC && seed.category == ModCategory.PERFORMANCE
                list.add(
                    BuiltInMod(
                        id = "${idPrefix}_${number.toString().padStart(4, '0')}",
                        number = number,
                        name = seed.name,
                        summary = seed.summary,
                        category = seed.category,
                        loader = loader,
                        defaultEnabled = defaultEnabled,
                        estimatedBytes = seed.estimatedBytes,
                        uiElementsLabel = categoryUiElementsLabel.getValue(seed.category),
                        isClassic = true
                    )
                )
            }

            // 2. Fill remaining slots per category to keep exact 100/category = 1,000/loader.
            val remainingSlots = MODS_PER_LOADER - loaderClassics.size
            var catCursor = 0
            for (r in 0 until remainingSlots) {
                var category = activeCategories[catCursor % activeCategories.size]
                while ((emittedByCategory[category] ?: 0) >= perCategoryTarget) {
                    catCursor++
                    category = activeCategories[catCursor % activeCategories.size]
                }
                catCursor++
                val slot = emittedByCategory[category] ?: 0
                emittedByCategory[category] = slot + 1

                val number = nextNumber++
                val prefixes = categoryPrefixes.getValue(category)
                val prefix = prefixes[slot / variantSuffixes.size]
                val suffix = variantSuffixes[slot % variantSuffixes.size]
                val defaultEnabled = loader == ModLoaderProfile.FABRIC && category == ModCategory.PERFORMANCE
                val estimatedBytes = when (loader) {
                    ModLoaderProfile.FABRIC -> 8 + (slot % 7) * 4
                    ModLoaderProfile.QUILT -> 12 + (slot % 9) * 4
                    ModLoaderProfile.NEOFORGE -> 16 + (slot % 10) * 4
                }
                list.add(
                    BuiltInMod(
                        id = "${idPrefix}_${number.toString().padStart(4, '0')}",
                        number = number,
                        name = "$prefix $suffix",
                        summary = sharedSummaries.getValue(loader to category),
                        category = category,
                        loader = loader,
                        defaultEnabled = defaultEnabled,
                        estimatedBytes = estimatedBytes,
                        uiElementsLabel = categoryUiElementsLabel.getValue(category),
                        isClassic = false
                    )
                )
            }
        }
        list
    }

    val fabricCount: Int = MODS_PER_LOADER
    val quiltCount: Int = MODS_PER_LOADER
    val neoforgeCount: Int = MODS_PER_LOADER
    val defaultEnabledCount: Int = MODS_PER_LOADER / activeCategories.size // 100 (Fabric Performance only)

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
