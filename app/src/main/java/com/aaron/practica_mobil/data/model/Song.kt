package com.aaron.practica_mobil.data.model

import com.google.gson.annotations.SerializedName

data class Song(
    @SerializedName("id_cancion") val id: Int,
    @SerializedName("cancion") val title: String,
    @SerializedName("artista") val artist: String,
    @SerializedName("album") val album: String,
    @SerializedName("duracion") val duration: String? = null,
    @SerializedName("genero") val genere: String? = null,
    @SerializedName(value = "imagen", alternate = ["cover", "image", "artwork", "foto", "url_imagen", "portada"]) val imageUrl: String? = null
)
