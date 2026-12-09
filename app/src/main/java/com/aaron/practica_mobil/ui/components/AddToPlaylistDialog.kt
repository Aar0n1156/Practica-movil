package com.aaron.practica_mobil.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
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
    val aeroBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF75BEFF).copy(alpha = 0.85f),
            Color(0xFF336EE5).copy(alpha = 0.75f),
            Color(0xFF143DAF).copy(alpha = 0.85f)
        )
    )

    val aeroBorder = BorderStroke(
        width = 1.5.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                Color.White.copy(alpha = 0.4f),
                Color(0xFF0D256B).copy(alpha = 0.7f)
            )
        )
    )

    if (idUsuario <= 0) {
        Dialog(onDismissRequest = onDismiss) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(aeroBorder, RoundedCornerShape(20.dp))
                    .background(aeroBrush)
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Inicia sesión requerida",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Para administrar tus playlists o guardar canciones, necesitas iniciar sesión en tu cuenta.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancelar", color = Color.White.copy(alpha = 0.85f))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onDismiss()
                                onRequireLogin()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2255CC))
                        ) {
                            Text("Iniciar sesión", color = Color.White)
                        }
                    }
                }
            }
        }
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

    Dialog(onDismissRequest = onDismiss) {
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
                    text = if (showCreateNew) "Crear y añadir a playlist" else "Añadir a playlist",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Canción: ${song.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (isSaving || isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                } else if (showCreateNew) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(aeroBorder, RoundedCornerShape(12.dp))
                            .background(aeroBrush)
                    ) {
                        TextField(
                            value = newPlaylistName,
                            onValueChange = { newPlaylistName = it },
                            label = { Text("Nombre de la nueva playlist", color = Color.White.copy(alpha = 0.8f)) },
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
                } else {
                    Button(
                        onClick = { showCreateNew = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2255CC))
                    ) {
                        Text("+ Crear nueva playlist", color = Color.White)
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    if (playlists.isEmpty()) {
                        Text(
                            text = "No tienes playlists creadas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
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
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(aeroBorder, RoundedCornerShape(10.dp))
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
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(aeroBrush)
                                            .padding(12.dp)
                                    ) {
                                        Column {
                                            Text(text = playlist.playlist, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                            Text(text = "Creador: $creadorTexto", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                                        }
                                    }
                                }
                            }
                        }
                    }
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
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = {
                        if (showCreateNew) {
                            showCreateNew = false
                        } else {
                            onDismiss()
                        }
                    }) {
                        Text(if (showCreateNew) "Volver" else "Cancelar", color = Color.White.copy(alpha = 0.85f))
                    }

                    if (showCreateNew) {
                        Spacer(modifier = Modifier.width(8.dp))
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
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2255CC))
                        ) {
                            Text("Crear y añadir", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
