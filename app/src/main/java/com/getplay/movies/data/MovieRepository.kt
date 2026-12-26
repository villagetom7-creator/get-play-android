package com.getplay.movies.data

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import kotlinx.coroutines.flow.Flow

class MovieRepository(
    private val context: Context,
    private val dao: MovieDao
) {
    val allMovies: Flow<List<MovieEntity>> = dao.observeAllMovies()
    val userAddedMovies: Flow<List<MovieEntity>> = dao.observeUserAddedMovies()
    val myListMovies: Flow<List<MovieEntity>> = dao.observeMyList()
    val downloadsAndSaved: Flow<List<MovieEntity>> = dao.observeDownloadsAndSaved()
    val movieCount: Flow<Int> = dao.observeMovieCount()

    fun search(query: String): Flow<List<MovieEntity>> = dao.searchMovies(query)

    suspend fun ensureSeeded() {
        CatalogSeeder.ensureSeeded(dao, targetCount = 2050)
    }

    suspend fun addMovieFromLink(
        rawUrl: String,
        customTitle: String?,
        category: String,
        description: String?
    ): Result<MovieEntity> {
        val trimmedUrl = rawUrl.trim()
        if (trimmedUrl.isEmpty() || (!trimmedUrl.startsWith("http://") && !trimmedUrl.startsWith("https://"))) {
            return Result.failure(IllegalArgumentException("Please enter a valid http:// or https:// video or YouTube link."))
        }

        val ytId = YouTubeUtils.extractVideoId(trimmedUrl)
        val metadata = if (ytId != null) YouTubeUtils.fetchMetadata(trimmedUrl) else null

        val resolvedTitle = customTitle?.trim()?.takeIf { it.isNotEmpty() }
            ?: metadata?.title
            ?: "Custom Movie"

        val resolvedThumb = metadata?.thumbnailUrl
            ?: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/TearsOfSteel.jpg"

        val resolvedDesc = description?.trim()?.takeIf { it.isNotEmpty() }
            ?: if (ytId != null) {
                "Added from YouTube (${metadata?.author ?: "YouTube"}). Tap Play to watch inside Get Play."
            } else {
                "Custom video stream added to Get Play."
            }

        val entity = MovieEntity(
            title = resolvedTitle,
            description = resolvedDesc,
            category = category,
            videoUrl = trimmedUrl,
            youtubeId = ytId,
            thumbnailUrl = resolvedThumb,
            releaseYear = 2026,
            durationMinutes = 120,
            rating = "HD",
            isUserAdded = true,
            isInMyList = true,
            addedAt = System.currentTimeMillis()
        )
        val newId = dao.insert(entity)
        return Result.success(entity.copy(id = newId))
    }

    suspend fun toggleMyList(movie: MovieEntity) {
        dao.update(movie.copy(isInMyList = !movie.isInMyList))
    }

    suspend fun deleteMovie(movie: MovieEntity) {
        dao.delete(movie)
    }

    suspend fun startDownload(movie: MovieEntity): DownloadResult {
        if (movie.youtubeId != null) {
            // Save to Watch Later / Saved Library for YouTube links
            dao.update(movie.copy(isInMyList = true))
            return DownloadResult.SavedYouTubeLink
        }

        return try {
            val safeName = movie.title.replace(Regex("[^a-zA-Z0-9._-]"), "_") + ".mp4"
            val request = DownloadManager.Request(Uri.parse(movie.videoUrl))
                .setTitle("Get Play: ${movie.title}")
                .setDescription("Downloading movie for offline viewing...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_MOVIES, safeName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val downloadId = dm.enqueue(request)
            val destFile = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)?.resolve(safeName)?.absolutePath
            dao.update(
                movie.copy(
                    isDownloaded = true,
                    downloadId = downloadId,
                    localFilePath = destFile
                )
            )
            DownloadResult.Started(safeName)
        } catch (e: Exception) {
            DownloadResult.Failed(e.message ?: "Download failed")
        }
    }
}

sealed class DownloadResult {
    data class Started(val fileName: String) : DownloadResult()
    data object SavedYouTubeLink : DownloadResult()
    data class Failed(val reason: String) : DownloadResult()
}
