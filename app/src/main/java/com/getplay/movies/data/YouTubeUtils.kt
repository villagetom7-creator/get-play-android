package com.getplay.movies.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class YouTubeMetadata(
    val videoId: String,
    val title: String,
    val author: String,
    val thumbnailUrl: String
)

object YouTubeUtils {
    private val patterns = listOf(
        Regex("(?:youtube\\.com/watch\\?v=|youtube\\.com/watch\\?.*&v=)([a-zA-Z0-9_-]{11})"),
        Regex("youtu\\.be/([a-zA-Z0-9_-]{11})"),
        Regex("youtube\\.com/embed/([a-zA-Z0-9_-]{11})"),
        Regex("youtube\\.com/shorts/([a-zA-Z0-9_-]{11})"),
        Regex("youtube\\.com/live/([a-zA-Z0-9_-]{11})")
    )

    fun extractVideoId(url: String): String? {
        val trimmed = url.trim()
        for (regex in patterns) {
            val match = regex.find(trimmed)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1]
            }
        }
        return null
    }

    fun getThumbnailUrl(videoId: String): String =
        "https://img.youtube.com/vi/$videoId/hqdefault.jpg"

    fun isDirectVideoUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.endsWith(".mp4") ||
            lower.endsWith(".mkv") ||
            lower.endsWith(".webm") ||
            lower.endsWith(".m3u8") ||
            lower.contains(".mp4?") ||
            lower.contains(".m3u8?")
    }

    suspend fun fetchMetadata(url: String): YouTubeMetadata? = withContext(Dispatchers.IO) {
        val videoId = extractVideoId(url) ?: return@withContext null
        val thumb = getThumbnailUrl(videoId)
        try {
            val encoded = URLEncoder.encode("https://www.youtube.com/watch?v=$videoId", "UTF-8")
            val endpoint = URL("https://www.youtube.com/oembed?url=$encoded&format=json")
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                return@withContext YouTubeMetadata(
                    videoId = videoId,
                    title = json.optString("title", "YouTube Movie"),
                    author = json.optString("author_name", "YouTube"),
                    thumbnailUrl = thumb
                )
            }
        } catch (_: Exception) {
            // Fallback to basic metadata when offline
        }
        YouTubeMetadata(
            videoId = videoId,
            title = "YouTube Video ($videoId)",
            author = "YouTube",
            thumbnailUrl = thumb
        )
    }
}
