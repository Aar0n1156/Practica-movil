package com.aaron.practica_mobil.data.remote

import com.aaron.practica_mobil.data.model.Song
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class LoginRequest(val correo: String, val  contrasena: String)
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
    val id_suscripcion: Int,
    val playlist: String,
    val duracion: String,
    val id_usuario: Int,
    val creador: String
)
data class CreatePlaylistRequest(
    val nombre: String,
    val duracion: String = "00:00:00",
    val id_usuario: Int
)
interface ApiService {
    @GET("/api/canciones")
    suspend fun getSongs(): List<Song>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/auth/register")
    suspend fun register(@Body registerRequest: RegisterRequest): RegisterResponse

    @GET("api/playlists")
    suspend fun gatPlaylists(): List<PlaylistItem>

    @GET("api/playlists/{id}/canciones")
    suspend fun getPlaylistSongs(@Path("id") playlistId: Int): List<Song>

    @POST("api/playlists")
    suspend fun createPlaylist(@Body request: CreatePlaylistRequest): CreatePlaylistRequest
}