package zamudio.ramon.proyectogestorgastos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Tipo
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository

class GastosViewModel(private val repository: AppRepository) : ViewModel() {

    // Solo egresos: los ingresos no deben contar en totales ni gráficas de gastos
    val gastos: StateFlow<List<Gasto>> = repository.allGastos
        .map { lista -> lista.filter { !it.esIngreso } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalIngresos: StateFlow<Double> = repository.allGastos
        .map { lista -> lista.filter { it.esIngreso }.sumOf { it.cantidad } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    private val _gastoSeleccionado = MutableStateFlow<Gasto?>(null)
    val gastoSeleccionado: StateFlow<Gasto?> = _gastoSeleccionado.asStateFlow()

    fun registrarGasto(gasto: Gasto, idCategoriaPresupuesto: Int? = null) {
        viewModelScope.launch {
            repository.registrarGastoYActualizarPresupuesto(gasto, idCategoriaPresupuesto)
        }
    }

    fun actualizarGasto(gasto: Gasto) {
        viewModelScope.launch {
            repository.updateGasto(gasto)
        }
    }

    fun eliminarGasto(gasto: Gasto) {
        viewModelScope.launch {
            repository.deleteGasto(gasto)
        }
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