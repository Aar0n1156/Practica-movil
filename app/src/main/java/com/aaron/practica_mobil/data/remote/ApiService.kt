package com.aaron.practica_mobil.data.remote

import com.aaron.practica_mobil.data.model.Song
import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class LoginRequest(val correo: String, val contrasena: String)
data class RegisterRequest(
    val nombre: String,
    val correo: String,
    val telefono: String = "",
    val contrasena: String,
    val id_suscripcion: Int = 1
)
data class UsuarioDto(
    val id_usuario: Int,
    val nombre: String,
    val correo: String,
    val FechaDeRegistro: String? = null,
    val id_suscripcion: Int? = null
)
data class LoginResponse(val usuario: UsuarioDto)
data class RegisterResponse(
    val id_usuario: Int,
    val nombre: String,
    val correo: String,
    val id_suscripcion: Int
)

data class PlaylistItem(
    @SerializedName("id_playlist") val id_playlist: Int = 0,
    @SerializedName(value = "playlist", alternate = ["nombre", "nombre_playlist"]) val playlist: String = "",
    @SerializedName("duracion") val duracion: String? = "00:00:00",
    @SerializedName("id_usuario") val id_usuario: Int = 0,
    @SerializedName(value = "creador", alternate = ["usuario", "nombre_usuario", "nombre_creador"]) val creador: String? = null
)

data class CreatePlaylistRequest(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("playlist") val playlist: String = nombre,
    @SerializedName("duracion") val duracion: String = "00:00:00",
    @SerializedName("id_usuario") val id_usuario: Int
)

data class CreatePlaylistResponse(
    @SerializedName(value = "id_playlist", alternate = ["id", "id_playlist_creada", "insertId"]) val id_playlist: Int = 0,
    @SerializedName(value = "nombre", alternate = ["playlist"]) val nombre: String = "",
    @SerializedName("duracion") val duracion: String = "00:00:00",
    @SerializedName("id_usuario") val id_usuario: Int = 0
)

data class AddSongToPlaylistRequest(
    @SerializedName("id_playlist") val id_playlist: Int = 0,
    @SerializedName("id_cancion") val id_cancion: Int = 0,
    @SerializedName("playlist_id") val playlist_id: Int = id_playlist,
    @SerializedName("cancion_id") val cancion_id: Int = id_cancion,
    @SerializedName("idCancion") val idCancion: Int = id_cancion,
    @SerializedName("idPlaylist") val idPlaylist: Int = id_playlist
)

data class AddSongToPlaylistResponse(
    val message: String? = null
)

interface ApiService {
    @GET("/api/canciones")
    suspend fun getSongs(): List<Song>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @GET("api/playlist")
    suspend fun getPlaylists(): List<PlaylistItem>

    @GET("api/playlist/{id}/canciones")
    suspend fun getPlaylistSongs(@Path("id") playlistId: Int): List<Song>

    @POST("api/playlist")
    suspend fun createPlaylist(@Body request: CreatePlaylistRequest): CreatePlaylistResponse

    @POST("api/playlist/{id}/canciones")
    suspend fun addSongToPlaylist(
        @Path("id") playlistId: Int,
        @Body request: AddSongToPlaylistRequest
    ): AddSongToPlaylistResponse
}
