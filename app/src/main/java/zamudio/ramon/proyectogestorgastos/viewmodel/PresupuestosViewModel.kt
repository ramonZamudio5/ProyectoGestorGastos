package zamudio.ramon.proyectogestorgastos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.model.data.sync.SyncWorkScheduler
import zamudio.ramon.proyectogestorgastos.model.domain.CategoriaPresupuestoUsuario

data class PresupuestoUiState(
    val categorias: List<CategoriaPresupuestoUsuario> = emptyList(),
    val configuracion: ConfiguracionPresupuesto = ConfiguracionPresupuesto(usuarioUuid = ""),
    val gastosObligados: Double = 0.0,
    val disponibleMensual: Double = 0.0,
    val categoriasEnAlerta: List<CategoriaPresupuestoUsuario> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class PresupuestosViewModel(
    private val repository: AppRepository,
    private val syncWorkScheduler: SyncWorkScheduler
) : ViewModel() {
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

    val pantallaPresupuesto: StateFlow<PresupuestoUiState> = combine(categorias, configuracion) { categorias, configuracion ->
        val asignado = categorias.sumOf { it.limite }
        val alertas = if (configuracion.alertaActiva) {
            categorias.filter {
                it.limite > 0.0 && it.gastado / it.limite * 100.0 >= configuracion.porcentajeAlerta
            }
        } else {
            emptyList()
        }
        PresupuestoUiState(
            categorias = categorias,
            configuracion = configuracion,
            gastosObligados = asignado,
            disponibleMensual = (configuracion.ingresoMensual - asignado).coerceAtLeast(0.0),
            categoriasEnAlerta = alertas
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PresupuestoUiState())

    fun guardarConfiguracion(configuracion: ConfiguracionPresupuesto) {
        val uuid = _usuarioUuid.value
        val configFinal = configuracion.copy(
            usuarioUuid = if (configuracion.usuarioUuid.isBlank() && uuid.isNotBlank()) uuid else configuracion.usuarioUuid,
            porcentajeAlerta = if (configuracion.porcentajeAlerta < 1) 80 else configuracion.porcentajeAlerta.coerceIn(1, 100)
        )
        viewModelScope.launch {
            repository.guardarConfiguracionPresupuesto(configFinal)
            syncWorkScheduler.programarSincronizacion()
        }
    }

    fun actualizarLimite(categoria: CategoriaPresupuesto, nuevoLimite: Double) {
        val uuid = _usuarioUuid.value.takeIf { it.isNotBlank() } ?: return
        viewModelScope.launch {
            repository.actualizarLimiteCategoria(uuid, categoria, nuevoLimite)
            syncWorkScheduler.programarSincronizacion()
        }
    }
}
