package com.aaron.practica_mobil.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aaron.practica_mobil.R
import com.aaron.practica_mobil.data.model.Song
import com.aaron.practica_mobil.ui.components.SongBox
import com.aaron.practica_mobil.ui.theme.Practica_MobilTheme
import java.util.Locale

fun parseDurationToSeconds(durationStr: String?): Int {
    if (durationStr.isNullOrBlank()) return 180
    if (durationStr.contains(":")) {
        val parts = durationStr.split(":")
        return when (parts.size) {
            3 -> {
                val h = parts[0].toIntOrNull() ?: 0
                val m = parts[1].toIntOrNull() ?: 0
                val s = parts[2].toIntOrNull() ?: 0
                h * 3600 + m * 60 + s
            }
            2 -> {
                val m = parts[0].toIntOrNull() ?: 0
                val s = parts[1].toIntOrNull() ?: 0
                m * 60 + s
            }
            else -> 180
        }
    }
    return durationStr.toIntOrNull() ?: 180
}

fun formatSecondsToTime(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", m, s)
}

fun formatTotalDuration(durationStr: String?): String {
    if (durationStr.isNullOrBlank()) return "3:00"
    if (durationStr.contains(":")) {
        val parts = durationStr.split(":")
        if (parts.size >= 2) {
            val m = parts[parts.size - 2].toIntOrNull() ?: 0
            val s = parts[parts.size - 1].toIntOrNull() ?: 0
            return String.format(Locale.getDefault(), "%d:%02d", m, s)
        }
    }
    val secs = durationStr.toIntOrNull() ?: return durationStr
    return formatSecondsToTime(secs)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    song: Song?,
    isPlaying: Boolean,
    progressFraction: Float,
    currentTimeText: String = "0:00",
    totalTimeText: String = "0:00",
    queue: List<Song> = emptyList(),
    queueTitle: String = "Cola de reproducción",
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit,
    onSelectSongFromQueue: (Song) -> Unit = {},
    onAddToPlaylist: ((Song) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showQueueSheet by remember { mutableStateOf(false) }

    val totalSeconds = remember(song?.duration) { parseDurationToSeconds(song?.duration) }
    val currentSeconds = (progressFraction.coerceIn(0f, 1f) * totalSeconds).toInt()
    val calculatedCurrentTime = formatSecondsToTime(currentSeconds)
    val calculatedTotalTime = formatTotalDuration(song?.duration)


    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = com.aaron.practica_mobil.R.drawable.player),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Scaffold(
            containerColor = Color.Transparent,
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    ),
                    title = { Text("Reproductor") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    },
                    actions = {
                        if (song != null && onAddToPlaylist != null) {
                            IconButton(onClick = { onAddToPlaylist(song) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                                    contentDescription = "Añadir a playlist"
                                )
                            }
                        }
                        IconButton(onClick = { showQueueSheet = true }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                contentDescription = "Cola de reproducción"
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            if (song == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay ninguna canción seleccionada.")
                }
                return@Scaffold
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (!song.imageUrl.isNullOrBlank()) {
                        coil.compose.AsyncImage(
                            model = song.imageUrl,
                            contentDescription = "Álbum ${song.album}",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Album,
                            contentDescription = "Álbum ${song.album}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(110.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = song.album,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Slider(
                        value = progressFraction.coerceIn(0f, 1f),
                        onValueChange = onSeek,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (currentTimeText != "0:00") currentTimeText else calculatedCurrentTime,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (totalTimeText != "0:00") totalTimeText else calculatedTotalTime,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPrevious,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.backward),
                            contentDescription = "Anterior",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                    }

                    FilledIconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier.size(80.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.Transparent)
                    ) {
                        Image(
                            painter = painterResource(id = if (isPlaying) R.drawable.pause else R.drawable.play),
                            contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                    }

                    IconButton(
                        onClick = onNext,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.foreward),
                            contentDescription = "Siguiente",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                    }
                }
            }

            if (showQueueSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showQueueSheet = false }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = queueTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${queue.size} canciones en la cola",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (queue.isEmpty()) {
                            Text(
                                text = "La cola está vacía",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 400.dp)
                                    .padding(bottom = 16.dp)
                            ) {
                                items(queue, key = { it.id }) { queueSong ->
                                    SongBox(
                                        song = queueSong,
                                        isPlaying = queueSong.id == song.id,
                                        onClick = {
                                            onSelectSongFromQueue(queueSong)
                                            showQueueSheet = false
                                        },
                                        onAddToPlaylist = if (onAddToPlaylist != null) {
                                            { onAddToPlaylist(queueSong) }
                                        } else null
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PlayerScreenPreview() {
    Practica_MobilTheme(){
       PlayerScreen(
           song = Song(
               id = 1,
               title = "In the End",
               artist = "Linkin Park",
               album = "Hybrid Theory",
               duration = "03:36"
           ),
           isPlaying = true,
           progressFraction = 0.42f,
           onBack = {},
           onTogglePlayPause = {},
           onPrevious = {},
           onNext = {},
           onSeek = {}
       )
   }
}

@Preview(showBackground = true, name = "Sin canción")
@Composable
fun PlayerScreenEmptyPreview() {
    Practica_MobilTheme() {
        PlayerScreen(
            song = null,
            isPlaying = false,
            progressFraction = 0f,
            onBack = {},
            onTogglePlayPause = {},
            onPrevious = {},
            onNext = {},
            onSeek = {}
        )
    }
}
