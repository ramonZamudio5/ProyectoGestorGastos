package zamudio.ramon.proyectogestorgastos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.model.domain.CategoriaPresupuestoUsuario

@OptIn(ExperimentalCoroutinesApi::class)
class PresupuestosViewModel(private val repository: AppRepository) : ViewModel() {
    private val _usuarioUuid = MutableStateFlow("")

    fun establecerUsuario(usuarioUuid: String) {
        _usuarioUuid.value = usuarioUuid
        if (usuarioUuid.isNotBlank()) {
            viewModelScope.launch { repository.prepararDatosDeUsuario(usuarioUuid) }
        }
    }

    val categorias: StateFlow<List<CategoriaPresupuestoUsuario>> = _usuarioUuid
        .flatMapLatest { uuid ->
            if (uuid.isNotBlank()) repository.getCategoriasDeUsuario(uuid)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val configuracion: StateFlow<ConfiguracionPresupuesto> = _usuarioUuid
        .flatMapLatest { uuid ->
            if (uuid.isNotBlank()) repository.configuracionPresupuesto(uuid)
            else flowOf(ConfiguracionPresupuesto(usuarioUuid = ""))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConfiguracionPresupuesto(usuarioUuid = ""))

    fun guardarConfiguracion(configuracion: ConfiguracionPresupuesto) {
        val uuid = _usuarioUuid.value
        val configFinal = if (configuracion.usuarioUuid.isBlank() && uuid.isNotBlank()) {
            configuracion.copy(usuarioUuid = uuid)
        } else {
            configuracion
        }
        viewModelScope.launch { repository.guardarConfiguracionPresupuesto(configFinal) }
    }

    fun actualizarLimite(categoria: CategoriaPresupuesto, nuevoLimite: Double) {
        val uuid = _usuarioUuid.value.takeIf { it.isNotBlank() } ?: return
        viewModelScope.launch { repository.actualizarLimiteCategoria(uuid, categoria, nuevoLimite) }
    }
}
