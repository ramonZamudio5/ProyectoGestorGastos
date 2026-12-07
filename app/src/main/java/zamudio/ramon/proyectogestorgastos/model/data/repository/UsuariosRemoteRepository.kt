package zamudio.ramon.proyectogestorgastos.model.data.repository

import android.content.Context
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import zamudio.ramon.proyectogestorgastos.model.data.local.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.model.data.remote.ApiClient
import zamudio.ramon.proyectogestorgastos.model.data.remote.ArchivosApi
import zamudio.ramon.proyectogestorgastos.model.data.remote.UsuariosApi
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.ErrorResponse
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.PerfilResponse
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.ActualizarPerfilRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.CambiarPasswordRequest
import java.io.IOException

class UsuariosRemoteRepository(
    private val context: Context,
    private val usuariosApi: UsuariosApi,
    private val archivosApi: ArchivosApi
) {
    suspend fun obtenerPerfil(): Result<PerfilResponse> = try {
        val respuesta = usuariosApi.obtenerPerfil()
        val cuerpo = respuesta.body()
        if (respuesta.isSuccessful && cuerpo != null) Result.success(cuerpo)
        else Result.failure(Exception(mensajeError(respuesta.code(), respuesta.errorBody()?.string())))
    } catch (e: IOException) {
        Result.failure(Exception("No se pudo conectar con el servidor."))
    } catch (e: SerializationException) {
        Result.failure(Exception("El servidor respondió algo inesperado."))
    }

    suspend fun actualizarPerfil(request: ActualizarPerfilRequest): Result<PerfilResponse> = try {
        val respuesta = usuariosApi.actualizarPerfil(request)
        val cuerpo = respuesta.body()
        if (respuesta.isSuccessful && cuerpo != null) Result.success(cuerpo)
        else Result.failure(Exception(mensajeError(respuesta.code(), respuesta.errorBody()?.string())))
    } catch (e: IOException) {
        Result.failure(Exception("No se pudo conectar con el servidor."))
    } catch (e: SerializationException) {
        Result.failure(Exception("El servidor respondió algo inesperado."))
    }

    suspend fun cambiarPassword(actual: String, nueva: String): Result<Unit> = try {
        val respuesta = usuariosApi.cambiarPassword(CambiarPasswordRequest(actual, nueva))
        if (respuesta.isSuccessful) Result.success(Unit)
        else Result.failure(Exception(mensajeError(respuesta.code(), respuesta.errorBody()?.string())))
    } catch (e: IOException) {
        Result.failure(Exception("No se pudo conectar con el servidor."))
    } catch (e: SerializationException) {
        Result.failure(Exception("El servidor respondió algo inesperado."))
    }

    suspend fun subirFotoPerfil(rutaLocal: String): Result<String> {
        return try {
            val archivo = ImagenesLocales.obtenerArchivoParaSubir(rutaLocal)
                ?: return Result.failure(Exception("No se encontró la foto seleccionada."))
            val parte = MultipartBody.Part.createFormData(
                "archivo",
                archivo.name,
                archivo.asRequestBody("image/jpeg".toMediaType())
            )
            val respuesta = usuariosApi.subirFotoPerfil(parte)
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo != null) Result.success(rutaLocal)
            else Result.failure(Exception(mensajeError(respuesta.code(), respuesta.errorBody()?.string())))
        } catch (e: IOException) {
            Result.failure(Exception("No se pudo conectar con el servidor."))
        } catch (e: SerializationException) {
            Result.failure(Exception("El servidor respondió algo inesperado."))
        }
    }

    suspend fun descargarFotoPerfil(url: String?): Result<String?> {
        if (url.isNullOrBlank()) return Result.success(null)
        val versionId = url.substringAfterLast('/').takeIf { it.matches(Regex("[a-f0-9]{64}")) }
            ?: return Result.failure(Exception("La ruta de la foto de perfil no es válida."))
        return try {
            val respuesta = archivosApi.obtenerFotoPerfil(versionId)
            val cuerpo = respuesta.body()
            if (!respuesta.isSuccessful || cuerpo == null) {
                return Result.failure(Exception(mensajeError(respuesta.code(), respuesta.errorBody()?.string())))
            }
            val ruta = ImagenesLocales.guardarDesdeBytes(context, cuerpo.bytes())
                ?: return Result.failure(Exception("No se pudo guardar la foto recibida."))
            Result.success(ruta)
        } catch (e: IOException) {
            Result.failure(Exception("No se pudo descargar la foto de perfil."))
        }
    }

    suspend fun eliminarFotoPerfil(): Result<Unit> = try {
        val respuesta = usuariosApi.eliminarFotoPerfil()
        if (respuesta.isSuccessful) Result.success(Unit)
        else Result.failure(Exception(mensajeError(respuesta.code(), respuesta.errorBody()?.string())))
    } catch (e: IOException) {
        Result.failure(Exception("No se pudo conectar con el servidor."))
    } catch (e: SerializationException) {
        Result.failure(Exception("El servidor respondió algo inesperado."))
    }

    private fun mensajeError(codigo: Int, contenido: String?): String {
        val mensajeApi = runCatching {
            contenido?.let { ApiClient.json.decodeFromString(ErrorResponse.serializer(), it).mensaje }
        }.getOrNull()
        return mensajeApi ?: "Error del servidor ($codigo)."
    }
}
