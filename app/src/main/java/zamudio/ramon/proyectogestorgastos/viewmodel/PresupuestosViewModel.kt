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
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.domain.CategoriaPresupuestoUsuario
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository

@OptIn(ExperimentalCoroutinesApi::class)
class PresupuestosViewModel(private val repository: AppRepository) : ViewModel() {
    private val _idUsuario = MutableStateFlow<Int?>(null)

    fun establecerUsuario(idUsuario: Int?) {
        _idUsuario.value = idUsuario
        if (idUsuario != null) viewModelScope.launch { repository.prepararDatosDeUsuario(idUsuario) }
    }

    val categorias: StateFlow<List<CategoriaPresupuestoUsuario>> = _idUsuario
        .flatMapLatest { id -> if (id != null) repository.getCategoriasDeUsuario(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val configuracion: StateFlow<ConfiguracionPresupuesto> = _idUsuario
        .flatMapLatest { id -> if (id != null) repository.configuracionPresupuesto(id) else flowOf(ConfiguracionPresupuesto()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConfiguracionPresupuesto())

    fun guardarConfiguracion(configuracion: ConfiguracionPresupuesto) {
        viewModelScope.launch { repository.guardarConfiguracionPresupuesto(configuracion) }
    }

    fun actualizarLimite(categoria: CategoriaPresupuesto, nuevoLimite: Double) {
        val id = _idUsuario.value ?: return
        viewModelScope.launch { repository.actualizarLimiteCategoria(id, categoria, nuevoLimite) }
    }
}
