package com.example.firebase

import android.util.Log
import com.example.data.BibleChallengeResult
import com.example.data.ChallengeDifficulty
import com.example.data.MemoryVerseChallenge
import com.example.data.TriviaQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val CHALLENGE_TAG = "BibleChallengeAiRepo"
private const val CHALLENGE_PRIMARY_TIMEOUT_MS = 22_000L
private const val CHALLENGE_FALLBACK_TIMEOUT_MS = 32_000L

private val CHALLENGE_TRANSIENT_STATUS = Regex("\\b(?:429|503|504)\\b")
private val CHALLENGE_NON_TRANSIENT_STATUS = Regex("\\b(?:400|401|403)\\b")
private val CHALLENGE_TRANSIENT_PHRASES = listOf(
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

private val TRIVIA_THEME_ROTATION = listOf(
    "Creation, Noah, Abraham, and Joseph",
    "Moses, the Exodus, Joshua, and the Judges",
    "David, Solomon, Psalms, and Proverbs",
    "Elijah, Elisha, Daniel, Jonah, and the Prophets",
    "The Birth of Jesus, the Gospels, and Miracles of Jesus",
    "Parables of Jesus, the Sermon on the Mount, and Disciples",
    "The Resurrection, Pentecost, Acts, and Paul's Journeys",
    "Courage, Faith, Kindness, Gratitude, and God's Promises",
    "Women of the Bible, Prayers, Songs, and Celebrations",
    "Biblical Cities, Mountains, Rivers, and Journeys"
)

private val MEMORY_THEME_ROTATION = listOf(
    "God's love and grace",
    "trust, courage, and peace",
    "kindness, forgiveness, and friendship",
    "wisdom, guidance, and strength",
    "hope, joy, and thanksgiving",
    "faith, prayer, and God's promises"
)

/**
 * Generates fresh, non-repeating Bible Trivia rounds and Fill-in-the-Blank Memory Verses
 * via Firebase AI Logic (its.ai). Never fabricates hardcoded mock questions on error.
 */
class BibleChallengeAiRepository {

    private val strictFamilySafetySettings = listOf(
        SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.LOW_AND_ABOVE)
    )

    private val triviaSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                description = "Exactly 10 distinct Bible trivia questions",
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Clear, family-friendly trivia question"),
                        "options" to Schema.array(
                            description = "Exactly 4 short answer choices",
                            items = Schema.string()
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index (0, 1, 2, or 3) of the correct option"),
                        "reference" to Schema.string(description = "Exact Bible book chapter:verse reference, e.g. Genesis 1:1"),
                        "explanation" to Schema.string(description = "Warm 1-sentence explanation confirming the verse")
                    )
                )
            )
        )
    )

    private val memoryVerseSchema = Schema.obj(
        properties = mapOf(
            "verses" to Schema.array(
                description = "Exactly 5 distinct fill-in-the-blank Bible memory verses",
                items = Schema.obj(
                    properties = mapOf(
                        "reference" to Schema.string(description = "Exact Bible reference, e.g. Psalm 23:1"),
                        "beforeBlank" to Schema.string(description = "Text of the verse strictly before the missing word (may be empty if blank is at start)"),
                        "answerWord" to Schema.string(description = "Single missing key word from the verse (letters only, no trailing punctuation)"),
                        "afterBlank" to Schema.string(description = "Text of the verse strictly after the missing word (including punctuation)"),
                        "distractors" to Schema.array(
                            description = "Exactly 3 plausible single-word alternative choices that are different from answerWord",
                            items = Schema.string()
                        ),
                        "hint" to Schema.string(description = "Gentle 1-sentence hint without giving away the exact answer word")
                    )
                )
            )
        )
    )

    private fun createTriviaModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are its.ai Bible Challenge host inside the TNCF church app. " +
                        "Write accurate, uplifting, family-friendly Christian Bible trivia questions strictly grounded in Scripture. " +
                        "Always suitable for all ages including children under 13 — no violence, frightening imagery, or controversial theology. " +
                        "Use classic public-domain / Berean Standard Bible style phrasing and exact chapter:verse references. " +
                        "Every round must feel fresh and different from previously asked questions."
                )
            },
            safetySettings = strictFamilySafetySettings,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = triviaSchema
                temperature = 1.0f
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createMemoryModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are its.ai Memory Verse Coach inside the TNCF church app. " +
                        "Create encouraging fill-in-the-blank memory verse challenges using accurate, well-loved Bible verses " +
                        "in public-domain / Berean Standard Bible wording (avoid modern copyrighted translations like NIV/ESV/NLT). " +
                        "Suitable for all ages including children under 13. Always split cleanly around ONE meaningful word " +
                        "so that beforeBlank + ' ' + answerWord + ' ' + afterBlank reads accurately as the verse."
                )
            },
            safetySettings = strictFamilySafetySettings,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = memoryVerseSchema
                temperature = 1.0f
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTriviaModel by lazy { createTriviaModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
    private val fallbackTriviaModel by lazy { createTriviaModel("gemini-4-hydrogen", ThinkingLevel.LOW) }

    private val primaryMemoryModel by lazy { createMemoryModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
    private val fallbackMemoryModel by lazy { createMemoryModel("gemini-4-hydrogen", ThinkingLevel.LOW) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || CHALLENGE_NON_TRANSIENT_STATUS.containsMatchIn(msg)) {
                return false
            }
            return CHALLENGE_TRANSIENT_STATUS.containsMatchIn(msg) ||
                CHALLENGE_TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(CHALLENGE_PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(CHALLENGE_TAG, "Primary challenge model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(CHALLENGE_TAG, "Primary challenge model transient failure; falling back", e)
        }
        return withTimeout(CHALLENGE_FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateTriviaRound(
        difficulty: ChallengeDifficulty,
        avoidQuestions: List<String>
    ): BibleChallengeResult<List<TriviaQuestion>> {
        val shuffledThemes = TRIVIA_THEME_ROTATION.shuffled(Random(System.nanoTime())).take(3)
        val varietySeed = Random(System.nanoTime()).nextInt(100_000, 999_999)
        val avoidBlock = if (avoidQuestions.isNotEmpty()) {
            "\nDo NOT repeat or closely paraphrase any of these already-asked questions or verses:\n" +
                avoidQuestions.takeLast(24).joinToString("\n") { "- $it" }
        } else {
            ""
        }

        val prompt = """
            Generate EXACTLY 10 unique Bible trivia questions for the "${difficulty.label}" difficulty (${difficulty.promptGuidance}).
            Mix questions across Old and New Testament with extra inspiration from: ${shuffledThemes.joinToString("; ")}.
            Freshness seed: #$varietySeed.
            Every question must have 4 distinct, realistic answer choices, 1 unambiguous correctIndex (0..3), an exact Bible verse reference, and a warm 1-sentence explanation.$avoidBlock
        """.trimIndent()

        return try {
            val raw = runWithFallback(primaryTriviaModel, fallbackTriviaModel) { model ->
                val response = model.generateContent(prompt)
                response.text.orEmpty()
            }
            val parsed = parseTriviaQuestions(raw, varietySeed)
            if (parsed.size < 5) {
                BibleChallengeResult.Error("its.ai returned too few valid questions. Please tap Try Again.")
            } else {
                BibleChallengeResult.Success(parsed.take(10))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(CHALLENGE_TAG, "Trivia generation timed out", e)
            BibleChallengeResult.Error("its.ai took too long to create your quiz. Please check your connection and try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(CHALLENGE_TAG, "Trivia generation failed", e)
            BibleChallengeResult.Error(friendlyAiError(e))
        }
    }

    suspend fun generateMemoryVerseSet(
        difficulty: ChallengeDifficulty,
        avoidReferences: List<String>
    ): BibleChallengeResult<List<MemoryVerseChallenge>> {
        val themeFocus = MEMORY_THEME_ROTATION.shuffled(Random(System.nanoTime())).take(2)
        val varietySeed = Random(System.nanoTime()).nextInt(100_000, 999_999)
        val avoidBlock = if (avoidReferences.isNotEmpty()) {
            "\nDo NOT reuse any of these verse references:\n" +
                avoidReferences.takeLast(24).joinToString(", ")
        } else {
            ""
        }

        val prompt = """
            Generate EXACTLY 5 unique fill-in-the-blank Bible memory verses for the "${difficulty.label}" difficulty (${difficulty.promptGuidance}).
            Focus on themes of: ${themeFocus.joinToString(" and ")}.
            Freshness seed: #$varietySeed.
            Pick verses where the missing answerWord is an important, memorable single word.
            Provide 3 distinct single-word distractors (same part of speech so it is fun and fair) and a helpful 1-sentence hint that does NOT contain answerWord.$avoidBlock
        """.trimIndent()

        return try {
            val raw = runWithFallback(primaryMemoryModel, fallbackMemoryModel) { model ->
                val response = model.generateContent(prompt)
                response.text.orEmpty()
            }
            val parsed = parseMemoryVerses(raw, varietySeed)
            if (parsed.isEmpty()) {
                BibleChallengeResult.Error("its.ai returned no valid memory verses. Please tap Try Again.")
            } else {
                BibleChallengeResult.Success(parsed)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(CHALLENGE_TAG, "Memory verse generation timed out", e)
            BibleChallengeResult.Error("its.ai took too long to fetch new verses. Please check your connection and try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(CHALLENGE_TAG, "Memory verse generation failed", e)
            BibleChallengeResult.Error(friendlyAiError(e))
        }
    }

    private fun parseTriviaQuestions(raw: String, seed: Int): List<TriviaQuestion> {
        val clean = stripJsonFences(raw)
        if (clean.isBlank()) return emptyList()
        val array: JSONArray = if (clean.startsWith("[")) {
            JSONArray(clean)
        } else {
            JSONObject(clean).optJSONArray("questions") ?: return emptyList()
        }
        val result = mutableListOf<TriviaQuestion>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val question = item.optString("question").trim()
            val optsArr = item.optJSONArray("options") ?: continue
            val rawOpts = mutableListOf<String>()
            for (j in 0 until optsArr.length()) {
                val opt = optsArr.optString(j).trim()
                if (opt.isNotEmpty()) rawOpts.add(opt)
            }
            val correctIdx = item.optInt("correctIndex", -1)
            val reference = item.optString("reference").trim()
            val explanation = item.optString("explanation").trim()
            if (question.isBlank() || rawOpts.size != 4 || correctIdx !in 0..3 || reference.isBlank()) {
                continue
            }
            val correctText = rawOpts[correctIdx]
            val shuffled = rawOpts.shuffled(Random(seed + i * 31L))
            val newCorrectIndex = shuffled.indexOf(correctText)
            if (newCorrectIndex !in 0..3) continue
            result.add(
                TriviaQuestion(
                    id = "tr_${seed}_$i",
                    question = question,
                    options = shuffled,
                    correctIndex = newCorrectIndex,
                    reference = reference,
                    explanation = explanation.ifBlank { "Read more in $reference." }
                )
            )
        }
        return result
    }

    private fun parseMemoryVerses(raw: String, seed: Int): List<MemoryVerseChallenge> {
        val clean = stripJsonFences(raw)
        if (clean.isBlank()) return emptyList()
        val array: JSONArray = if (clean.startsWith("[")) {
            JSONArray(clean)
        } else {
            JSONObject(clean).optJSONArray("verses") ?: return emptyList()
        }
        val result = mutableListOf<MemoryVerseChallenge>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val reference = item.optString("reference").trim()
            val before = item.optString("beforeBlank").trim()
            val answer = item.optString("answerWord").trim().trim(',', '.', ';', ':', '!', '?', '"', '\'')
            val after = item.optString("afterBlank").trim()
            val hint = item.optString("hint").trim()
            val distArr = item.optJSONArray("distractors") ?: continue
            val distractors = mutableListOf<String>()
            for (j in 0 until distArr.length()) {
                val d = distArr.optString(j).trim().trim(',', '.', ';', ':', '!', '?', '"', '\'')
                if (d.isNotEmpty() && !d.equals(answer, ignoreCase = true) && distractors.none { it.equals(d, ignoreCase = true) }) {
                    distractors.add(d)
                }
            }
            if (reference.isBlank() || answer.isBlank() || (before.isBlank() && after.isBlank()) || distractors.size < 3) {
                continue
            }
            val options = (distractors.take(3) + answer).shuffled(Random(seed + i * 43L))
            result.add(
                MemoryVerseChallenge(
                    id = "mv_${seed}_$i",
                    reference = reference,
                    beforeBlank = before,
                    answerWord = answer,
                    afterBlank = after,
                    options = options,
                    hint = hint.ifBlank { "Think about the promise in $reference." }
                )
            )
        }
        return result
    }

    private fun stripJsonFences(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        return trimmed
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    private fun friendlyAiError(e: Exception): String {
        val msg = e.localizedMessage.orEmpty()
        return when {
            msg.contains("Unable to resolve host", ignoreCase = true) ||
                msg.contains("network", ignoreCase = true) ->
                "You appear to be offline. Connect to the internet so its.ai can generate fresh Bible questions."
            msg.isNotBlank() -> msg
            else -> "Unable to reach its.ai right now. Please try again."
        }
    }
}
