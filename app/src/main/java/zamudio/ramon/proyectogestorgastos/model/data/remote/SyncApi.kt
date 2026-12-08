package zamudio.ramon.proyectogestorgastos.model.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.SyncRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.SyncResponse

interface SyncApi {

    @POST("api/sync")
    suspend fun empujar(@Body body: SyncRequest): Response<SyncResponse>

    @GET("api/sync")
    suspend fun traer(@Query("desde") desde: Long? = null): Response<SyncResponse>
}
