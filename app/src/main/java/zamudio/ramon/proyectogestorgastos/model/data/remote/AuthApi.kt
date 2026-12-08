package zamudio.ramon.proyectogestorgastos.model.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.LoginRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.RegistroRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.AuthResponse

interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("api/auth/registro")
    suspend fun registrar(@Body body: RegistroRequest): Response<AuthResponse>
}
