package zamudio.ramon.proyectogestorgastos.model.data.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import retrofit2.Response
import zamudio.ramon.proyectogestorgastos.model.data.remote.ApiClient
import zamudio.ramon.proyectogestorgastos.model.data.remote.AuthApi
import zamudio.ramon.proyectogestorgastos.model.data.remote.UsuariosApi
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.CompletarPerfilRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.ErrorResponse
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.PerfilResponse
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.CancellationException

class ErrorCreacionCuentaFirebase(cause: Throwable) : Exception(cause)

class AuthRepository(
    private val api: AuthApi,
    private val usuariosApi: UsuariosApi,
    private val firebase: FirebaseAuth = FirebaseAuth.getInstance()
) {

    suspend fun login(correo: String, password: String): PerfilResponse{
        firebase.signInWithEmailAndPassword(correo.trim(), password).await()
        return obtenerPerfil()
    }


    suspend fun registrar(correo: String, password: String, datos: CompletarPerfilRequest): PerfilResponse {
        try {
            firebase.createUserWithEmailAndPassword(correo.trim(), password).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw ErrorCreacionCuentaFirebase(e)
        }
        return completarPerfilPendiente(datos)
    }
    suspend fun completarPerfilPendiente(
        datos: CompletarPerfilRequest
    ): PerfilResponse {
        val respuesta = api.completarPerfil(datos)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        return obtenerPerfil()
    }

    private suspend fun obtenerPerfil(): PerfilResponse {
        val respuesta = usuariosApi.obtenerPerfil()
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        return respuesta.body() ?: error("La API devolvió un perfil vacío")
    }
}