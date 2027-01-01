package com.example.firebase

import android.util.Log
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val QUESTIONS_TAG = "BibleQuestionsAiRepo"
private const val QUESTIONS_PRIMARY_TIMEOUT_MS = 25_000L
private const val QUESTIONS_FALLBACK_TIMEOUT_MS = 35_000L

private val QUESTIONS_TRANSIENT_STATUS = Regex("\\b(?:429|503|504)\\b")
private val QUESTIONS_NON_TRANSIENT_STATUS = Regex("\\b(?:400|401|403)\\b")
private val QUESTIONS_TRANSIENT_PHRASES = listOf(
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

data class BibleQuestionAnswer(
    val question: String,
    val answer: String,
    val primaryReference: String,
    val bookId: String,
    val chapter: Int,
    val relatedReferences: List<String>
)

sealed interface BibleQuestionAiResult {
    data class Success(val data: BibleQuestionAnswer) : BibleQuestionAiResult
    data class Error(val message: String) : BibleQuestionAiResult
}

/**
 * Answers user-submitted Bible questions via Firebase AI Logic (Gemini)
 * with strict all-ages safety guardrails and exact Scripture references.
 */
class BibleQuestionsAiRepository {

    private val strictFamilySafetySettings = listOf(
        SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.LOW_AND_ABOVE)
    )

    private val answerSchema = Schema.obj(
        properties = mapOf(
            "answer" to Schema.string(
                description = "Clear, direct, accurate answer grounded in the Holy Bible (2 to 5 short sentences)."
            ),
            "primaryReference" to Schema.string(
                description = "Main Bible reference supporting the answer, e.g. Genesis 6:14 or John 3:16. Empty string if not applicable."
            ),
            "bookId" to Schema.string(
                description = "Exact lowercase book ID from this list: gen, exod, lev, num, deut, josh, judg, ruth, 1sam, 2sam, 1kgs, 2kgs, 1chr, 2chr, ezra, neh, esth, job, ps, prov, eccl, song, isa, jer, lam, ezek, dan, hos, joel, amos, obad, jonah, mic, nah, hab, zeph, hag, zech, mal, matt, mark, luke, john, acts, rom, 1cor, 2cor, gal, eph, phil, col, 1thess, 2thess, 1tim, 2tim, titus, phlm, heb, jas, 1pet, 2pet, 1john, 2john, 3john, jude, rev. Empty string if none."
            ),
            "chapter" to Schema.integer(
                description = "Chapter number for the primary reference (1-based), or 0 if none."
            ),
            "relatedReferences" to Schema.array(
                description = "Up to 3 short supporting Bible verse references.",
                items = Schema.string()
            )
        )
    )

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are the Bible Questions helper inside the TNCF (The Nottingham Christian Fellowship) app. " +
                        "The user asks their own Bible questions and you give clear, accurate, direct answers grounded in the Holy Bible, " +
                        "using exact book, chapter, and verse references. " +
                        "Always stay focused on the Bible, Christian history, biblical people, verses, parables, and faith study. " +
                        "If a question is completely unrelated to the Bible or Christian faith, politely remind the user that this tab is for Bible questions. " +
                        "ALL-AGES & UNDER-13 SAFETY RULES: " +
                        "Keep every answer warm, respectful, simple to understand, and suitable for children under 13 and families. " +
                        "Never ask for personal information (full name, age, address, phone, school, email). " +
                        "Never discuss graphic violence, adult themes, or harmful topics. " +
                        "If a question involves feeling scared, hurt, or unsafe, respond kindly and encourage speaking with a trusted parent or guardian."
                )
            },
            safetySettings = strictFamilySafetySettings,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = answerSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires LOW (never MINIMAL) to avoid HTTP 400.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || QUESTIONS_NON_TRANSIENT_STATUS.containsMatchIn(message)) {
                return false
            }
            return QUESTIONS_TRANSIENT_STATUS.containsMatchIn(message) ||
                QUESTIONS_TRANSIENT_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(QUESTIONS_PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(QUESTIONS_TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(QUESTIONS_TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(QUESTIONS_FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun askQuestion(userQuestion: String): BibleQuestionAiResult {
        val clean = userQuestion.trim()
        if (clean.isEmpty()) {
            return BibleQuestionAiResult.Error("Please type a Bible question first.")
        }

        return try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream("Answer this Bible question clearly and accurately: $clean")
                    .collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                        }
                    }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return BibleQuestionAiResult.Error("No answer was returned. Please try again.")
            }

            val obj = JSONObject(jsonString)
            val answer = obj.optString("answer", "").trim()
            if (answer.isEmpty()) {
                return BibleQuestionAiResult.Error("Could not read the answer. Please try rephrasing your question.")
            }
            val primaryRef = obj.optString("primaryReference", "").trim()
            val bookId = obj.optString("bookId", "").trim().lowercase()
            val chapter = obj.optInt("chapter", 0).coerceAtLeast(0)
            val relatedArr = obj.optJSONArray("relatedReferences")
            val related = buildList {
                if (relatedArr != null) {
                    for (i in 0 until relatedArr.length().coerceAtMost(3)) {
                        val ref = relatedArr.optString(i, "").trim()
                        if (ref.isNotEmpty() && !ref.equals(primaryRef, ignoreCase = true)) {
                            add(ref)
                        }
                    }
                }
            }

            BibleQuestionAiResult.Success(
                BibleQuestionAnswer(
                    question = clean,
                    answer = answer,
                    primaryReference = primaryRef,
                    bookId = bookId,
                    chapter = chapter,
                    relatedReferences = related
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(QUESTIONS_TAG, "Bible question request timed out", e)
            BibleQuestionAiResult.Error("Answering took too long. Please check your connection and try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(QUESTIONS_TAG, "Bible question lookup failed", e)
            BibleQuestionAiResult.Error(e.localizedMessage ?: "Unable to answer right now. Please try again.")
        }
    }
}
