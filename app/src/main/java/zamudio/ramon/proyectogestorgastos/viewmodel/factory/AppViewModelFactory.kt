package zamudio.ramon.proyectogestorgastos.viewmodel.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import zamudio.ramon.proyectogestorgastos.model.data.local.SessionDataStore
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.viewmodel.GastosViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.GruposViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.PresupuestosViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.UsuariosViewModel

class AppViewModelFactory(
    private val repository: AppRepository,
    private val sesion: SessionDataStore
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(GastosViewModel::class.java) -> {
                GastosViewModel(repository) as T
            }
            modelClass.isAssignableFrom(PresupuestosViewModel::class.java) -> {
                PresupuestosViewModel(repository) as T
            }
            modelClass.isAssignableFrom(GruposViewModel::class.java) -> {
                GruposViewModel(repository) as T
            }
            modelClass.isAssignableFrom(UsuariosViewModel::class.java) -> {
                UsuariosViewModel(repository, sesion) as T
            }
            else -> throw IllegalArgumentException("Clase ViewModel desconocida: ${modelClass.name}")
        }
    }
}
