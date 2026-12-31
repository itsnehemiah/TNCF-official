package com.example.data

import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs

/**
 * Single AI boundary for its.ai (Theme Studio + Haven-style Life Companion).
 *
 * Firebase setup was declined in this session, so this interface is currently backed
 * by [PlaceholderItsAiRepository] which returns clearly labeled preview responses
 * with no direct REST calls or embedded API keys. Once Firebase AI Logic is enabled,
 * a live Gemini implementation can be swapped in behind this same interface.
 */
interface ItsAiRepository {
    val isLiveConnected: Boolean
    suspend fun generateTheme(prompt: String): ItsAiResult<CustomThemePalette>
    suspend fun sendLifeChatMessage(
        history: List<ItsAiChatMessage>,
        userMessage: String,
        activeMood: LifeMood?,
        username: String,
        onPartialText: (String) -> Unit = {}
    ): ItsAiResult<ItsAiChatReply>
}

data class ItsAiChatReply(
    val text: String,
    val suggestedTheme: CustomThemePalette? = null
)

object ItsAiPresetPalettes {
    val peacefulSage = CustomThemePalette(
        id = "peaceful_sage",
        name = "Peaceful Sage",
        description = "Soft olive-green calm inspired by quiet morning gardens",
        primaryHex = 0xFF2F5D50L,
        secondaryHex = 0xFFC59B5FL,
        tertiaryHex = 0xFF7B5E57L,
        lightBackgroundHex = 0xFFF7FAF8L,
        lightSurfaceVariantHex = 0xFFEAF1EDL,
        darkBackgroundHex = 0xFF101B17L,
        darkSurfaceHex = 0xFF182923L,
        prefersDark = false
    )

    val warmSunset = CustomThemePalette(
        id = "warm_sunset",
        name = "Warm Sunset",
        description = "Amber skies and deep terracotta warmth for cozy evening reading",
        primaryHex = 0xFF8C3B2BL,
        secondaryHex = 0xFFD98A36L,
        tertiaryHex = 0xFF5D3A5EL,
        lightBackgroundHex = 0xFFFFF8F3L,
        lightSurfaceVariantHex = 0xFFF7EBE2L,
        darkBackgroundHex = 0xFF1C1311L,
        darkSurfaceHex = 0xFF2B1D19L,
        prefersDark = false
    )

    val midnightOcean = CustomThemePalette(
        id = "midnight_ocean",
        name = "Midnight Ocean",
        description = "Deep teal-blue waters paired with crisp coastal seafoam accents",
        primaryHex = 0xFF0E3D59L,
        secondaryHex = 0xFF2A9D8FL,
        tertiaryHex = 0xFFE76F51L,
        lightBackgroundHex = 0xFFF4F9FCL,
        lightSurfaceVariantHex = 0xFFE5F0F6L,
        darkBackgroundHex = 0xFF091621L,
        darkSurfaceHex = 0xFF112636L,
        prefersDark = true
    )

    val royalPlum = CustomThemePalette(
        id = "royal_plum",
        name = "Royal Plum",
        description = "Velvet plum and soft antique gold for quiet evening worship",
        primaryHex = 0xFF4A2545L,
        secondaryHex = 0xFFC89D46L,
        tertiaryHex = 0xFF7E4A6BL,
        lightBackgroundHex = 0xFFFCF8FBL,
        lightSurfaceVariantHex = 0xFFF3EBF1L,
        darkBackgroundHex = 0xFF170E16L,
        darkSurfaceHex = 0xFF261724L,
        prefersDark = false
    )

    val dawnRose = CustomThemePalette(
        id = "dawn_rose",
        name = "Dawn Rose",
        description = "Gentle dusty rose and linen ivory for a peaceful start to the day",
        primaryHex = 0xFF7D2E39L,
        secondaryHex = 0xFFB88648L,
        tertiaryHex = 0xFF4E6278L,
        lightBackgroundHex = 0xFFFFF8F9L,
        lightSurfaceVariantHex = 0xFFF8ECEEL,
        darkBackgroundHex = 0xFF1A1012L,
        darkSurfaceHex = 0xFF28191CL,
        prefersDark = false
    )

    val cathedralSapphire = CustomThemePalette(
        id = "cathedral_sapphire",
        name = "Cathedral Sapphire",
        description = "Sacred stained-glass sapphire balanced with radiant champagne gold",
        primaryHex = 0xFF1D3557L,
        secondaryHex = 0xFFD9A441L,
        tertiaryHex = 0xFF9B2C3EL,
        lightBackgroundHex = 0xFFF4F7FCL,
        lightSurfaceVariantHex = 0xFFE3ECF8L,
        darkBackgroundHex = 0xFF070F1EL,
        darkSurfaceHex = 0xFF11203AL,
        prefersDark = true
    )

    val cedarIvory = CustomThemePalette(
        id = "cedar_ivory",
        name = "Cedar & Ivory",
        description = "Quiet linen paper, warm sanctuary cedar, and muted bronze",
        primaryHex = 0xFF5C4033L,
        secondaryHex = 0xFFB08968L,
        tertiaryHex = 0xFF6B705CL,
        lightBackgroundHex = 0xFFFAF7F2L,
        lightSurfaceVariantHex = 0xFFEDE6DBL,
        darkBackgroundHex = 0xFF16110EL,
        darkSurfaceHex = 0xFF231B16L,
        prefersDark = false
    )

    val northernAurora = CustomThemePalette(
        id = "northern_aurora",
        name = "Northern Aurora",
        description = "Glowing emerald-teal ribbons dancing across deep arctic indigo",
        primaryHex = 0xFF0F4C5CL,
        secondaryHex = 0xFF2EC4B6L,
        tertiaryHex = 0xFF7B61FFL,
        lightBackgroundHex = 0xFFF2FAF9L,
        lightSurfaceVariantHex = 0xFFDFF2EFL,
        darkBackgroundHex = 0xFF06131AL,
        darkSurfaceHex = 0xFF0E232FL,
        prefersDark = true
    )

    val harvestAmber = CustomThemePalette(
        id = "harvest_amber",
        name = "Harvest Amber",
        description = "Golden wheat warmth, honeyed ochre, and deep olive accents",
        primaryHex = 0xFF8A5A17L,
        secondaryHex = 0xFFDFA02EL,
        tertiaryHex = 0xFF4F6D48L,
        lightBackgroundHex = 0xFFFFFBF3L,
        lightSurfaceVariantHex = 0xFFF7EED9L,
        darkBackgroundHex = 0xFF1A1409L,
        darkSurfaceHex = 0xFF29200FL,
        prefersDark = false
    )

    val obsidianGold = CustomThemePalette(
        id = "obsidian_gold",
        name = "Obsidian Gold",
        description = "True-contrast charcoal obsidian lit by crisp burnished gold",
        primaryHex = 0xFF1C1F26L,
        secondaryHex = 0xFFE6B84CL,
        tertiaryHex = 0xFF6E7F9BL,
        lightBackgroundHex = 0xFFF7F7F8L,
        lightSurfaceVariantHex = 0xFFE8EAEDL,
        darkBackgroundHex = 0xFF050608L,
        darkSurfaceHex = 0xFF111318L,
        prefersDark = true
    )

    val allPresets: List<CustomThemePalette> = listOf(
        peacefulSage,
        cathedralSapphire,
        warmSunset,
        northernAurora,
        midnightOcean,
        royalPlum,
        dawnRose,
        cedarIvory,
        harvestAmber,
        obsidianGold
    )
}

class PlaceholderItsAiRepository : ItsAiRepository {
    override val isLiveConnected: Boolean = false

    override suspend fun generateTheme(prompt: String): ItsAiResult<CustomThemePalette> {
        val clean = prompt.trim()
        if (clean.isEmpty()) {
            return ItsAiResult.Error("Describe a color mood or vibe first.")
        }
        delay(450L)
        val lower = clean.lowercase(Locale.getDefault())
        val matched = when {
            listOf("sage", "olive", "forest", "green", "nature", "garden", "peace", "mint", "leaf")
                .any { it in lower } -> ItsAiPresetPalettes.peacefulSage.copy(
                id = "custom_sage_${abs(clean.hashCode())}",
                name = buildThemeTitle(clean, "Peaceful Sage"),
                description = "Preview palette matched to \"$clean\""
            )

            listOf("sunset", "amber", "orange", "autumn", "warm", "cozy", "coffee", "terracotta", "gold", "honey")
                .any { it in lower } -> ItsAiPresetPalettes.warmSunset.copy(
                id = "custom_sunset_${abs(clean.hashCode())}",
                name = buildThemeTitle(clean, "Warm Sunset"),
                description = "Preview palette matched to \"$clean\""
            )

            listOf("ocean", "sea", "blue", "sky", "night", "midnight", "teal", "water", "rain", "dark")
                .any { it in lower } -> ItsAiPresetPalettes.midnightOcean.copy(
                id = "custom_ocean_${abs(clean.hashCode())}",
                name = buildThemeTitle(clean, "Midnight Ocean"),
                description = "Preview palette matched to \"$clean\"",
                prefersDark = "dark" in lower || "night" in lower || "midnight" in lower
            )

            listOf("plum", "purple", "violet", "lavender", "royal", "lilac", "berry")
                .any { it in lower } -> ItsAiPresetPalettes.royalPlum.copy(
                id = "custom_plum_${abs(clean.hashCode())}",
                name = buildThemeTitle(clean, "Royal Plum"),
                description = "Preview palette matched to \"$clean\""
            )

            listOf("rose", "pink", "dawn", "floral", "blush", "red", "crimson", "cherry")
                .any { it in lower } -> ItsAiPresetPalettes.dawnRose.copy(
                id = "custom_rose_${abs(clean.hashCode())}",
                name = buildThemeTitle(clean, "Dawn Rose"),
                description = "Preview palette matched to \"$clean\""
            )

            else -> {
                val base = ItsAiPresetPalettes.allPresets[abs(clean.hashCode()) % ItsAiPresetPalettes.allPresets.size]
                base.copy(
                    id = "custom_prompt_${abs(clean.hashCode())}",
                    name = buildThemeTitle(clean, base.name),
                    description = "Preview palette inspired by \"$clean\""
                )
            }
        }
        return ItsAiResult.Success(
            data = matched,
            isPreview = true,
            notice = "Preview mode: enable Firebase AI Logic for live Gemini theme generation."
        )
    }

    override suspend fun sendLifeChatMessage(
        history: List<ItsAiChatMessage>,
        userMessage: String,
        activeMood: LifeMood?,
        username: String,
        onPartialText: (String) -> Unit
    ): ItsAiResult<ItsAiChatReply> {
        val clean = userMessage.trim()
        if (clean.isEmpty()) {
            return ItsAiResult.Error("Write a thought or question to chat with its.ai.")
        }
        delay(550L)
        val lower = clean.lowercase(Locale.getDefault())
        val namePrefix = if (username.isNotBlank()) "$username, " else ""

        val reply = when {
            listOf("theme", "color", "colour", "palette", "dark mode", "look").any { it in lower } -> {
                ItsAiChatReply(
                    text = "${namePrefix}I'm just here to talk with you about life. To create or change app colors, head over to the Themes tab next to Photos."
                )
            }

            listOf("stress", "anxious", "anxiety", "overwhelm", "panic", "worried", "worry").any { it in lower } ||
                activeMood == LifeMood.STRESSED -> {
                ItsAiChatReply(
                    text = "${namePrefix}pause with me for ten slow seconds. Inhale gently for 4 counts, hold for 4, and exhale for 6.\n\n" +
                        "You don't have to solve everything in one hour. Try naming just one small, kind next step—and leave the rest in God's hands for tonight (\"Cast all your anxiety on him because he cares for you\" — 1 Peter 5:7)."
                )
            }

            listOf("lonely", "alone", "miss", "isolated", "sad", "hurt", "cry").any { it in lower } ||
                activeMood == LifeMood.LONELY -> {
                ItsAiChatReply(
                    text = "${namePrefix}it takes courage to say that out loud. Even on quiet days when no one seems nearby, you are deeply seen and loved.\n\n" +
                        "One gentle idea: send a short hello to a friend or family member, or drop a note in the TNCF Prayer section so fellowship can stand with you."
                )
            }

            listOf("tired", "sleep", "exhaust", "burnout", "drained", "rest").any { it in lower } ||
                activeMood == LifeMood.TIRED -> {
                ItsAiChatReply(
                    text = "${namePrefix}your body and mind are asking for kindness, not more hustle. Lower the screen brightness, take a sip of water, and give yourself permission to put unfinished tasks down until tomorrow.\n\n" +
                        "If you'd like, you can switch to a softer evening theme below to help wind down."
                )
            }

            listOf("grateful", "thank", "blessed", "happy", "joy", "win", "celebrate").any { it in lower } ||
                activeMood == LifeMood.GRATEFUL -> {
                ItsAiChatReply(
                    text = "I love hearing that! ${namePrefix}write down 3 specific details from today—even tiny ones like warm tea, a kind text, or a peaceful walk. Naming gratitude trains the heart to spot grace even on harder days."
                )
            }

            listOf("prayer", "pray", "god", "jesus", "bible", "verse", "faith").any { it in lower } -> {
                ItsAiChatReply(
                    text = "Here is a short prayer you can make your own today:\n\n" +
                        "\"Lord Jesus, steady my heart and clear my mind. Give me wisdom for what is right in front of me, peace for what I cannot control, and grace to love others well today. Amen.\""
                )
            }

            listOf("habit", "goal", "focus", "study", "work", "procrastin", "plan").any { it in lower } -> {
                ItsAiChatReply(
                    text = "Let's keep it light and doable. Pick just **one** anchor task for the next 20 minutes, silence notifications, and step away for a 5-minute stretch right after. What's the smallest version of that task you could start right now?"
                )
            }

            else -> {
                ItsAiChatReply(
                    text = "${namePrefix}I'm just here to talk with you about life, your day, and what's on your mind — nothing outside that. How are you feeling today?"
                )
            }
        }

        return ItsAiResult.Success(
            data = reply,
            isPreview = true,
            notice = "Preview mode: enable Firebase AI Logic for live Gemini responses."
        )
    }

    private fun buildThemeTitle(rawPrompt: String, fallback: String): String {
        val words = rawPrompt
            .replace(Regex("[^A-Za-z0-9 ]"), " ")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.length > 2 }
            .take(2)
        if (words.isEmpty()) return fallback
        return words.joinToString(" ") { word ->
            word.lowercase(Locale.getDefault()).replaceFirstChar { it.titlecase(Locale.getDefault()) }
        }
    }
}
