package com.example.firebase

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.data.BibleBook
import com.example.data.BibleTranslation
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.HarmBlockThreshold
import com.google.firebase.ai.type.HarmCategory
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SafetySetting
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream

private const val TAG = "VersePictureRepo"
private const val IMAGE_GEN_TIMEOUT_MS = 60_000L
private const val CACHE_DIR_NAME = "verse_pictures"
private const val IMAGE_MODEL_NAME = "gemini-nano-banana-2.1"

sealed interface VersePictureResult {
    data class Success(val file: File, val fromCache: Boolean) : VersePictureResult
    data class Error(val message: String) : VersePictureResult
}

/**
 * Generates and caches family-friendly storybook Bible illustrations for any individual verse
 * using Firebase AI Logic (`gemini-nano-banana-2.1`).
 *
 * Illustrations are stored on-device under `filesDir/verse_pictures` keyed by
 * `(bookId, chapter, verse)` so revisiting an illustrated verse works instantly offline
 * across both English (BSB) and Malayalam (1910).
 */
class VersePictureRepository(context: Context) {

    private val cacheDir = File(context.applicationContext.filesDir, CACHE_DIR_NAME)

    private val strictFamilySafetySettings = listOf(
        SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.LOW_AND_ABOVE)
    )

    private val imageModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = IMAGE_MODEL_NAME,
            safetySettings = strictFamilySafetySettings,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
                imageConfig = ImageConfig.builder()
                    .setAspectRatio(AspectRatio.LANDSCAPE_16x9)
                    .setImageSize(ImageSize.SIZE_1K)
                    .build()
            }
        )
    }

    private fun safeKey(bookId: String, chapter: Int, verse: Int): String {
        val cleanBook = bookId.lowercase().replace(Regex("[^a-z0-9]"), "")
        return "${cleanBook}_${chapter.coerceAtLeast(1)}_${verse.coerceAtLeast(1)}"
    }

    fun keyFor(bookId: String, chapter: Int, verse: Int): String =
        safeKey(bookId, chapter, verse)

    private fun fileForKey(key: String): File = File(cacheDir, "$key.jpg")

    suspend fun loadSavedKeys(): Set<String> = withContext(Dispatchers.IO) {
        if (!cacheDir.exists()) return@withContext emptySet()
        cacheDir.listFiles()
            ?.asSequence()
            ?.filter { it.isFile && it.name.endsWith(".jpg") && it.length() > 0L }
            ?.map { it.name.removeSuffix(".jpg") }
            ?.toSet()
            ?: emptySet()
    }

    suspend fun getCachedFile(bookId: String, chapter: Int, verse: Int): File? =
        withContext(Dispatchers.IO) {
            val file = fileForKey(safeKey(bookId, chapter, verse))
            if (file.exists() && file.length() > 0L) file else null
        }

    suspend fun deleteCachedFile(bookId: String, chapter: Int, verse: Int): Boolean =
        withContext(Dispatchers.IO) {
            val file = fileForKey(safeKey(bookId, chapter, verse))
            if (file.exists()) file.delete() else false
        }

    suspend fun generateAndCache(
        book: BibleBook,
        chapter: Int,
        verseNumber: Int,
        verseText: String,
        translation: BibleTranslation,
        forceRegenerate: Boolean = false
    ): VersePictureResult {
        val key = safeKey(book.id, chapter, verseNumber)
        val targetFile = fileForKey(key)

        if (!forceRegenerate) {
            val cached = withContext(Dispatchers.IO) {
                if (targetFile.exists() && targetFile.length() > 0L) targetFile else null
            }
            if (cached != null) {
                return VersePictureResult.Success(file = cached, fromCache = true)
            }
        }

        val prompt = buildStorybookPrompt(
            book = book,
            chapter = chapter,
            verseNumber = verseNumber,
            verseText = verseText,
            translation = translation
        )

        return try {
            val bitmap = withTimeout(IMAGE_GEN_TIMEOUT_MS) {
                val response = imageModel.generateContent(prompt)
                response.candidates.firstOrNull()
                    ?.content?.parts
                    ?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()
                    ?.image
            }

            if (bitmap == null) {
                return VersePictureResult.Error(
                    "No illustration was returned for ${book.name} $chapter:$verseNumber. Please try again."
                )
            }

            val savedFile = withContext(Dispatchers.IO) {
                saveBitmapAtomically(bitmap, targetFile)
            }
            VersePictureResult.Success(file = savedFile, fromCache = false)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Verse illustration timed out for $key", e)
            VersePictureResult.Error(
                "Painting took longer than 60 seconds. Check your connection and tap Retry."
            )
        } catch (e: RequestTimeoutException) {
            Log.e(TAG, "Verse illustration request timed out for $key", e)
            VersePictureResult.Error(
                "The image request timed out. Please try again in a moment."
            )
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "Verse illustration quota exceeded for $key", e)
            VersePictureResult.Error(
                "Image generation quota is currently reached. Please try again later."
            )
        } catch (e: ServerException) {
            Log.e(TAG, "Verse illustration server error for $key", e)
            val msg = e.message.orEmpty()
            val friendly = when {
                "app check" in msg.lowercase() || "403" in msg ->
                    "Image generation could not be verified (App Check / HTTP 403): $msg"
                "billing" in msg.lowercase() || "blaze" in msg.lowercase() ->
                    "Image generation requires a Firebase Blaze billing plan on this project."
                else -> e.localizedMessage ?: "Server error while painting this verse."
            }
            VersePictureResult.Error(friendly)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Verse illustration failed for $key", e)
            VersePictureResult.Error(
                e.localizedMessage ?: "Could not create an illustration right now."
            )
        }
    }

    private fun saveBitmapAtomically(bitmap: Bitmap, targetFile: File): File {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
        val tempFile = File(cacheDir, "${targetFile.name}.tmp")
        try {
            FileOutputStream(tempFile).use { out ->
                val ok = bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                if (!ok) {
                    throw IllegalStateException("Could not encode verse illustration.")
                }
            }
            if (targetFile.exists()) {
                targetFile.delete()
            }
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            return targetFile
        } catch (e: Exception) {
            if (tempFile.exists()) tempFile.delete()
            throw e
        }
    }

    private fun buildStorybookPrompt(
        book: BibleBook,
        chapter: Int,
        verseNumber: Int,
        verseText: String,
        translation: BibleTranslation
    ): String {
        val cleanedText = verseText.trim().take(500)
        val langNote = if (translation == BibleTranslation.MAL1910) {
            " (quoted in Malayalam 1910 Sathyavedapusthakam)"
        } else {
            ""
        }
        return """
            Create a beautiful 16:9 widescreen storybook oil-painting illustration for this Bible verse.
            Scripture reference: ${book.name} $chapter:$verseNumber$langNote
            Verse text: "$cleanedText"

            Visual style:
            - Classic warm heirloom family storybook Bible illustration, soft painterly brushstrokes, rich luminous golden-hour lighting, gentle atmospheric depth, cohesive ancient Near Eastern and biblical landscapes.
            - Peaceful, hopeful, reverent, warm color palette matching traditional sanctuary oil paintings.

            Strict all-ages & under-13 safety:
            - Completely wholesome, gentle, kind, and safe for children under 13 and families.
            - No violence, blood, weapons in combat, frightening creatures, suffering, or scary imagery.
            - If the verse mentions struggle, warning, judgment, or sorrow, depict God's comfort, a guiding light, sunrise over calm hills, peaceful water, or a hopeful symbolic scene instead.

            CRITICAL: Do NOT include any text, letters, numbers, scripture quotes, speech bubbles, frames, borders, or watermarks anywhere in the image.
        """.trimIndent()
    }
}
