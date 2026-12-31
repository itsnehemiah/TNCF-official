package com.example.data

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.util.concurrent.TimeUnit

data class PrayerVideo(
    val videoId: String,
    val title: String,
    val publishedDate: String,
    val thumbnailUrl: String,
    val watchUrl: String,
    val embedUrl: String,
    val category: VideoCategory
)

enum class VideoCategory(val label: String) {
    ALL("All"),
    WORSHIP("Sunday Worship"),
    CONVENTION("Convention"),
    SPECIAL("Hymns & Events")
}

sealed interface VideosFeedResult {
    data class Success(val videos: List<PrayerVideo>, val isLiveFromFeed: Boolean) : VideosFeedResult
    data class Error(val message: String, val cachedVideos: List<PrayerVideo>) : VideosFeedResult
}

object ShalomMediaConstants {
    const val CHANNEL_NAME = "Shalom Global Media (TNCF)"
    const val CHANNEL_HANDLE = "@shalomglobalmedia"
    const val CHANNEL_ID = "UCTCTSzdOzgdE7yv4HiOBvLg"
    const val CHANNEL_URL = "https://www.youtube.com/@shalomglobalmedia/videos"
    const val RSS_FEED_URL = "https://www.youtube.com/feeds/videos.xml?channel_id=$CHANNEL_ID"
}

class ShalomMediaRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    suspend fun fetchChannelVideos(): VideosFeedResult = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(ShalomMediaConstants.RSS_FEED_URL)
                .header("User-Agent", "TNCF-Android/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext VideosFeedResult.Error(
                        message = "Could not refresh feed (HTTP ${response.code}). Showing saved uploads.",
                        cachedVideos = fallbackChannelVideos
                    )
                }
                val body = response.body?.string().orEmpty()
                val parsed = parseYouTubeAtomFeed(body)
                if (parsed.isEmpty()) {
                    VideosFeedResult.Error(
                        message = "No videos found in feed. Showing saved uploads.",
                        cachedVideos = fallbackChannelVideos
                    )
                } else {
                    VideosFeedResult.Success(videos = parsed, isLiveFromFeed = true)
                }
            }
        } catch (e: Exception) {
            VideosFeedResult.Error(
                message = "Offline or unable to reach YouTube. Showing latest saved uploads.",
                cachedVideos = fallbackChannelVideos
            )
        }
    }

    private fun parseYouTubeAtomFeed(xml: String): List<PrayerVideo> {
        val videos = mutableListOf<PrayerVideo>()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        var inEntry = false
        var currentTag = ""
        var videoId = ""
        var title = ""
        var published = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name
                    if (currentTag == "entry") {
                        inEntry = true
                        videoId = ""
                        title = ""
                        published = ""
                    }
                }

                XmlPullParser.TEXT -> {
                    if (inEntry) {
                        val text = parser.text?.trim().orEmpty()
                        if (text.isNotEmpty()) {
                            when (currentTag) {
                                "yt:videoId" -> videoId = text
                                "title" -> if (title.isEmpty()) title = text
                                "published" -> if (published.isEmpty()) published = text.take(10)
                            }
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    if (parser.name == "entry" && inEntry) {
                        if (videoId.isNotEmpty() && title.isNotEmpty()) {
                            videos.add(buildPrayerVideo(videoId, title, published))
                        }
                        inEntry = false
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }
        return videos
    }

    private fun buildPrayerVideo(videoId: String, title: String, publishedDate: String): PrayerVideo {
        val lower = title.lowercase()
        val category = when {
            lower.contains("convention") -> VideoCategory.CONVENTION
            lower.contains("worship") || lower.contains("sunday") -> VideoCategory.WORSHIP
            else -> VideoCategory.SPECIAL
        }
        return PrayerVideo(
            videoId = videoId,
            title = title,
            publishedDate = publishedDate,
            thumbnailUrl = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
            watchUrl = "https://www.youtube.com/watch?v=$videoId",
            embedUrl = "https://www.youtube.com/embed/$videoId?autoplay=1&rel=0",
            category = category
        )
    }

    // Verified uploads from Shalom Global Media (TNCF) channel feed as offline fallback
    private val fallbackChannelVideos = listOf(
        buildPrayerVideo("fRWQbqzkQhs", "TNCF Sunday Worship | Pr. Babuji | The Nottingham Christian Fellowship", "2026-12-04"),
        buildPrayerVideo("WknpnPM9k1w", "EKHAD 2026 | One Vision, One Family, United in Christ | TNCF Annual Day", "2026-11-13"),
        buildPrayerVideo("quNWPCBiNcM", "TNCF Sunday Worship | Pr. Babuji | The Nottingham Christian Fellowship", "2026-11-11"),
        buildPrayerVideo("0ETF8BpehK8", "TNCF Sunday Worship | Pr. Babuji | The Nottingham Christian Fellowship", "2026-11-04"),
        buildPrayerVideo("pIMou6wgm_I", "13th Annual Convention (Session 3) - Pastor Prince Ranni - TNCF", "2026-10-28"),
        buildPrayerVideo("Jl61lM9Hr0A", "13th Annual Convention (Last Session) - Pastor Prince Ranni - TNCF", "2026-10-23"),
        buildPrayerVideo("zSrUmzPzyuU", "13th Annual Convention (Session 2) - Pastor Prince Ranni - TNCF", "2026-10-20"),
        buildPrayerVideo("sDjPo3_NynI", "13th Annual Convention (Session 1) - Pastor Prince Ranni - TNCF", "2026-10-15"),
        buildPrayerVideo("VkG4PhaPN08", "He rakshayaam divya snehakadale | The Nottingham Christian Fellowship", "2026-09-26"),
        buildPrayerVideo("Z54btqfQFEE", "The Nottingham Christian Fellowship — Featured Worship & Ministry", "2026-09-10"),
        buildPrayerVideo("RN8CJDNPYHc", "The Nottingham Christian Fellowship — Prayer & Gospel Gathering", "2026-09-01")
    )
}
