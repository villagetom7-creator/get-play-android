package com.getplay.movies.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.getplay.movies.data.DownloadResult
import com.getplay.movies.data.GetPlayDatabase
import com.getplay.movies.data.MovieEntity
import com.getplay.movies.data.MovieRepository
import com.getplay.movies.data.SettingsDataStore
import com.getplay.movies.data.ThemeMode
import com.getplay.movies.data.YouTubeUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class GetPlayViewModel(application: Application) : AndroidViewModel(application) {
    private val db = GetPlayDatabase.getInstance(application)
    private val repository = MovieRepository(application, db.movieDao())
    private val settings = SettingsDataStore(application)

    val themeMode: StateFlow<ThemeMode> = settings.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.DARK)

    val preMovieIntroEnabled: StateFlow<Boolean> = settings.preMovieIntroEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val allMovies: StateFlow<List<MovieEntity>> = repository.allMovies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userAddedMovies: StateFlow<List<MovieEntity>> = repository.userAddedMovies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadsAndSaved: StateFlow<List<MovieEntity>> = repository.downloadsAndSaved
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val movieCount: StateFlow<Int> = repository.movieCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<MovieEntity>> = _searchQuery
        .flatMapLatest { q ->
            if (q.isBlank()) repository.allMovies else repository.search(q.trim())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _toastEvents = MutableSharedFlow<String>()
    val toastEvents = _toastEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settings.setThemeMode(mode)
        }
    }

    fun setPreMovieIntroEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settings.setPreMovieIntroEnabled(enabled)
        }
    }

    fun toggleMyList(movie: MovieEntity) {
        viewModelScope.launch {
            repository.toggleMyList(movie)
            val msg = if (!movie.isInMyList) "Added to My List" else "Removed from My List"
            _toastEvents.emit(msg)
        }
    }

    fun deleteMovie(movie: MovieEntity) {
        viewModelScope.launch {
            repository.deleteMovie(movie)
            _toastEvents.emit("Removed \"${movie.title}\"")
        }
    }

    fun clearSampleMovies() {
        viewModelScope.launch {
            repository.clearSampleMovies()
            _toastEvents.emit("Removed sample movies. Your added movies are safe!")
        }
    }

    fun downloadMovie(movie: MovieEntity) {
        viewModelScope.launch {
            when (val res = repository.startDownload(movie)) {
                is DownloadResult.Started ->
                    _toastEvents.emit("Downloading ${movie.title}...")
                DownloadResult.SavedStream ->
                    _toastEvents.emit("Saved movie to Library for instant in-app playback!")
                is DownloadResult.Failed ->
                    _toastEvents.emit("Download failed: ${res.reason}")
            }
        }
    }

    suspend fun fetchYouTubeTitle(url: String): String? {
        return YouTubeUtils.fetchMetadata(url)?.title
    }

    fun addMovieFromLink(
        url: String,
        title: String,
        category: String,
        description: String,
        customPosterUrl: String? = null,
        onAdded: (MovieEntity) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.addMovieFromLink(url, title, category, description, customPosterUrl)
            result.onSuccess { movie ->
                _toastEvents.emit("\"${movie.title}\" saved permanently to Get Play!")
                onAdded(movie)
            }.onFailure { err ->
                _toastEvents.emit(err.message ?: "Could not add movie")
            }
        }
    }
}
