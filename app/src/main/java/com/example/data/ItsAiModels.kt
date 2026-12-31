package com.example.data

import org.json.JSONObject

data class CustomThemePalette(
    val id: String,
    val name: String,
    val description: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long,
    val lightBackgroundHex: Long,
    val lightSurfaceVariantHex: Long,
    val darkBackgroundHex: Long,
    val darkSurfaceHex: Long,
    val prefersDark: Boolean = false
) {
    fun toJson(): String = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("description", description)
        put("primaryHex", primaryHex)
        put("secondaryHex", secondaryHex)
        put("tertiaryHex", tertiaryHex)
        put("lightBackgroundHex", lightBackgroundHex)
        put("lightSurfaceVariantHex", lightSurfaceVariantHex)
        put("darkBackgroundHex", darkBackgroundHex)
        put("darkSurfaceHex", darkSurfaceHex)
        put("prefersDark", prefersDark)
    }.toString()

    companion object {
        fun fromJson(raw: String): CustomThemePalette? {
            if (raw.isBlank()) return null
            return runCatching {
                val obj = JSONObject(raw)
                val id = obj.optString("id").ifBlank { return null }
                CustomThemePalette(
                    id = id,
                    name = obj.optString("name", "Custom Theme"),
                    description = obj.optString("description", "Created with its.ai"),
                    primaryHex = obj.optLong("primaryHex", 0xFF132237L),
                    secondaryHex = obj.optLong("secondaryHex", 0xFFB6832AL),
                    tertiaryHex = obj.optLong("tertiaryHex", 0xFF7D2E39L),
                    lightBackgroundHex = obj.optLong("lightBackgroundHex", 0xFFFFFFFFL),
                    lightSurfaceVariantHex = obj.optLong("lightSurfaceVariantHex", 0xFFF1F3F7L),
                    darkBackgroundHex = obj.optLong("darkBackgroundHex", 0xFF0C1524L),
                    darkSurfaceHex = obj.optLong("darkSurfaceHex", 0xFF162338L),
                    prefersDark = obj.optBoolean("prefersDark", false)
                )
            }.getOrNull()
        }
    }
}

enum class ItsAiTab(val label: String) {
    LIFE_BOT("its.ai"),
    THEME_STUDIO("Theme Studio")
}

enum class LifeMood(val label: String, val checkInPrompt: String) {
    CALM("Calm", "I'm feeling calm today and want a gentle reflection."),
    STRESSED("Stressed", "I'm feeling stressed and overwhelmed right now."),
    GRATEFUL("Grateful", "I'm feeling grateful today and want to reflect on it."),
    TIRED("Tired", "I'm feeling tired and drained. Help me rest well."),
    LONELY("Lonely", "I'm feeling a bit lonely today."),
    HOPEFUL("Hopeful", "I'm feeling hopeful about what's ahead.")
}

data class ItsAiChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val isPreview: Boolean = false,
    val suggestedTheme: CustomThemePalette? = null
)

sealed interface ItsAiResult<out T> {
    data class Success<T>(
        val data: T,
        val isPreview: Boolean,
        val notice: String? = null
    ) : ItsAiResult<T>

    data class Error(val message: String) : ItsAiResult<Nothing>
}
