package zamudio.ramon.proyectogestorgastos.model.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.GastoDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.CrearGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.GastoGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.UnirseGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.GrupoDetalleResponse
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.GrupoResponse

interface GruposApi {

    @POST("api/grupos")
    suspend fun crear(@Body body: CrearGrupoRequest): Response<GrupoResponse>

    @POST("api/grupos/unirse")
    suspend fun unirse(@Body body: UnirseGrupoRequest): Response<GrupoResponse>

    @GET("api/grupos")
    suspend fun misGrupos(): Response<List<GrupoResponse>>

    @GET("api/grupos/{grupoId}")
    suspend fun detalle(@Path("grupoId") grupoId: String): Response<GrupoDetalleResponse>

    @POST("api/grupos/{grupoId}/gastos")
    suspend fun registrarGasto(
        @Path("grupoId") grupoId: String,
        @Body body: GastoGrupoRequest
    ): Response<GastoDto>
}
