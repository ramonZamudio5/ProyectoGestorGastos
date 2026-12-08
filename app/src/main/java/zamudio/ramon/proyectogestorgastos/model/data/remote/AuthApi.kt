package zamudio.ramon.proyectogestorgastos.model.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.CompletarPerfilRequest

interface AuthApi {
    @POST("api/auth/perfil")
    suspend fun completarPerfil(@Body datos: CompletarPerfilRequest): Response<Unit>
}
