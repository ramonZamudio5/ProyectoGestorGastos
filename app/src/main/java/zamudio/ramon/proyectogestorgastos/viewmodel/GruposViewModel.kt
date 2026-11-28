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
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GrupoCompleto
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository

@OptIn(ExperimentalCoroutinesApi::class)
class GruposViewModel(private val repository: AppRepository) : ViewModel() {

    val gruposCompletos: StateFlow<List<GrupoCompleto>> = repository.allGruposCompletos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val tiposGrupo: StateFlow<List<TipoGrupo>> = repository.allTiposGrupo
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _idGrupoActual = MutableStateFlow<Int?>(null)

    val grupoDetalleActual: StateFlow<GrupoCompleto?> = _idGrupoActual
        .flatMapLatest { id ->
            if (id != null) repository.getGrupoCompletoById(id) else flowOf(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun seleccionarGrupo(idGrupo: Int) {
        _idGrupoActual.value = idGrupo
    }

    fun crearGrupo(grupo: Grupo, idsMiembrosIniciales: List<Int> = emptyList()) {
        viewModelScope.launch {
            repository.crearGrupoConMiembros(grupo, idsMiembrosIniciales)
        }
    }

    fun actualizarGrupo(grupo: Grupo) {
        viewModelScope.launch {
            repository.updateGrupo(grupo)
        }
    }

    fun eliminarGrupo(grupo: Grupo) {
        viewModelScope.launch {
            repository.deleteGrupo(grupo)
        }
    }

    fun agregarMiembro(idGrupo: Int, idUsuario: Int) {
        viewModelScope.launch {
            repository.agregarMiembroAGrupo(idGrupo, idUsuario)
        }
    }

    fun eliminarMiembro(idGrupo: Int, idUsuario: Int) {
        viewModelScope.launch {
            repository.eliminarMiembroDeGrupo(idGrupo, idUsuario)
        }
    }

    fun registrarDeuda(deuda: DeudaGrupo) {
        viewModelScope.launch {
            repository.insertDeuda(deuda)
        }
    }

    fun actualizarMontoDeuda(idDeuda: Int, nuevoMonto: Double) {
        viewModelScope.launch {
            repository.actualizarMontoDeuda(idDeuda, nuevoMonto)
        }
    }

    fun eliminarDeuda(deuda: DeudaGrupo) {
        viewModelScope.launch {
            repository.deleteDeuda(deuda)
        }
    }

    fun guardarTiposGrupo(tipos: List<TipoGrupo>) {
        viewModelScope.launch {
            repository.insertAllTiposGrupo(tipos)
        }
    }
}