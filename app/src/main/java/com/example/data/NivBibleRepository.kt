package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream

sealed interface BibleChapterItem {
    data class Heading(val title: String) : BibleChapterItem
    data class Verse(val number: Int, val text: String) : BibleChapterItem
}

sealed interface BibleChapterResult {
    data class Success(
        val book: BibleBook,
        val chapter: Int,
        val translation: BibleTranslation,
        val items: List<BibleChapterItem>,
        val webUrl: String
    ) : BibleChapterResult

    data class Error(
        val book: BibleBook,
        val chapter: Int,
        val translation: BibleTranslation,
        val message: String,
        val webUrl: String
    ) : BibleChapterResult
}

class NivBibleRepository(private val context: Context) {

    private val loadMutex = Mutex()
    private val caches = HashMap<BibleTranslation, Map<String, List<BibleChapterItem>>>()

    fun buildPassageUrl(
        book: BibleBook,
        chapter: Int,
        translation: BibleTranslation = BibleTranslation.BSB
    ): String {
        val slug = book.name.lowercase().replace(" ", "_")
        return when (translation) {
            BibleTranslation.BSB -> "https://biblehub.com/bsb/$slug/$chapter.htm"
            BibleTranslation.MAL1910 -> "https://www.wordproject.org/bibles/mal/"
        }
    }

    suspend fun fetchChapter(
        book: BibleBook,
        chapter: Int,
        translation: BibleTranslation = BibleTranslation.BSB
    ): BibleChapterResult = withContext(Dispatchers.IO) {
        val safeChapter = chapter.coerceIn(1, book.chapters)
        val url = buildPassageUrl(book, safeChapter, translation)
        val cacheKey = "${book.id}:$safeChapter"

        val allChapters = ensureLoaded(translation)
        val verses = allChapters[cacheKey].orEmpty()
        if (verses.isEmpty()) {
            BibleChapterResult.Error(
                book = book,
                chapter = safeChapter,
                translation = translation,
                message = "Unable to open ${book.displayName(translation)} $safeChapter (${translation.badge}).",
                webUrl = url
            )
        } else {
            BibleChapterResult.Success(
                book = book,
                chapter = safeChapter,
                translation = translation,
                items = verses,
                webUrl = url
            )
        }
    }

    private suspend fun ensureLoaded(
        translation: BibleTranslation
    ): Map<String, List<BibleChapterItem>> {
        caches[translation]?.let { return it }
        return loadMutex.withLock {
            caches[translation]?.let { return@withLock it }
            val loaded = HashMap<String, MutableList<BibleChapterItem>>(1200)
            runCatching {
                val inputStream = when (translation) {
                    BibleTranslation.BSB -> BufferedInputStream(context.assets.open("bsb_bible.tsv"), 32 * 1024)
                    BibleTranslation.MAL1910 -> BufferedInputStream(
                        GZIPInputStream(context.assets.open("mal_1910_bible.tsv.gz")),
                        32 * 1024
                    )
                }
                inputStream.use { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).useLines { lines ->
                        lines.forEach { line ->
                            val t1 = line.indexOf('\t')
                            if (t1 <= 0) return@forEach
                            val t2 = line.indexOf('\t', t1 + 1)
                            if (t2 <= t1) return@forEach
                            val t3 = line.indexOf('\t', t2 + 1)
                            if (t3 <= t2) return@forEach

                            val bookId = line.substring(0, t1)
                            val ch = line.substring(t1 + 1, t2).toIntOrNull() ?: return@forEach
                            val verseNum = line.substring(t2 + 1, t3).toIntOrNull() ?: return@forEach
                            val text = line.substring(t3 + 1)
                            if (text.isNotEmpty()) {
                                val key = "$bookId:$ch"
                                loaded.getOrPut(key) { ArrayList() }
                                    .add(BibleChapterItem.Verse(verseNum, text))
                            }
                        }
                    }
                }
            }
            caches[translation] = loaded
            loaded
        }
    }
}
