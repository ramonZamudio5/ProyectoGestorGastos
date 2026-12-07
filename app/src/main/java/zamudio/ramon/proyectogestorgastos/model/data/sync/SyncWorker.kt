package zamudio.ramon.proyectogestorgastos.model.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import zamudio.ramon.proyectogestorgastos.model.data.database.AppDatabase
import zamudio.ramon.proyectogestorgastos.model.data.local.SessionDataStore
import zamudio.ramon.proyectogestorgastos.model.data.remote.ApiClient
import zamudio.ramon.proyectogestorgastos.model.data.repository.ResultadoSync
import zamudio.ramon.proyectogestorgastos.model.data.repository.SyncRepository

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getInstance(applicationContext)
        val sessionDataStore = SessionDataStore(applicationContext)
        val apiClient = ApiClient(sessionDataStore)
        val repository = SyncRepository(
            context = applicationContext,
            syncApi = apiClient.syncApi,
            archivosApi = apiClient.archivosApi,
            sesion = sessionDataStore,
            gastoDao = database.gastoDao(),
            tarjetaPagoDao = database.tarjetaPagoDao(),
            limitePresupuestoDao = database.limitePresupuestoDao(),
            configuracionPresupuestoDao = database.configuracionPresupuestoDao()
        )

        return when (val resultado = repository.sincronizar()) {
            is ResultadoSync.Exito,
            ResultadoSync.SinSesion -> Result.success()
            is ResultadoSync.Fallo ->
                if (resultado.reintentable) Result.retry() else Result.failure()
        }
    }
}
