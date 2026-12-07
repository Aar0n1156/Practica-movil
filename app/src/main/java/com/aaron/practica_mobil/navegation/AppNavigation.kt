package com.aaron.practica_mobil.navegation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aaron.practica_mobil.screens.LoginScreen
import com.aaron.practica_mobil.screens.MainScreen
import com.aaron.practica_mobil.screens.PermissionScreen
import com.aaron.practica_mobil.screens.SignUpScreen
import com.aaron.practica_mobil.screens.WellcomeScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.aaron.practica_mobil.data.model.Song
import com.aaron.practica_mobil.data.remote.RetrofitClient.apiService
import com.aaron.practica_mobil.screens.LoginScreen
import com.aaron.practica_mobil.screens.MainScreen
import com.aaron.practica_mobil.screens.PermissionScreen
import com.aaron.practica_mobil.screens.PlaylistsScreen
import com.aaron.practica_mobil.screens.SignUpScreen
import com.aaron.practica_mobil.screens.SongListScreen
import com.aaron.practica_mobil.screens.WellcomeScreen
import com.aaron.practica_mobil.ui.screens.PlayerScreen
import com.aaron.practica_mobil.ui.songlist.SongViewModel
import com.aaron.practica_mobil.ui.songlist.UiState

@Composable
fun AppNavigation(
    songViewModel: SongViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val navController = rememberNavController()

    val uiState by songViewModel.uiState.collectAsState()
    val songs = when (val state = uiState){
        is UiState.Success -> state.song
        else -> emptyList()
    }
    var currentSong by remember { mutableStateOf<Song?>(null) }
    var currentSongId by remember { mutableStateOf<Int?>(songs.firstOrNull()?.id) }
    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0) }

    NavHost(
        navController = navController,
        startDestination =  "welcome"
    ){
        composable("welcome"){
            WellcomeScreen(navController)
        }
        composable("login") {
            LoginScreen(navController)
        }
        composable ("signup"){
            SignUpScreen(navController)
        }
        composable ("main"){
            MainScreen(
                navController = navController,
                featuredSongs = songs.take(2),
                recentSongs = songs,
                currentSongId = currentSongId,
                onSongSelected = { song ->
                    currentSong = song
                    currentSongId = song.id
                    isPlaying=true
                }
            )
        }
        composable ("permission"){
            PermissionScreen(navController)
        }
        composable(route = "song_list"){
            SongListScreen(
                currentSongId = currentSongId,
                onSongClick = { song ->
                    currentSong = song
                    currentSongId = song.id
                    isPlaying = true
                    navController.navigate("player/${song.id}")
                }
            )
        }

        composable(
            route = "playlists/{idUsuario}",
            arguments = listOf(navArgument("idUsuario") { type = NavType.IntType })
        ) { backStackEntry ->
            val idUsuario = backStackEntry.arguments?.getInt("idUsuario") ?: 0
            PlaylistsScreen(
                idUsuario = idUsuario,
                apiService = apiService,
                currentSongId = currentSongId,
                onSongClick = { song ->
                    currentSong = song
                    currentSongId = song.id
                    isPlaying = true
                    navController.navigate("player/${song.id}")
                }
            )
        }

        composable(
            route = "player/{songId}",
            arguments = listOf(navArgument("songId") { type = NavType.IntType })
        ) { backStackEntry ->
            val songId = backStackEntry.arguments?.getInt("songId")
            val activeSong = songs.find { it.id == songId }
                ?: if (currentSong?.id == songId) currentSong else songs.find { it.id == currentSongId }

            PlayerScreen(
                song = activeSong,
                isPlaying = isPlaying,
                progressFraction = progress / 100f,
                onBack = { navController.popBackStack() },
                onTogglePlayPause = { isPlaying = !isPlaying },
                onPrevious = {
                    activeSong?.let { current ->
                        val idx = songs.indexOfFirst { it.id == current.id }
                        if (idx > 0) {
                            val prev = songs[idx - 1]
                            currentSongId = prev.id
                            navController.navigate("player/${prev.id}") {
                                popUpTo("player/{songId}") { inclusive = true }
                            }
                        }
                    }
                },
                onNext = {
                    activeSong?.let { current ->
                        val idx = songs.indexOfFirst { it.id == current.id }
                        if (idx != -1 && idx < songs.lastIndex) {
                            val next = songs[idx + 1]
                            currentSongId = next.id
                            navController.navigate("player/${next.id}") {
                                popUpTo("player/{songId}") { inclusive = true }
                            }
                        }
                    }
                },
                onSeek = { fraction ->
                    progress = (fraction * 100).toInt()
                }
            )
        }
    }
}