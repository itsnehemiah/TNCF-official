package com.example.data

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream

enum class SongScriptMode(val label: String) {
    BOTH("Both"),
    MALAYALAM("മലയാളം"),
    MANGLISH("Manglish");

    fun labelFor(language: SongLanguage): String = when (this) {
        BOTH -> "Both"
        MALAYALAM -> when (language) {
            SongLanguage.MALAYALAM -> "മലയാളം"
            SongLanguage.TAMIL -> "தமிழ்"
            SongLanguage.HINDI -> "हिन्दी"
            SongLanguage.BENGALI -> "বাংলা"
            SongLanguage.KANNADA -> "ಕನ್ನಡ"
            else -> "Native"
        }
        MANGLISH -> when (language) {
            SongLanguage.MALAYALAM -> "Manglish"
            SongLanguage.TAMIL -> "Tanglish"
            SongLanguage.HINDI -> "Hinglish"
            SongLanguage.BENGALI -> "Banglish"
            else -> "Romanized"
        }
    }
}

enum class SongLanguage(val label: String, val nativeLabel: String) {
    ALL("All", "All"),
    MALAYALAM("Malayalam", "മലയാളം"),
    ENGLISH("English", "English"),
    HINDI("Hindi", "हिन्दी"),
    TAMIL("Tamil", "தமிழ்"),
    BENGALI("Bengali", "বাংলা"),
    KANNADA("Kannada", "ಕನ್ನಡ"),
    NYISHI("Nyishi", "Nyishi"),
    SPANISH("Spanish", "Español");

    companion object {
        fun fromKey(raw: String): SongLanguage =
            entries.find { it.name.equals(raw, ignoreCase = true) } ?: ENGLISH
    }
}

data class SongStanza(
    val label: String,
    val text: String,
    val translit: String = ""
)

data class WorshipSong(
    val id: Int,
    val numberLabel: String,
    val verseViewNumber: String = "",
    val language: SongLanguage,
    val book: String,
    val title: String,
    val altTitle: String,
    val author: String,
    val stanzas: List<SongStanza>
) {
    val hasTranslit: Boolean = stanzas.any { it.translit.isNotBlank() }

    val isDirectVerseViewSong: Boolean =
        numberLabel.startsWith("VV-", ignoreCase = true)

    val hasVerseViewNumber: Boolean =
        verseViewNumber.isNotBlank()

    val verseViewNumeric: Int? =
        verseViewNumber
            .removePrefix("VV-")
            .removePrefix("vv-")
            .toIntOrNull()

    val numericLabelValue: Int? =
        numberLabel
            .removePrefix("#")
            .removePrefix("VV-")
            .removePrefix("vv-")
            .toIntOrNull()

    val displayBadge: String
        get() = when {
            numberLabel.isNotBlank() -> {
                if (numberLabel.startsWith("VV-", ignoreCase = true)) {
                    numberLabel.uppercase()
                } else {
                    "#$numberLabel"
                }
            }
            verseViewNumber.isNotBlank() -> verseViewNumber.uppercase()
            else -> "#$id"
        }

    val verseViewLabel: String
        get() = verseViewNumeric?.let { "VerseVIEW #$it" } ?: verseViewNumber.uppercase()
}

class SongbookRepository(private val context: Context) {

    @Volatile
    private var cachedSongs: List<WorshipSong>? = null

    suspend fun loadAllSongs(): List<WorshipSong> = withContext(Dispatchers.IO) {
        cachedSongs?.let { return@withContext it }

        val list = ArrayList<WorshipSong>(12500)
        try {
            openSongbookStream().use { stream ->
                JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    reader.isLenient = true
                    reader.beginArray()
                    while (reader.hasNext()) {
                        try {
                            list.add(readSong(reader))
                        } catch (e: Exception) {
                            Log.w(TAG, "Skipping malformed song entry: ${e.message}")
                            runCatching { reader.skipValue() }
                        }
                    }
                    reader.endArray()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed loading songbook asset", e)
        }

        if (list.isNotEmpty()) {
            cachedSongs = list
        }
        list
    }

    private fun openSongbookStream(): InputStream = try {
        BufferedInputStream(GZIPInputStream(context.assets.open("global_songbook.json.gz")), 64 * 1024)
    } catch (_: Exception) {
        BufferedInputStream(context.assets.open("global_songbook.json"), 64 * 1024)
    }

    private fun readSong(reader: JsonReader): WorshipSong {
        var id = 0
        var num = ""
        var vv = ""
        var lang = SongLanguage.ENGLISH
        var book = ""
        var title = ""
        var alt = ""
        var author = ""
        var stanzas: List<SongStanza> = emptyList()

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = nextIntSafe(reader)
                "num" -> num = nextStringSafe(reader)
                "vv" -> vv = nextStringSafe(reader)
                "lang" -> lang = SongLanguage.fromKey(nextStringSafe(reader))
                "book" -> book = nextStringSafe(reader)
                "title" -> title = nextStringSafe(reader)
                "alt" -> alt = nextStringSafe(reader)
                "author" -> author = nextStringSafe(reader)
                "stanzas" -> stanzas = readStanzas(reader)
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        val resolvedVv = when {
            vv.isNotBlank() -> vv.trim().uppercase()
            num.startsWith("VV-", ignoreCase = true) -> num.trim().uppercase()
            else -> ""
        }

        return WorshipSong(
            id = id,
            numberLabel = num,
            verseViewNumber = resolvedVv,
            language = lang,
            book = book,
            title = title,
            altTitle = alt,
            author = author,
            stanzas = stanzas
        )
    }

    private fun readStanzas(reader: JsonReader): List<SongStanza> {
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull()
            return emptyList()
        }
        val list = ArrayList<SongStanza>(6)
        reader.beginArray()
        while (reader.hasNext()) {
            var label = "V"
            var text = ""
            var translit = ""
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "label" -> label = nextStringSafe(reader)
                    "text" -> text = nextStringSafe(reader)
                    "translit" -> translit = nextStringSafe(reader)
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            list.add(SongStanza(label = label, text = text, translit = translit))
        }
        reader.endArray()
        return list
    }

    private fun nextStringSafe(reader: JsonReader): String = when (reader.peek()) {
        JsonToken.NULL -> {
            reader.nextNull()
            ""
        }
        JsonToken.STRING -> reader.nextString()
        JsonToken.NUMBER -> reader.nextString()
        JsonToken.BOOLEAN -> reader.nextBoolean().toString()
        else -> {
            reader.skipValue()
            ""
        }
    }

    private fun nextIntSafe(reader: JsonReader): Int = when (reader.peek()) {
        JsonToken.NUMBER -> reader.nextInt()
        JsonToken.STRING -> reader.nextString().toIntOrNull() ?: 0
        JsonToken.NULL -> {
            reader.nextNull()
            0
        }
        else -> {
            reader.skipValue()
            0
        }
    }

    companion object {
        private const val TAG = "SongbookRepository"
    }
}
