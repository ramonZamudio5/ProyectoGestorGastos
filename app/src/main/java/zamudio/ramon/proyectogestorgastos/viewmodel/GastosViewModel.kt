package zamudio.ramon.proyectogestorgastos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Tipo
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository

@OptIn(ExperimentalCoroutinesApi::class)
class GastosViewModel(private val repository: AppRepository) : ViewModel() {

    // Usuario con sesión: cada quien ve solo sus propios movimientos
    private val _idUsuario = MutableStateFlow<Int?>(null)

    fun establecerUsuario(idUsuario: Int?) {
        _idUsuario.value = idUsuario
    }

    // Gastos e ingresos personales del usuario (los de grupo se ven dentro de su grupo)
    private val movimientosPorUsuario = _idUsuario.flatMapLatest { id ->
        if (id != null) repository.getMovimientosDeUsuario(id) else flowOf(emptyList())
    }

    /** Todos los movimientos personales, incluidos gastos e ingresos, para el historial. */
    val movimientos: StateFlow<List<Gasto>> = movimientosPorUsuario
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Solo egresos: los ingresos no deben contar en totales ni gráficas de gastos
    val gastos: StateFlow<List<Gasto>> = movimientos
        .map { lista -> lista.filter { !it.esIngreso } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalIngresos: StateFlow<Double> = movimientos
        .map { lista -> lista.filter { it.esIngreso }.sumOf { it.cantidad } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    private val _gastoSeleccionado = MutableStateFlow<Gasto?>(null)
    val gastoSeleccionado: StateFlow<Gasto?> = _gastoSeleccionado.asStateFlow()

    /** Gasto o ingreso personal; si es gasto se suma a su categoría del presupuesto. */
    fun registrarMovimiento(gasto: Gasto, nombreCategoria: String) {
        val idUsuario = _idUsuario.value ?: return
        viewModelScope.launch {
            repository.registrarMovimientoPersonal(gasto, nombreCategoria, idUsuario)
        }
    }

    fun registrarGasto(gasto: Gasto, idCategoriaPresupuesto: Int? = null) {
        viewModelScope.launch {
            repository.registrarGastoYActualizarPresupuesto(gasto, idCategoriaPresupuesto)
        }
    }

    fun actualizarGasto(gasto: Gasto) {
        viewModelScope.launch {
            repository.editarMovimientoPersonal(gasto)
        }
    }

    fun eliminarGasto(gasto: Gasto) {
        viewModelScope.launch {
            repository.eliminarMovimientoPersonal(gasto)
        }
    }

    fun seleccionarGasto(gasto: Gasto) {
        _gastoSeleccionado.value = gasto
    }

    fun cargarGastoPorId(id: Int) {
        viewModelScope.launch {
            _gastoSeleccionado.value = repository.getGastoById(id)
        }
    }

    fun getGastosPorTipo(tipo: Tipo): StateFlow<List<Gasto>> {
        return repository.getGastosByTipo(tipo)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun getGastosPorTarjeta(idTarjeta: Int): StateFlow<List<Gasto>> {
        return repository.getGastosByTarjeta(idTarjeta)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }
}
