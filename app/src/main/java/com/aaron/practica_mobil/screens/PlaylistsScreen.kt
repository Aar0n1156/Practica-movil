package com.aaron.practica_mobil.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aaron.practica_mobil.R
import com.aaron.practica_mobil.data.model.Song
import com.aaron.practica_mobil.data.remote.ApiErrorParser
import com.aaron.practica_mobil.data.remote.ApiService
import com.aaron.practica_mobil.data.remote.CreatePlaylistRequest
import com.aaron.practica_mobil.data.remote.PlaylistItem
import com.aaron.practica_mobil.data.remote.createPlaylistWithFallback
import com.aaron.practica_mobil.data.remote.getPlaylistSongsWithFallback
import com.aaron.practica_mobil.data.remote.getPlaylistsWithFallback
import com.aaron.practica_mobil.ui.components.SongBox
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsScreen(
    idUsuario: Int,
    apiService: ApiService,
    currentSongId: Int? = null,
    onPlaylistClick: (Int) -> Unit = {},
    onSongClick: (cancion: Song, playlistSongs: List<Song>, playlistName: String) -> Unit = { _, _, _ -> },
    onAddToPlaylist: ((Song) -> Unit)? = null
) {
    val scope = rememberCoroutineScope()

    var playlists by remember { mutableStateOf<List<PlaylistItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showCreateDialog by remember { mutableStateOf(false) }
    var nombreNuevaPlaylist by remember { mutableStateOf("") }

    var selectedPlaylist by remember { mutableStateOf<PlaylistItem?>(null) }
    var cancionesPlaylist by remember { mutableStateOf<List<Song>>(emptyList()) }
    var loadingSongs by remember { mutableStateOf(false) }

    LaunchedEffect(selectedPlaylist) {
        val actual = selectedPlaylist ?: return@LaunchedEffect
        loadingSongs = true
        cancionesPlaylist = emptyList()
        try {
            cancionesPlaylist = getPlaylistSongsWithFallback(actual.id_playlist, apiService)
        }catch (e: Exception){
            errorMessage = ApiErrorParser.parseError(e, "Error al cargar canciones")
        } finally {
            loadingSongs = false
        }
    }

    fun cargarPlaylists(){
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                playlists = getPlaylistsWithFallback(idUsuario, apiService)
            } catch (e: Exception){
                errorMessage = ApiErrorParser.parseError(e, "Error al cargar playlists")
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(idUsuario) {
        cargarPlaylists()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo2),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Scaffold(
            containerColor = Color.Transparent,
            /*topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = { Text("Mis Playlists") }
                )
            },*/
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Crear playlist")
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                if (isLoading || loadingSongs) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }

                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                val actualPlaylist = selectedPlaylist

                if (actualPlaylist != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .width(120.dp)
                            .height(42.dp)
                            .clickable { selectedPlaylist = null }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.littlebutton),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                        Text(text = "Volver", fontWeight = FontWeight.Bold, color = Color.Black)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = actualPlaylist.playlist,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(cancionesPlaylist, key = { it.id }) { cancion ->
                            SongBox(
                                song = cancion,
                                isPlaying = cancion.id == currentSongId,
                                onClick = { onSongClick(cancion, cancionesPlaylist, actualPlaylist.playlist) },
                                onAddToPlaylist = onAddToPlaylist?.let { cb -> { cb(cancion) } }
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Mis playlists",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(playlists) { playlist ->
                            val creadorTexto = playlist.creador?.takeIf { it != "null" && it.isNotBlank() }
                                ?: "Usuario ${playlist.id_usuario}"
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedPlaylist = playlist
                                        onPlaylistClick(playlist.id_playlist)
                                    },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                            ) {
                                Column(modifier = Modifier.padding(all = 16.dp)) {
                                    Text(
                                        text = playlist.playlist,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Creador: $creadorTexto • Duración: ${playlist.duracion ?: "00:00:00"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showCreateDialog) {
                AlertDialog(
                    onDismissRequest = { showCreateDialog = false },
                    title = { Text("Nueva playlist") },
                    text = {
                        OutlinedTextField(
                            value = nombreNuevaPlaylist,
                            onValueChange = { nombreNuevaPlaylist = it },
                            label = { Text("Nombre de la playlist") },
                            singleLine = true
                        )
                    },
                    confirmButton = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(110.dp)
                                .height(40.dp)
                                .clickable {
                                    val nombreLimpio = nombreNuevaPlaylist.trim()
                                    if (nombreLimpio.isNotEmpty()) {
                                        scope.launch {
                                            isLoading = true
                                            errorMessage = null
                                            try {
                                                createPlaylistWithFallback(
                                                    CreatePlaylistRequest(
                                                        id_usuario = idUsuario,
                                                        duracion = "00:00:00",
                                                        nombre = nombreLimpio
                                                    ),
                                                    apiService
                                                )
                                                nombreNuevaPlaylist = ""
                                                showCreateDialog = false
                                                cargarPlaylists()
                                            } catch (e: Exception) {
                                                isLoading = false
                                                errorMessage = ApiErrorParser.parseError(e, "Error al crear playlist")
                                            }
                                        }
                                    }
                                }
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.littlebutton),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                            Text("Crear", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCreateDialog = false }) {
                            Text("Cancelar", color = Color.Black)
                        }
                    }
                )
            }
        }
    }
}
