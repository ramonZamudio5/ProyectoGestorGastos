package zamudio.ramon.proyectogestorgastos.model.data.remote

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import zamudio.ramon.proyectogestorgastos.model.data.local.SessionDataStore
import java.util.concurrent.TimeUnit
import zamudio.ramon.proyectogestorgastos.BuildConfig

class ApiClient(private val sesion: SessionDataStore){
    companion object{
        const val BASE_URL = BuildConfig.API_BASE_URL

        val json = Json { ignoreUnknownKeys = true}


    }
    private val tokenInterceptor = Interceptor { chain ->
        val token = runBlocking { sesion.obtenerTokenActual() }
        val request = if (token != null) {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        chain.proceed(request)
    }
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(tokenInterceptor)
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttp)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val usuariosApi: UsuariosApi = retrofit.create(UsuariosApi::class.java)
    val gruposApi: GruposApi = retrofit.create(GruposApi::class.java)
    val syncApi: SyncApi = retrofit.create(SyncApi::class.java)
    val archivosApi: ArchivosApi = retrofit.create(ArchivosApi::class.java)

}
