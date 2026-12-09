package com.aaron.practica_mobil.navegation

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aaron.practica_mobil.data.model.Song
import com.aaron.practica_mobil.data.model.parseDurationToSeconds
import com.aaron.practica_mobil.data.remote.RetrofitClient.apiService
import com.aaron.practica_mobil.data.remote.UsuarioDto
import com.aaron.practica_mobil.screens.LoginScreen
import com.aaron.practica_mobil.screens.MainScreen
import com.aaron.practica_mobil.screens.PermissionScreen
import com.aaron.practica_mobil.screens.PlayerScreen
import com.aaron.practica_mobil.screens.PlaylistsScreen
import com.aaron.practica_mobil.screens.SignUpScreen
import com.aaron.practica_mobil.screens.SongListScreen
import com.aaron.practica_mobil.screens.WellcomeScreen
import com.aaron.practica_mobil.ui.components.AddToPlaylistDialog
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

    var currentUser by remember { mutableStateOf<UsuarioDto?>(null) }
    var currentSong by remember { mutableStateOf<Song?>(null) }
    var currentSongId by remember { mutableStateOf<Int?>(songs.firstOrNull()?.id) }
    var isPlaying by remember { mutableStateOf(false) }

    var currentQueue by remember { mutableStateOf<List<Song>>(emptyList()) }
    var currentQueueTitle by remember { mutableStateOf("Todas las canciones") }

    var songToAddToPlaylist by remember { mutableStateOf<Song?>(null) }
    var showLoginPromptDialog by remember { mutableStateOf(false) }

    LaunchedEffect(songs) {
        if (currentQueue.isEmpty() && songs.isNotEmpty()) {
            currentQueue = songs
        }
    }

    NavHost(
        navController = navController,
        startDestination =  "welcome"
    ){
        composable("welcome"){
            WellcomeScreen(navController)
        }
        composable("login") {
            LoginScreen(
                navController = navController,
                onLoginSuccess = { user ->
                    currentUser = user
                }
            )
        }
        composable ("signup"){
            SignUpScreen(
                navController = navController,
                onSignUpSuccess = { user ->
                    currentUser = user
                }
            )
        }
        composable ("main"){
            MainScreen(
                navController = navController,
                featuredSongs = songs.take(2),
                recentSongs = songs,
                currentSongId = currentSongId,
                currentUser = currentUser,
                onSongSelected = { song ->
                    currentQueue = songs
                    currentQueueTitle = "Todas las canciones"
                    currentSong = song
                    currentSongId = song.id
                    isPlaying = true
                },
                onAddToPlaylist = { song ->
                    if (currentUser == null) {
                        showLoginPromptDialog = true
                    } else {
                        songToAddToPlaylist = song
                    }
                },
                onLogout = {
                    currentUser = null
                    navController.navigate("welcome") {
                        popUpTo(0)
                    }
                },
                onRequireLogin = {
                    showLoginPromptDialog = true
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
                    currentQueue = songs
                    currentQueueTitle = "Todas las canciones"
                    currentSong = song
                    currentSongId = song.id
                    isPlaying = true
                    navController.navigate("player/${song.id}")
                },
                onAddToPlaylist = { song ->
                    if (currentUser == null) {
                        showLoginPromptDialog = true
                    } else {
                        songToAddToPlaylist = song
                    }
                }
            )
        }

        composable(
            route = "playlists/{idUsuario}",
            arguments = listOf(navArgument("idUsuario") { type = NavType.IntType })
        ) { backStackEntry ->
            val routeUserId = backStackEntry.arguments?.getInt("idUsuario") ?: 0
            val idUsuario = if (routeUserId > 0) routeUserId else (currentUser?.id_usuario ?: 0)

            PlaylistsScreen(
                idUsuario = idUsuario,
                apiService = apiService,
                currentSongId = currentSongId,
                allSongs = songs,
                onSongClick = { cancion, playlistSongs, playlistName ->
                    currentQueue = playlistSongs
                    currentQueueTitle = "Playlist: $playlistName"
                    currentSong = cancion
                    currentSongId = cancion.id
                    isPlaying = true
                    navController.navigate("player/${cancion.id}")
                },
                onAddToPlaylist = { song ->
                    if (currentUser == null) {
                        showLoginPromptDialog = true
                    } else {
                        songToAddToPlaylist = song
                    }
                }
            )
        }

        composable(
            route = "player/{songId}",
            arguments = listOf(navArgument("songId") { type = NavType.IntType })
        ) { backStackEntry ->
            val songId = backStackEntry.arguments?.getInt("songId")
            val activeQueue = if (currentQueue.isNotEmpty()) currentQueue else songs

            val activeSong = activeQueue.find { it.id == songId }
                ?: songs.find { it.id == songId }
                ?: if (currentSong?.id == songId) currentSong else activeQueue.find { it.id == currentSongId }

            var playbackSeconds by remember(songId) { mutableStateOf(0) }
            val activeSongTotalSeconds = remember(activeSong?.duration) {
                parseDurationToSeconds(activeSong?.duration)
            }

            LaunchedEffect(isPlaying, songId) {
                if (!isPlaying || activeSong == null) return@LaunchedEffect
                while (isPlaying && playbackSeconds < activeSongTotalSeconds) {
                    kotlinx.coroutines.delay(1000L)
                    playbackSeconds = (playbackSeconds + 1).coerceAtMost(activeSongTotalSeconds)
                }
            }

            val progressFraction = if (activeSongTotalSeconds > 0) {
                playbackSeconds.toFloat() / activeSongTotalSeconds.toFloat()
            } else {
                0f
            }

            PlayerScreen(
                song = activeSong,
                isPlaying = isPlaying,
                progressFraction = progressFraction,
                queue = activeQueue,
                queueTitle = currentQueueTitle,
                onBack = { navController.popBackStack() },
                onTogglePlayPause = { isPlaying = !isPlaying },
                onPrevious = {
                    activeSong?.let { current ->
                        val idx = activeQueue.indexOfFirst { it.id == current.id }
                        if (idx > 0) {
                            val prev = activeQueue[idx - 1]
                            currentSong = prev
                            currentSongId = prev.id
                            playbackSeconds = 0
                            navController.navigate("player/${prev.id}") {
                                popUpTo("player/{songId}") { inclusive = true }
                            }
                        }
                    }
                },
                onNext = {
                    activeSong?.let { current ->
                        val idx = activeQueue.indexOfFirst { it.id == current.id }
                        if (idx != -1 && idx < activeQueue.lastIndex) {
                            val next = activeQueue[idx + 1]
                            currentSong = next
                            currentSongId = next.id
                            playbackSeconds = 0
                            navController.navigate("player/${next.id}") {
                                popUpTo("player/{songId}") { inclusive = true }
                            }
                        }
                    }
                },
                onSeek = { fraction ->
                    playbackSeconds = (fraction * activeSongTotalSeconds).toInt()
                },
                onSelectSongFromQueue = { queueSong: Song ->
                    currentSong = queueSong
                    currentSongId = queueSong.id
                    playbackSeconds = 0
                    isPlaying = true
                    navController.navigate("player/${queueSong.id}") {
                        popUpTo("player/{songId}") { inclusive = true }
                    }
                },
                onAddToPlaylist = { song: Song ->
                    if (currentUser == null) {
                        showLoginPromptDialog = true
                    } else {
                        songToAddToPlaylist = song
                    }
                }
            )
        }
    }

    songToAddToPlaylist?.let { targetSong ->
        AddToPlaylistDialog(
            song = targetSong,
            idUsuario = currentUser?.id_usuario ?: 0,
            apiService = apiService,
            onDismiss = { songToAddToPlaylist = null },
            onRequireLogin = {
                songToAddToPlaylist = null
                showLoginPromptDialog = true
            }
        )
    }

    if (showLoginPromptDialog) {
        AlertDialog(
            onDismissRequest = { showLoginPromptDialog = false },
            title = { Text("Inicia sesión requerida") },
            text = { Text("Para administrar tus playlists o guardar canciones, necesitas iniciar sesión en tu cuenta.") },
            confirmButton = {
                Button(onClick = {
                    showLoginPromptDialog = false
                    navController.navigate("login")
                }) {
                    Text("Iniciar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoginPromptDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}