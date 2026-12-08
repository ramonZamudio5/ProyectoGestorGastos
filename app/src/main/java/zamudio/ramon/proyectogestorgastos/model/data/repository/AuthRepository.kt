package zamudio.ramon.proyectogestorgastos.model.data.repository

import kotlinx.serialization.SerializationException
import retrofit2.Response
import zamudio.ramon.proyectogestorgastos.model.data.remote.ApiClient
import zamudio.ramon.proyectogestorgastos.model.data.remote.AuthApi
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.LoginRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.RegistroRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.AuthResponse
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.ErrorResponse
import java.io.IOException
import java.time.LocalDate

class AuthRepository(private val api: AuthApi) {

    private suspend fun llamar(peticion: suspend () -> Response<AuthResponse>): Result<AuthResponse> =
        try {
            val r = peticion()
            val body = r.body()
            if (r.isSuccessful && body != null) Result.success(body)
            else Result.failure(Exception(mensajeDeError(r)))
        } catch (e: IOException) {
            Result.failure(Exception("No se pudo conectar con el servidor."))
        } catch (e: SerializationException) {
            Result.failure(Exception("El servidor respondio algo inesperado."))
        }

    suspend fun login(correo: String, password: String): Result<AuthResponse> =
        llamar { api.login(LoginRequest(correo, password)) }

    suspend fun registrar(
        nombre: String,
        apellidoPaterno: String,
        apellidoMaterno: String?,
        correo: String,
        password: String,
        fechaNacimiento: LocalDate,
        genero: String
    ): Result<AuthResponse> = llamar {
        api.registrar(
            RegistroRequest(
                nombre = nombre,
                apellidoPaterno = apellidoPaterno,
                apellidoMaterno = apellidoMaterno,
                correo = correo,
                password = password,
                fechaNacimiento = fechaNacimiento.toString(),
                genero = genero
            )
        )
    }



    private fun mensajeDeError(r: Response<*>): String {
        val errorBodyStr = runCatching { r.errorBody()?.string() }.getOrNull()
        if (!errorBodyStr.isNullOrBlank()) {
            val parsed = runCatching { ApiClient.json.decodeFromString(ErrorResponse.serializer(), errorBodyStr) }.getOrNull()
            val msg = parsed?.mensaje ?: parsed?.error
            if (!msg.isNullOrBlank()) return msg
        }
        return "Error del servidor (${r.code()})."
    }
}