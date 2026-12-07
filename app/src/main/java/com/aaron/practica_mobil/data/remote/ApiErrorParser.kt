package com.aaron.practica_mobil.data.remote

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ApiErrorParser {

    fun parseError(throwable: Throwable, defaultMessage: String = "Ha ocurrido un error inesperado"): String {
        return when (throwable) {
            is SocketTimeoutException -> "Se ha agotado el tiempo de espera. Inténtalo de nuevo más tarde."
            is ConnectException -> "No se pudo establecer conexión con el servidor. Verifica tu red."
            is UnknownHostException -> "No se pudo encontrar el servidor. Verifica tu conexión a internet."
            is HttpException -> parseHttpException(throwable, defaultMessage)
            is IOException -> "Error de red o conexión interrumpida."
            else -> sanitizeMessage(throwable.localizedMessage ?: throwable.message ?: defaultMessage)
        }
    }

    private fun parseHttpException(httpException: HttpException, defaultMessage: String): String {
        val errorBody = try {
            httpException.response()?.errorBody()?.string()
        } catch (_: Exception) {
            null
        }

        if (!errorBody.isNullOrBlank()) {
            try {
                val json = JSONObject(errorBody)
                val apiMsg = when {
                    json.has("message") -> json.getString("message")
                    json.has("error") -> json.getString("error")
                    json.has("msg") -> json.getString("msg")
                    json.has("mensaje") -> json.getString("mensaje")
                    else -> null
                }
                if (!apiMsg.isNullOrBlank()) {
                    return sanitizeMessage(apiMsg)
                }
            } catch (_: Exception) {
                // If body is plain text and short, sanitize and return it
                if (errorBody.length < 150) {
                    return sanitizeMessage(errorBody)
                }
            }
        }

        return when (httpException.code()) {
            400 -> "Solicitud incorrecta. Verifica los datos ingresados."
            401 -> "Credenciales incorrectas o sesión no autorizada."
            403 -> "Acceso denegado."
            404 -> "El recurso solicitado no fue encontrado."
            500, 502, 503 -> "Error interno del servidor. Inténtalo más tarde."
            else -> defaultMessage
        }
    }

    fun sanitizeMessage(message: String): String {
        // Remove IPv4 addresses with optional ports (e.g., 192.168.100.91:3000 or /192.168.100.91)
        val ipRegex = Regex("""/?\b\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}(:\d+)?\b""")
        var sanitized = ipRegex.replace(message, "")
        // Remove full URLs
        val urlRegex = Regex("""https?://\S+""")
        sanitized = urlRegex.replace(sanitized, "")
        // Clean up common system error fragments
        sanitized = sanitized.replace("Failed to connect to", "No se pudo conectar al servidor")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return sanitized.ifBlank { "Error de conexión con el servidor" }
    }
}
