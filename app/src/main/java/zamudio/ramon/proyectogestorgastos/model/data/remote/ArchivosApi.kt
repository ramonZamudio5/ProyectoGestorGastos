package zamudio.ramon.proyectogestorgastos.model.data.remote

import okhttp3.MultipartBody
import retrofit2.Response
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Streaming
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.ArchivoResponse

interface ArchivosApi {
    @Multipart
    @POST("api/archivos/comprobantes/{gastoId}")
    suspend fun subirComprobante(
        @Path("gastoId") gastoId: String,
        @Part archivo: MultipartBody.Part
    ): Response<ArchivoResponse>

    @Streaming
    @GET("api/archivos/comprobantes/{gastoId}/{versionId}")
    suspend fun obtenerComprobante(
        @Path("gastoId") gastoId: String,
        @Path("versionId") versionId: String
    ): Response<ResponseBody>

    @Streaming
    @GET("api/archivos/perfil/{versionId}")
    suspend fun obtenerFotoPerfil(
        @Path("versionId") versionId: String
    ): Response<ResponseBody>
}
