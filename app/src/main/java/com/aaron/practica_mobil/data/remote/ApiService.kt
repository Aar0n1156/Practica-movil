package com.aaron.practica_mobil.data.remote

import com.aaron.practica_mobil.data.model.Song
import com.google.gson.annotations.SerializedName
import retrofit2.HttpException
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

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
    suspend fun register(@Body registerRequest: RegisterRequest): RegisterResponse

    @GET("api/playlist")
    suspend fun getPlaylists(): List<PlaylistItem>

    @GET("api/playlist/usuario/{id}")
    suspend fun getPlaylistsByUserPath(@Path("id") idUsuario: Int): List<PlaylistItem>

    @GET("api/playlist")
    suspend fun getPlaylistsByQuery(@Query("id_usuario") idUsuario: Int): List<PlaylistItem>

    @GET("api/playlist/{id}/canciones")
    suspend fun getPlaylistSongsPath(@Path("id") playlistId: Int): List<Song>

    @GET("api/playlist/{id}/cancion")
    suspend fun getPlaylistSongsSinglePath(@Path("id") playlistId: Int): List<Song>

    @GET("api/playlist/canciones/{id}")
    suspend fun getPlaylistSongsAltPath(@Path("id") playlistId: Int): List<Song>

    @GET("api/playlist/{id}")
    suspend fun getPlaylistSongsDirect(@Path("id") playlistId: Int): List<Song>

    @POST("api/playlist")
    suspend fun createPlaylist(@Body request: CreatePlaylistRequest): CreatePlaylistResponse

    @POST("api/playlist/canciones")
    suspend fun addSongToPlaylistBody(@Body request: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlist/cancion")
    suspend fun addSongToPlaylistSingle(@Body request: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlist/{id}/canciones")
    suspend fun addSongToPlaylistPath(
        @Path("id") playlistId: Int,
        @Body request: AddSongToPlaylistRequest
    ): AddSongToPlaylistResponse

    @POST("api/playlist/{id}/cancion")
    suspend fun addSongToPlaylistPathSingle(
        @Path("id") playlistId: Int,
        @Body request: AddSongToPlaylistRequest
    ): AddSongToPlaylistResponse
}

suspend fun getPlaylistsWithFallback(
    idUsuario: Int,
    apiService: ApiService
): List<PlaylistItem> {
    if (idUsuario > 0) {
        try {
            return apiService.getPlaylistsByUserPath(idUsuario)
        } catch (e: HttpException) {
            if (e.code() != 404) throw e
        }
        try {
            return apiService.getPlaylistsByQuery(idUsuario)
        } catch (e: HttpException) {
            if (e.code() != 404) throw e
        }
    }
    return apiService.getPlaylists()
}

suspend fun getPlaylistSongsWithFallback(
    playlistId: Int,
    apiService: ApiService
): List<Song> {
    try {
        return apiService.getPlaylistSongsPath(playlistId)
    } catch (e: HttpException) {
        if (e.code() != 404) throw e
    }
    try {
        return apiService.getPlaylistSongsSinglePath(playlistId)
    } catch (e: HttpException) {
        if (e.code() != 404) throw e
    }
    try {
        return apiService.getPlaylistSongsAltPath(playlistId)
    } catch (e: HttpException) {
        if (e.code() != 404) throw e
    }
    return apiService.getPlaylistSongsDirect(playlistId)
}

suspend fun addSongToPlaylistWithFallback(
    playlistId: Int,
    songId: Int,
    apiService: ApiService
): AddSongToPlaylistResponse {
    val req = AddSongToPlaylistRequest(id_playlist = playlistId, id_cancion = songId)
    try {
        return apiService.addSongToPlaylistBody(req)
    } catch (e: HttpException) {
        if (e.code() != 404) throw e
    }
    try {
        return apiService.addSongToPlaylistSingle(req)
    } catch (e: HttpException) {
        if (e.code() != 404) throw e
    }
    try {
        return apiService.addSongToPlaylistPath(playlistId, req)
    } catch (e: HttpException) {
        if (e.code() != 404) throw e
    }
    return apiService.addSongToPlaylistPathSingle(playlistId, req)
}
