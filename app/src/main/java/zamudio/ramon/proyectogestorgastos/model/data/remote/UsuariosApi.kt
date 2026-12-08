package zamudio.ramon.proyectogestorgastos.model.data.remote

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.POST
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.ActualizarPerfilRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.CambiarPasswordRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.ArchivoResponse
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.PerfilResponse

interface UsuariosApi {
    @GET("api/usuarios/perfil")
    suspend fun obtenerPerfil(): Response<PerfilResponse>

    @PUT("api/usuarios/perfil")
    suspend fun actualizarPerfil(@Body request: ActualizarPerfilRequest): Response<PerfilResponse>

    @PUT("api/usuarios/password")
    suspend fun cambiarPassword(@Body request: CambiarPasswordRequest): Response<Unit>

    @Multipart
    @POST("api/archivos/perfil")
    suspend fun subirFotoPerfil(@Part archivo: MultipartBody.Part): Response<ArchivoResponse>

    @DELETE("api/archivos/perfil")
    suspend fun eliminarFotoPerfil(): Response<Unit>
}
