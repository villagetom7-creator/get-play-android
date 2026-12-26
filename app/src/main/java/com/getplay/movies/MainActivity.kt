package com.getplay.movies

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.getplay.movies.data.MovieEntity
import com.getplay.movies.data.ThemeMode
import com.getplay.movies.ui.GetPlayViewModel
import com.getplay.movies.ui.components.GetPlayIntro
import com.getplay.movies.ui.screens.AddMovieScreen
import com.getplay.movies.ui.screens.DownloadsScreen
import com.getplay.movies.ui.screens.HomeScreen
import com.getplay.movies.ui.screens.PlayerScreen
import com.getplay.movies.ui.screens.SettingsScreen
import com.getplay.movies.ui.theme.GetPlayTheme

enum class BottomTab(val label: String) {
    HOME("Home"),
    ADD("Add Link"),
    DOWNLOADS("Downloads"),
    SETTINGS("Settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GetPlayApp()
        }
    }
}

@Composable
fun GetPlayApp(vm: GetPlayViewModel = viewModel()) {
    val context = LocalContext.current
    val themeMode by vm.themeMode.collectAsState()
    val preMovieIntroEnabled by vm.preMovieIntroEnabled.collectAsState()
    val allMovies by vm.allMovies.collectAsState()
    val userAddedMovies by vm.userAddedMovies.collectAsState()
    val downloadsAndSaved by vm.downloadsAndSaved.collectAsState()
    val searchResults by vm.searchResults.collectAsState()
    val searchQuery by vm.searchQuery.collectAsState()
    val totalMovieCount by vm.movieCount.collectAsState()

    var showLaunchIntro by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(BottomTab.HOME) }
    var playingMovie by remember { mutableStateOf<MovieEntity?>(null) }

    LaunchedEffect(Unit) {
        vm.toastEvents.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    GetPlayTheme(themeMode = themeMode) {
        if (showLaunchIntro) {
            GetPlayIntro(
                durationMillis = 2200L,
                showSkipButton = false,
                subtitle = "STREAMING CINEMA",
                onFinished = { showLaunchIntro = false }
            )
        } else if (playingMovie != null) {
            val currentMovie = allMovies.find { it.id == playingMovie?.id } ?: playingMovie!!
            PlayerScreen(
                movie = currentMovie,
                preMovieIntroEnabled = preMovieIntroEnabled,
                onBack = { playingMovie = null },
                onToggleMyList = { vm.toggleMyList(it) },
                onDownload = { vm.downloadMovie(it) }
            )
        } else {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        BottomTab.entries.forEach { tab ->
                            val icon = when (tab) {
                                BottomTab.HOME -> Icons.Rounded.Home
                                BottomTab.ADD -> Icons.Rounded.AddCircle
                                BottomTab.DOWNLOADS -> Icons.Rounded.Download
                                BottomTab.SETTINGS -> Icons.Rounded.Settings
                            }
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFFE50914),
                                    selectedTextColor = Color(0xFFE50914)
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        BottomTab.HOME -> HomeScreen(
                            allMovies = allMovies,
                            searchResults = searchResults,
                            searchQuery = searchQuery,
                            totalMovieCount = totalMovieCount,
                            themeMode = themeMode,
                            onSearchQueryChange = { vm.updateSearchQuery(it) },
                            onToggleTheme = {
                                val next = if (themeMode == ThemeMode.LIGHT) ThemeMode.DARK else ThemeMode.LIGHT
                                vm.setThemeMode(next)
                            },
                            onPlayMovie = { playingMovie = it },
                            onToggleMyList = { vm.toggleMyList(it) },
                            onDownloadMovie = { vm.downloadMovie(it) },
                            onOpenAddMovie = { activeTab = BottomTab.ADD }
                        )

                        BottomTab.ADD -> AddMovieScreen(
                            userAddedMovies = userAddedMovies,
                            onFetchYouTubeTitle = { vm.fetchYouTubeTitle(it) },
                            onAddMovie = { url, title, cat, desc, posterUrl, onAdded ->
                                vm.addMovieFromLink(url, title, cat, desc, posterUrl) { added ->
                                    onAdded(added)
                                }
                            },
                            onPlayMovie = { playingMovie = it },
                            onDeleteMovie = { vm.deleteMovie(it) }
                        )

                        BottomTab.DOWNLOADS -> DownloadsScreen(
                            movies = downloadsAndSaved,
                            onPlayMovie = { playingMovie = it }
                        )

                        BottomTab.SETTINGS -> SettingsScreen(
                            themeMode = themeMode,
                            preMovieIntroEnabled = preMovieIntroEnabled,
                            totalMovieCount = totalMovieCount,
                            onSelectThemeMode = { vm.setThemeMode(it) },
                            onTogglePreMovieIntro = { vm.setPreMovieIntroEnabled(it) },
                            onClearSampleMovies = { vm.clearSampleMovies() }
                        )
                    }
                }
            }
        }
    }
}
