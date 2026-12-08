package zamudio.ramon.proyectogestorgastos.model.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class SyncWorkScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun programarSincronizacion() {
        val solicitud = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                REINTENTO_INICIAL_SEGUNDOS,
                TimeUnit.SECONDS
            )
            .addTag(ETIQUETA_SINCRONIZACION)
            .build()

        workManager.enqueueUniqueWork(
            NOMBRE_TRABAJO_SINCRONIZACION,
            ExistingWorkPolicy.REPLACE,
            solicitud
        )
    }

    private companion object {
        const val REINTENTO_INICIAL_SEGUNDOS = 30L
        const val NOMBRE_TRABAJO_SINCRONIZACION = "sincronizacion_pendiente"
        const val ETIQUETA_SINCRONIZACION = "sincronizacion"
    }
}
