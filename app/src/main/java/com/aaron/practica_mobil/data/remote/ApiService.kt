package com.aaron.practica_mobil.data.remote

import com.aaron.practica_mobil.data.model.Song
import com.google.gson.annotations.SerializedName
import retrofit2.HttpException
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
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
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @GET("api/playlist")
    suspend fun getPlaylists(): List<PlaylistItem>

    @GET("api/playlists")
    suspend fun getPlaylistsPlural(): List<PlaylistItem>

    @GET("api/playlist/usuario/{id}")
    suspend fun getPlaylistsByUserPath(@Path("id") idUsuario: Int): List<PlaylistItem>

    @GET("api/playlists/usuario/{id}")
    suspend fun getPlaylistsPluralByUserPath(@Path("id") idUsuario: Int): List<PlaylistItem>

    @GET("api/playlist")
    suspend fun getPlaylistsByQuery(@Query("id_usuario") idUsuario: Int): List<PlaylistItem>

    @GET("api/playlist/{id}/canciones")
    suspend fun getPlaylistSongsPath(@Path("id") playlistId: Int): List<Song>

    @GET("api/playlists/{id}/canciones")
    suspend fun getPlaylistSongsPluralPath(@Path("id") playlistId: Int): List<Song>

    @GET("api/playlist/{id}/cancion")
    suspend fun getPlaylistSongsSinglePath(@Path("id") playlistId: Int): List<Song>

    @GET("api/playlist/canciones/{id}")
    suspend fun getPlaylistSongsAltPath(@Path("id") playlistId: Int): List<Song>

    @GET("api/playlist/{id}")
    suspend fun getPlaylistSongsDirect(@Path("id") playlistId: Int): List<Song>

    @POST("api/playlist")
    suspend fun createPlaylistPrimary(@Body request: CreatePlaylistRequest): CreatePlaylistResponse

    @POST("api/playlists")
    suspend fun createPlaylistPlural(@Body request: CreatePlaylistRequest): CreatePlaylistResponse

    @POST("api/playlist/crear")
    suspend fun createPlaylistCrear(@Body request: CreatePlaylistRequest): CreatePlaylistResponse

    @POST("api/playlists/crear")
    suspend fun createPlaylistPluralCrear(@Body request: CreatePlaylistRequest): CreatePlaylistResponse

    // Add song variants - POST
    @POST("api/playlist/canciones")
    suspend fun addSongBody1(@Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlists/canciones")
    suspend fun addSongBody2(@Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlist/cancion")
    suspend fun addSongBody3(@Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlist/agregar")
    suspend fun addSongBody4(@Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlist/add")
    suspend fun addSongBody5(@Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlist/agregar-cancion")
    suspend fun addSongBody6(@Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlist/{id}/canciones")
    suspend fun addSongPath1(@Path("id") id: Int, @Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlists/{id}/canciones")
    suspend fun addSongPath2(@Path("id") id: Int, @Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlist/{id}/cancion")
    suspend fun addSongPath3(@Path("id") id: Int, @Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlist/{id}/agregar")
    suspend fun addSongPath4(@Path("id") id: Int, @Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlist/{id}/add")
    suspend fun addSongPath5(@Path("id") id: Int, @Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @POST("api/playlist/{id}/agregar-cancion")
    suspend fun addSongPath6(@Path("id") id: Int, @Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    // Add song variants - PUT
    @PUT("api/playlist/{id}/canciones")
    suspend fun addSongPut1(@Path("id") id: Int, @Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @PUT("api/playlist/{id}/cancion")
    suspend fun addSongPut2(@Path("id") id: Int, @Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    @PUT("api/playlist/canciones")
    suspend fun addSongPut3(@Body req: AddSongToPlaylistRequest): AddSongToPlaylistResponse

    // Add song variants - Query params
    @POST("api/playlist/canciones")
    suspend fun addSongQuery1(@Query("id_playlist") pid: Int, @Query("id_cancion") cid: Int): AddSongToPlaylistResponse

    @POST("api/playlist/{id}/canciones")
    suspend fun addSongQuery2(@Path("id") id: Int, @Query("id_cancion") cid: Int): AddSongToPlaylistResponse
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
            return apiService.getPlaylistsPluralByUserPath(idUsuario)
        } catch (e: HttpException) {
            if (e.code() != 404) throw e
        }
        try {
            return apiService.getPlaylistsByQuery(idUsuario)
        } catch (e: HttpException) {
            if (e.code() != 404) throw e
        }
    }
    try {
        return apiService.getPlaylists()
    } catch (e: HttpException) {
        if (e.code() != 404) throw e
    }
    return apiService.getPlaylistsPlural()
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
        return apiService.getPlaylistSongsPluralPath(playlistId)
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

suspend fun createPlaylistWithFallback(
    request: CreatePlaylistRequest,
    apiService: ApiService
): CreatePlaylistResponse {
    try {
        return apiService.createPlaylistPrimary(request)
    } catch (e: HttpException) {
        if (e.code() != 404) throw e
    }
    try {
        return apiService.createPlaylistPlural(request)
    } catch (e: HttpException) {
        if (e.code() != 404) throw e
    }
    try {
        return apiService.createPlaylistCrear(request)
    } catch (e: HttpException) {
        if (e.code() != 404) throw e
    }
    return apiService.createPlaylistPluralCrear(request)
}

suspend fun addSongToPlaylistWithFallback(
    playlistId: Int,
    songId: Int,
    apiService: ApiService
): AddSongToPlaylistResponse {
    val req = AddSongToPlaylistRequest(id_playlist = playlistId, id_cancion = songId)
    val candidates = listOf<suspend () -> AddSongToPlaylistResponse>(
        { apiService.addSongBody1(req) },
        { apiService.addSongBody2(req) },
        { apiService.addSongBody3(req) },
        { apiService.addSongBody4(req) },
        { apiService.addSongBody5(req) },
        { apiService.addSongBody6(req) },
        { apiService.addSongPath1(playlistId, req) },
        { apiService.addSongPath2(playlistId, req) },
        { apiService.addSongPath3(playlistId, req) },
        { apiService.addSongPath4(playlistId, req) },
        { apiService.addSongPath5(playlistId, req) },
        { apiService.addSongPath6(playlistId, req) },
        { apiService.addSongPut1(playlistId, req) },
        { apiService.addSongPut2(playlistId, req) },
        { apiService.addSongPut3(req) },
        { apiService.addSongQuery1(playlistId, songId) },
        { apiService.addSongQuery2(playlistId, songId) }
    )

    var lastException: Exception? = null
    for (candidate in candidates) {
        try {
            return candidate()
        } catch (e: HttpException) {
            lastException = e
            if (e.code() != 404 && e.code() != 400 && e.code() != 405) {
                throw e
            }
        } catch (e: Exception) {
            lastException = e
        }
    }
    throw lastException ?: Exception("No se pudo añadir la canción a la playlist")
}
