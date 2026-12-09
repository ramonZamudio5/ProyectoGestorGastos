package zamudio.ramon.proyectogestorgastos.viewmodel.factory

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import zamudio.ramon.proyectogestorgastos.model.data.local.SessionDataStore
import zamudio.ramon.proyectogestorgastos.model.data.local.BiometricCredentialCipher
import zamudio.ramon.proyectogestorgastos.model.data.remote.ApiClient
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.AuthRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.SyncRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.GruposRemoteRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.UsuariosRemoteRepository
import zamudio.ramon.proyectogestorgastos.model.data.sync.SyncWorkScheduler
import zamudio.ramon.proyectogestorgastos.model.data.database.AppDatabase
import zamudio.ramon.proyectogestorgastos.viewmodel.GastosViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.GruposViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.PresupuestosViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.UsuariosViewModel

class AppViewModelFactory(
    private val context: Context,
    private val database: AppDatabase,
    private val repository: AppRepository,
    private val sesion: SessionDataStore,
    private val syncWorkScheduler: SyncWorkScheduler
) : ViewModelProvider.Factory {

    // Un solo cliente HTTP para toda la app
    private val apiClient by lazy { ApiClient(sesion) }

    private val syncRepository by lazy {
        SyncRepository(
            context = context.applicationContext,
            syncApi = apiClient.syncApi,
            archivosApi = apiClient.archivosApi,
            sesion = sesion,
            gastoDao = database.gastoDao(),
            tarjetaPagoDao = database.tarjetaPagoDao(),
            limitePresupuestoDao = database.limitePresupuestoDao(),
            configuracionPresupuestoDao = database.configuracionPresupuestoDao()
        )
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(GastosViewModel::class.java) -> {
                GastosViewModel(repository, syncRepository, syncWorkScheduler) as T
            }
            modelClass.isAssignableFrom(PresupuestosViewModel::class.java) -> {
                PresupuestosViewModel(repository, syncWorkScheduler) as T
            }
            modelClass.isAssignableFrom(GruposViewModel::class.java) -> {
                GruposViewModel(repository, GruposRemoteRepository(apiClient.gruposApi)) as T
            }
            modelClass.isAssignableFrom(UsuariosViewModel::class.java) -> {
                UsuariosViewModel(
                    repository,
                    sesion,
                    AuthRepository(apiClient.authApi, apiClient.usuariosApi),
                    UsuariosRemoteRepository(context.applicationContext, apiClient.usuariosApi, apiClient.archivosApi),
                    syncRepository,
                    syncWorkScheduler,
                    BiometricCredentialCipher()
                ) as T
            }
            else -> throw IllegalArgumentException("Clase ViewModel desconocida: ${modelClass.name}")
        }
    }
}
