package com.aaron.practica_mobil.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aaron.practica_mobil.data.model.Song
import com.aaron.practica_mobil.data.remote.AddSongToPlaylistRequest
import com.aaron.practica_mobil.data.remote.ApiErrorParser
import com.aaron.practica_mobil.data.remote.ApiService
import com.aaron.practica_mobil.data.remote.CreatePlaylistRequest
import com.aaron.practica_mobil.data.remote.PlaylistItem
import kotlinx.coroutines.launch

@Composable
fun AddToPlaylistDialog(
    song: Song,
    idUsuario: Int = 0,
    apiService: ApiService,
    onDismiss: () -> Unit,
    onRequireLogin: () -> Unit = {},
    onAddedSuccess: (playlistName: String) -> Unit = {}
) {
    if (idUsuario <= 0) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Inicia sesión requerida") },
            text = { Text("Para guardar canciones en tus playlists o crear nuevas, inicia sesión en tu cuenta.") },
            confirmButton = {
                Button(onClick = {
                    onDismiss()
                    onRequireLogin()
                }) {
                    Text("Iniciar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        )
        return
    }

    val scope = rememberCoroutineScope()
    var playlists by remember { mutableStateOf<List<PlaylistItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showCreateNew by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        try {
            playlists = apiService.getPlaylists()
        } catch (e: Exception) {
            errorMessage = ApiErrorParser.parseError(e, "Error al obtener playlists")
        } finally {
            isLoading = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (showCreateNew) "Crear y añadir a playlist" else "Añadir a playlist")
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Canción: ${song.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (isSaving || isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else if (showCreateNew) {
                    OutlinedTextField(
                        value = newPlaylistName,
                        onValueChange = { newPlaylistName = it },
                        label = { Text("Nombre de la nueva playlist") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Button(
                        onClick = { showCreateNew = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Crear nueva playlist")
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    if (playlists.isEmpty()) {
                        Text(
                            text = "No tienes playlists creadas.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp)
                        ) {
                            items(playlists, key = { it.id_playlist }) { playlist ->
                                val creadorTexto = playlist.creador?.takeIf { it != "null" && it.isNotBlank() }
                                    ?: "Usuario ${playlist.id_usuario}"
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            scope.launch {
                                                isSaving = true
                                                try {
                                                    apiService.addSongToPlaylist(
                                                        playlist.id_playlist,
                                                        AddSongToPlaylistRequest(
                                                            id_playlist = playlist.id_playlist,
                                                            id_cancion = song.id
                                                        )
                                                    )
                                                    onAddedSuccess(playlist.playlist)
                                                    onDismiss()
                                                } catch (e: Exception) {
                                                    errorMessage = ApiErrorParser.parseError(e, "Error al añadir canción")
                                                } finally {
                                                    isSaving = false
                                                }
                                            }
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(all = 12.dp)) {
                                        Text(text = playlist.playlist, style = MaterialTheme.typography.titleMedium)
                                        Text(text = "Creador: $creadorTexto", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            if (showCreateNew) {
                Button(
                    enabled = newPlaylistName.trim().isNotEmpty() && !isSaving,
                    onClick = {
                        val nombreLimpio = newPlaylistName.trim()
                        scope.launch {
                            isSaving = true
                            errorMessage = null
                            try {
                                val created = apiService.createPlaylist(
                                    CreatePlaylistRequest(
                                        nombre = nombreLimpio,
                                        duracion = "00:00:00",
                                        id_usuario = idUsuario
                                    )
                                )
                                val playlistId = created.id_playlist
                                if (playlistId > 0) {
                                    apiService.addSongToPlaylist(
                                        playlistId,
                                        AddSongToPlaylistRequest(
                                            id_playlist = playlistId,
                                            id_cancion = song.id
                                        )
                                    )
                                }
                                onAddedSuccess(nombreLimpio)
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = ApiErrorParser.parseError(e, "Error al crear playlist o añadir canción")
                            } finally {
                                isSaving = false
                            }
                        }
                    }
                ) {
                    Text("Crear y añadir")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                if (showCreateNew) {
                    showCreateNew = false
                } else {
                    onDismiss()
                }
            }) {
                Text(if (showCreateNew) "Volver" else "Cancelar")
            }
        }
    )
}
