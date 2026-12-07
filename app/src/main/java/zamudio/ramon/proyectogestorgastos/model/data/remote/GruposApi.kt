package zamudio.ramon.proyectogestorgastos.model.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.GastoDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.CrearGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.ActualizarGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.AgregarMiembroRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.GastoGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.RegistrarLiquidacionRequest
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

    @PUT("api/grupos/{grupoId}")
    suspend fun actualizar(
        @Path("grupoId") grupoId: String,
        @Body body: ActualizarGrupoRequest
    ): Response<GrupoResponse>

    @DELETE("api/grupos/{grupoId}")
    suspend fun eliminar(@Path("grupoId") grupoId: String): Response<Unit>

    @POST("api/grupos/{grupoId}/miembros")
    suspend fun agregarMiembro(
        @Path("grupoId") grupoId: String,
        @Body body: AgregarMiembroRequest
    ): Response<zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.MiembroResponse>

    @DELETE("api/grupos/{grupoId}/miembros/{miembroId}")
    suspend fun eliminarMiembro(
        @Path("grupoId") grupoId: String,
        @Path("miembroId") miembroId: String
    ): Response<Unit>

    @POST("api/grupos/{grupoId}/gastos")
    suspend fun registrarGasto(
        @Path("grupoId") grupoId: String,
        @Body body: GastoGrupoRequest
    ): Response<GastoDto>

    @POST("api/grupos/{grupoId}/liquidaciones")
    suspend fun registrarLiquidacion(
        @Path("grupoId") grupoId: String,
        @Body body: RegistrarLiquidacionRequest
    ): Response<zamudio.ramon.proyectogestorgastos.model.data.remote.dto.LiquidacionDto>
}
