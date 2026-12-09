package com.aaron.practica_mobil.data.model

import com.google.gson.annotations.SerializedName
import java.util.Locale

data class Song(
    @SerializedName("id_cancion") val id: Int,
    @SerializedName("cancion") val title: String,
    @SerializedName("artista") val artist: String,
    @SerializedName("album") val album: String,
    @SerializedName(
        value = "duracion",
        alternate = [
            "duration",
            "tiempo",
            "length",
            "time",
            "duracion_cancion",
            "duracionCancion",
            "song_duration",
            "songDuration",
            "sec",
            "segundos",
            "seg"
        ]
    )
    val duration: String? = null,
    @SerializedName("genero") val genere: String? = null,
    @SerializedName(value = "imagen", alternate = ["cover", "image", "artwork", "foto", "url_imagen", "portada"]) val imageUrl: String? = null
)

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
    return durationStr.toDoubleOrNull()?.toInt() ?: 180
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
    val secs = durationStr.toDoubleOrNull()?.toInt() ?: return durationStr
    return formatSecondsToTime(secs)
}

fun calculateTotalPlaylistDuration(songs: List<Song>): String {
    var totalSeconds = 0
    for (song in songs) {
        totalSeconds += parseDurationToSeconds(song.duration)
    }
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return if (h > 0) {
        String.format(Locale.getDefault(), "%d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale.getDefault(), "%d:%02d", m, s)
    }
}
