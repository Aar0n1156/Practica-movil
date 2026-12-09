package com.aaron.practica_mobil.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aaron.practica_mobil.data.model.Song
import java.util.Locale

fun formatSongDuration(durationStr: String?): String {
    if (durationStr.isNullOrBlank()) return ""
    if (durationStr.contains(":")) {
        val parts = durationStr.split(":")
        if (parts.size >= 2) {
            val m = parts[parts.size - 2].toIntOrNull() ?: 0
            val s = parts[parts.size - 1].toIntOrNull() ?: 0
            return String.format(Locale.getDefault(), "%d:%02d", m, s)
        }
    }
    val secs = durationStr.toDoubleOrNull()?.toInt() ?: return durationStr
    val m = secs / 60
    val s = secs % 60
    return String.format(Locale.getDefault(), "%d:%02d", m, s)
}

@Composable
fun SongBox(
    song: Song,
    isPlaying: Boolean = false,
    onClick: () -> Unit,
    onAddToPlaylist: (() -> Unit)? = null,
    modifier: Modifier = Modifier
){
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

    val formattedDuration = remember(song.duration) { formatSongDuration(song.duration) }
    val subtitleText = if (formattedDuration.isNotBlank()) {
        "${song.artist} • ${song.album} • $formattedDuration"
    } else {
        "${song.artist} • ${song.album}"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(aeroBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = Color.Transparent,
        tonalElevation = if(isPlaying) 8.dp else 4.dp,
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(aeroBrush)
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ){
                    if (!song.imageUrl.isNullOrBlank()) {
                        coil.compose.AsyncImage(
                            model = song.imageUrl,
                            contentDescription = "Portada de ${song.title}",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Portada de ${song.title}",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                if (isPlaying){
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Reproduciendo",
                        tint = Color.White,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                if (onAddToPlaylist != null) {
                    IconButton(onClick = onAddToPlaylist) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                            contentDescription = "Añadir a playlist",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SongBoxPreview() {
    SongBox(
        song = Song(
            id = 1,
            title = "The House Jack Built (Remastered)",
            artist = "Metallica",
            album = "Load (Remastered)",
            duration = "03:36"
        ),
        isPlaying = false,
        onClick = {}
    )
}
