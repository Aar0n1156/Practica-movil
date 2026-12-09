package com.aaron.practica_mobil.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.aaron.practica_mobil.R
import com.aaron.practica_mobil.data.model.Song
import com.aaron.practica_mobil.data.model.calculateTotalPlaylistDuration
import com.aaron.practica_mobil.data.remote.AddSongToPlaylistRequest
import com.aaron.practica_mobil.data.remote.AddSongToPlaylistResponse
import com.aaron.practica_mobil.data.remote.ApiErrorParser
import com.aaron.practica_mobil.data.remote.ApiService
import com.aaron.practica_mobil.data.remote.CreatePlaylistRequest
import com.aaron.practica_mobil.data.remote.CreatePlaylistResponse
import com.aaron.practica_mobil.data.remote.LoginRequest
import com.aaron.practica_mobil.data.remote.LoginResponse
import com.aaron.practica_mobil.data.remote.PlaylistItem
import com.aaron.practica_mobil.data.remote.RegisterRequest
import com.aaron.practica_mobil.data.remote.RegisterResponse
import com.aaron.practica_mobil.data.remote.UsuarioDto
import com.aaron.practica_mobil.ui.components.SongBox
import com.aaron.practica_mobil.ui.theme.Practica_MobilTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsScreen(
    idUsuario: Int,
    apiService: ApiService,
    currentSongId: Int? = null,
    allSongs: List<Song> = emptyList(),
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

    val aeroBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF75BEFF).copy(alpha = 0.75f),
            Color(0xFF336EE5).copy(alpha = 0.60f),
            Color(0xFF143DAF).copy(alpha = 0.70f)
        )
    )

    val aeroBorder = BorderStroke(
        width = 1.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.9f),
                Color.White.copy(alpha = 0.3f),
                Color(0xFF0D256B).copy(alpha = 0.6f)
            )
        )
    )

    LaunchedEffect(selectedPlaylist) {
        val actual = selectedPlaylist ?: return@LaunchedEffect
        loadingSongs = true
        cancionesPlaylist = emptyList()
        try {
            val rawSongs = apiService.getPlaylistSongs(actual.id_playlist)
            cancionesPlaylist = rawSongs.map { playlistSong ->
                val master = allSongs.find { it.id == playlistSong.id }
                playlistSong.copy(
                    imageUrl = playlistSong.imageUrl?.takeIf { !it.isBlank() } ?: master?.imageUrl,
                    duration = playlistSong.duration ?: master?.duration,
                    genere = playlistSong.genere ?: master?.genere
                )
            }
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
                playlists = apiService.getPlaylists()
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
            modifier = Modifier.fillMaxSize(),
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = Color.Transparent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .border(aeroBorder, RoundedCornerShape(16.dp))
                        .background(aeroBrush)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Crear playlist",
                        tint = Color.White
                    )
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
                    Spacer(modifier = Modifier.height(4.dp))
                    val totalDuration = remember(cancionesPlaylist) {
                        calculateTotalPlaylistDuration(cancionesPlaylist)
                    }
                    Text(
                        text = "Duración total: $totalDuration • ${cancionesPlaylist.size} canciones",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().weight(1f)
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
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        items(playlists) { playlist ->
                            val creadorTexto = playlist.creador?.takeIf { it != "null" && it.isNotBlank() }
                                ?: "Usuario ${playlist.id_usuario}"

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(aeroBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedPlaylist = playlist
                                        onPlaylistClick(playlist.id_playlist)
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(aeroBrush)
                                        .padding(all = 16.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = playlist.playlist,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Creador: $creadorTexto",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showCreateDialog) {
                Dialog(onDismissRequest = { showCreateDialog = false }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .border(aeroBorder, RoundedCornerShape(20.dp))
                            .background(aeroBrush)
                            .padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Nueva playlist",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Introduce el nombre de tu nueva playlist:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(aeroBorder, RoundedCornerShape(12.dp))
                                    .background(aeroBrush)
                            ) {
                                TextField(
                                    value = nombreNuevaPlaylist,
                                    onValueChange = { nombreNuevaPlaylist = it },
                                    label = { Text("Nombre de la playlist", color = Color.White.copy(alpha = 0.8f)) },
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        disabledContainerColor = Color.Transparent,
                                        errorContainerColor = Color.Transparent,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedLabelColor = Color(0xFF75BEFF),
                                        unfocusedLabelColor = Color.White.copy(alpha = 0.8f),
                                        cursorColor = Color.White,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            errorMessage?.let { msg ->
                                Text(
                                    text = msg,
                                    color = Color(0xFFFF6B6B),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { showCreateDialog = false }) {
                                    Text("Cancelar", color = Color.White.copy(alpha = 0.85f))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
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
                                                        apiService.createPlaylist(
                                                            CreatePlaylistRequest(
                                                                id_usuario = idUsuario,
                                                                duracion = "00:00:00",
                                                                nombre = nombreLimpio
                                                            )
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
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlaylistsScreenPreview() {
    Practica_MobilTheme {
        PlaylistsScreen(
            idUsuario = 1,
            apiService = object : ApiService {
                override suspend fun getSongs() = emptyList<Song>()
                override suspend fun login(request: LoginRequest) = LoginResponse(UsuarioDto(1, "Test", "test@test.com"))
                override suspend fun register(request: RegisterRequest) = RegisterResponse(1, "Test", "test@test.com", 1)
                override suspend fun getPlaylists() = listOf(
                    PlaylistItem(id_playlist = 1, playlist = "Rock Clásico", duracion = "15:00", id_usuario = 1, creador = "Aaron")
                )
                override suspend fun getPlaylistSongs(playlistId: Int) = emptyList<Song>()
                override suspend fun createPlaylist(request: CreatePlaylistRequest) = CreatePlaylistResponse()
                override suspend fun addSongToPlaylist(playlistId: Int, request: AddSongToPlaylistRequest) = AddSongToPlaylistResponse()
            }
        )
    }
}
