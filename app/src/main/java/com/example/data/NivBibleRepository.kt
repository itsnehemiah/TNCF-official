package com.example.data

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.io.PushbackInputStream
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
                message = "Unable to open ${book.displayName(translation)} $safeChapter (${translation.badge}). Please tap Retry.",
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

    private fun openPossiblyGzipped(assetName: String): InputStream {
        val raw = context.assets.open(assetName)
        val pushback = PushbackInputStream(BufferedInputStream(raw, 32 * 1024), 2)
        val header = ByteArray(2)
        val read = pushback.read(header)
        if (read > 0) {
            pushback.unread(header, 0, read)
        }
        val isGzip = read == 2 &&
            (header[0].toInt() and 0xFF) == 0x1F &&
            (header[1].toInt() and 0xFF) == 0x8B
        return if (isGzip) {
            BufferedInputStream(GZIPInputStream(pushback, 32 * 1024), 32 * 1024)
        } else {
            pushback
        }
    }

    private suspend fun ensureLoaded(
        translation: BibleTranslation
    ): Map<String, List<BibleChapterItem>> {
        caches[translation]?.let { cached ->
            if (cached.isNotEmpty()) return cached
        }
        return loadMutex.withLock {
            caches[translation]?.let { cached ->
                if (cached.isNotEmpty()) return@withLock cached
            }
            val loaded = HashMap<String, MutableList<BibleChapterItem>>(1200)
            var completedCleanly = false
            try {
                val inputStream = when (translation) {
                    BibleTranslation.BSB -> openPossiblyGzipped("bsb_bible.tsv")
                    BibleTranslation.MAL1910 -> openPossiblyGzipped("mal_1910_bible.tsv.gz")
                }
                inputStream.use { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8), 32 * 1024).useLines { lines ->
                        lines.forEach { rawLine ->
                            val line = if (rawLine.startsWith('\uFEFF')) {
                                rawLine.substring(1).trimEnd('\r')
                            } else {
                                rawLine.trimEnd('\r')
                            }
                            val t1 = line.indexOf('\t')
                            if (t1 <= 0) return@forEach
                            val t2 = line.indexOf('\t', t1 + 1)
                            if (t2 <= t1) return@forEach
                            val t3 = line.indexOf('\t', t2 + 1)
                            if (t3 <= t2) return@forEach

                            val bookId = line.substring(0, t1).trim()
                            val ch = line.substring(t1 + 1, t2).trim().toIntOrNull() ?: return@forEach
                            val verseNum = line.substring(t2 + 1, t3).trim().toIntOrNull() ?: return@forEach
                            val text = line.substring(t3 + 1).trim()
                            if (bookId.isNotEmpty() && text.isNotEmpty()) {
                                val key = "$bookId:$ch"
                                loaded.getOrPut(key) { ArrayList(28) }
                                    .add(BibleChapterItem.Verse(verseNum, text))
                            }
                        }
                    }
                }
                completedCleanly = loaded.isNotEmpty()
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                // Do not poison the cache — allow subsequent retry to reload cleanly.
                completedCleanly = false
            }
            if (completedCleanly) {
                caches[translation] = loaded
                loaded
            } else {
                emptyMap()
            }
        }
    }
}
