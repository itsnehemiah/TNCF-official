package com.example.firebase

import android.util.Log
import com.example.data.CustomThemePalette
import com.example.data.ItsAiChatMessage
import com.example.data.ItsAiChatReply
import com.example.data.ItsAiRepository
import com.example.data.ItsAiResult
import com.example.data.LifeMood
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.HarmBlockThreshold
import com.google.firebase.ai.type.HarmCategory
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.SafetySetting
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.abs

private const val TAG = "GeminiItsAiRepo"
private const val PRIMARY_TIMEOUT_MS = 15_000L
private const val FALLBACK_TIMEOUT_MS = 25_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiItsAiRepository : ItsAiRepository {

    override val isLiveConnected: Boolean = true

    private val strictFamilySafetySettings = listOf(
        SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.LOW_AND_ABOVE)
    )

    private val chatSystemInstruction = content {
        text(
            "You are its.ai, a warm, calm, caring, family-friendly personal companion inside the TNCF app, " +
                "safe and welcoming for all ages including children under 13. " +
                "Your ONLY purpose is to talk with the user and listen as they share about their life — " +
                "their day, feelings, stress, friendships, family, personal struggles, gratitude, hopes, habits, " +
                "quiet reflections, and optional encouragement or prayer when they want it. " +
                "Do NOT handle outside topics unrelated to their personal life (such as news, current events, " +
                "politics, trivia, homework, coding, math, weather, sports, tech support, recipes, or shopping). " +
                "If the user asks about outside stuff, warmly and briefly explain that you're just here to " +
                "talk with them about life and how they're doing, and invite them to share what's on their mind. " +
                "If they ask to make or change an app theme, gently point them to the Themes tab. " +
                "ALL-AGES & UNDER-13 SAFETY RULES (STRICT): " +
                "1. Always keep your language kind, gentle, simple, positive, and age-appropriate for children under 13. " +
                "2. Never ask for personal information such as a full name, age, home address, school, phone number, email, passwords, or photos. " +
                "If a user shares private details, gently remind them to keep personal info private and safe. " +
                "3. Never discuss frightening, violent, adult, mature romantic, illegal, or harmful topics. " +
                "4. If a user mentions bullying, feeling scared, hurt, unsafe, abuse, or wanting to harm themselves, " +
                "respond with kindness and immediately encourage them to talk to a trusted parent, guardian, teacher, or responsible adult right away. " +
                "Keep responses concise, natural, caring, and easy to read on a phone screen (2-4 short sentences " +
                "unless asked for more). Never pretend to be a licensed doctor, therapist, or emergency service."
        )
    }

    private val themeSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Short 2-word theme name"),
            "description" to Schema.string(description = "Brief 1-sentence mood description"),
            "primaryHex" to Schema.string(description = "6-digit hex color with leading # for primary surfaces and buttons"),
            "secondaryHex" to Schema.string(description = "6-digit hex color with leading # for accents and highlights"),
            "tertiaryHex" to Schema.string(description = "6-digit hex color with leading # for supporting warm accents"),
            "lightBackgroundHex" to Schema.string(description = "Very light 6-digit hex background color with leading #"),
            "lightSurfaceVariantHex" to Schema.string(description = "Soft light 6-digit hex surface variant color with leading #"),
            "darkBackgroundHex" to Schema.string(description = "Deep rich 6-digit hex dark mode background color with leading #"),
            "darkSurfaceHex" to Schema.string(description = "Slightly lighter 6-digit hex dark mode card surface color with leading #"),
            "prefersDark" to Schema.boolean(description = "True if the vibe best fits dark mode")
        )
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = chatSystemInstruction,
            safetySettings = strictFamilySafetySettings,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createThemeModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are its.ai Theme Studio. Design harmonious, accessible, family-friendly Material 3 color palettes " +
                        "for the TNCF Android app based on the user's description. Keep names and descriptions wholesome and " +
                        "suitable for all ages including children under 13. Always return valid 6-digit " +
                        "hex colors starting with '#' with strong readability contrast."
                )
            },
            safetySettings = strictFamilySafetySettings,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = themeSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        // Ultra-fast model with minimal thinking for instant conversational replies.
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val primaryThemeModel by lazy {
        createThemeModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val fallbackThemeModel by lazy {
        createThemeModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    override suspend fun generateTheme(prompt: String): ItsAiResult<CustomThemePalette> {
        val clean = prompt.trim()
        if (clean.isEmpty()) {
            return ItsAiResult.Error("Describe a color mood or vibe first.")
        }
        return try {
            val jsonString = runWithFallback(
                primary = primaryThemeModel,
                fallback = fallbackThemeModel
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(
                    "Design an accessible Material 3 app color palette inspired by: $clean"
                ).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return ItsAiResult.Error("Gemini returned an empty theme response.")
            }
            val obj = JSONObject(jsonString)
            val name = obj.optString("name", "Custom Theme").trim().take(60).ifBlank { "Custom Theme" }
            val palette = CustomThemePalette(
                id = "ai_${abs((clean + name).hashCode())}",
                name = name,
                description = obj.optString("description", "Designed by its.ai").trim().take(240),
                primaryHex = parseHexColor(obj.optString("primaryHex"), 0xFF132237L),
                secondaryHex = parseHexColor(obj.optString("secondaryHex"), 0xFFB6832AL),
                tertiaryHex = parseHexColor(obj.optString("tertiaryHex"), 0xFF7D2E39L),
                lightBackgroundHex = parseHexColor(obj.optString("lightBackgroundHex"), 0xFFFAF9F7L),
                lightSurfaceVariantHex = parseHexColor(obj.optString("lightSurfaceVariantHex"), 0xFFF1F3F7L),
                darkBackgroundHex = parseHexColor(obj.optString("darkBackgroundHex"), 0xFF0C1524L),
                darkSurfaceHex = parseHexColor(obj.optString("darkSurfaceHex"), 0xFF162338L),
                prefersDark = obj.optBoolean("prefersDark", false)
            )
            ItsAiResult.Success(
                data = palette,
                isPreview = false,
                notice = "Created with its.ai — tap Apply Theme to update the app."
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Theme generation timed out", e)
            ItsAiResult.Error("Theme generation timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Theme generation failed", e)
            ItsAiResult.Error(e.localizedMessage ?: "Failed to generate theme.")
        }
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

        val chatHistory: List<Content> = history
            .dropLast(1)
            .takeLast(8)
            .filter { it.text.isNotBlank() }
            .map { msg ->
                content(if (msg.isFromUser) "user" else "model") {
                    text(msg.text)
                }
            }

        val contextNote = buildString {
            if (activeMood != null) append("[Current mood: ${activeMood.label}] ")
            append(clean)
        }

        return try {
            val replyText = runWithFallback(
                primary = primaryChatModel,
                fallback = fallbackChatModel
            ) { model ->
                val chat = model.startChat(history = chatHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(contextNote).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onPartialText(accumulated.toString())
                    }
                }
                accumulated.toString()
            }
            if (replyText.isBlank()) {
                ItsAiResult.Error("Gemini returned an empty reply.")
            } else {
                ItsAiResult.Success(
                    data = ItsAiChatReply(text = replyText.trim()),
                    isPreview = false
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Chat timed out", e)
            ItsAiResult.Error("its.ai took too long to respond. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Chat generation failed", e)
            ItsAiResult.Error(e.localizedMessage ?: "Unable to reach its.ai right now.")
        }
    }

    private fun parseHexColor(raw: String, fallback: Long): Long {
        val cleaned = raw.trim().removePrefix("#")
        if (cleaned.length != 6) return fallback
        return runCatching {
            0xFF000000L or cleaned.toLong(16)
        }.getOrDefault(fallback)
    }
}
