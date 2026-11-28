package zamudio.ramon.proyectogestorgastos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Usuario
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository

class UsuariosViewModel(private val repository: AppRepository) : ViewModel() {

    val usuarios: StateFlow<List<Usuario>> = repository.allUsuarios
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val tarjetas: StateFlow<List<TarjetaPago>> = repository.allTarjetas
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun guardarUsuario(usuario: Usuario) {
        viewModelScope.launch {
            repository.insertUsuario(usuario)
        }
    }

    fun actualizarUsuario(usuario: Usuario) {
        viewModelScope.launch {
            repository.updateUsuario(usuario)
        }
    }

    fun eliminarUsuario(usuario: Usuario) {
        viewModelScope.launch {
            repository.deleteUsuario(usuario)
        }
    }

    fun guardarTarjeta(tarjeta: TarjetaPago) {
        viewModelScope.launch {
            repository.insertTarjeta(tarjeta)
        }
    }

    fun actualizarTarjeta(tarjeta: TarjetaPago) {
        viewModelScope.launch {
            repository.updateTarjeta(tarjeta)
        }
    }

    fun eliminarTarjeta(tarjeta: TarjetaPago) {
        viewModelScope.launch {
            repository.deleteTarjeta(tarjeta)
        }
    }
}