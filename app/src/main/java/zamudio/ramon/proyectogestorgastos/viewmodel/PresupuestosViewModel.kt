package zamudio.ramon.proyectogestorgastos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository

class PresupuestosViewModel(private val repository: AppRepository) : ViewModel() {

    val categorias: StateFlow<List<CategoriaPresupuesto>> = repository.allCategorias
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun crearCategoria(categoria: CategoriaPresupuesto) {
        viewModelScope.launch {
            repository.insertCategoria(categoria)
        }
    }

    fun actualizarCategoria(categoria: CategoriaPresupuesto) {
        viewModelScope.launch {
            repository.updateCategoria(categoria)
        }
    }

    fun eliminarCategoria(categoria: CategoriaPresupuesto) {
        viewModelScope.launch {
            repository.deleteCategoria(categoria)
        }
    }

    fun sumarGastoACategoria(idCategoria: Int, monto: Double) {
        viewModelScope.launch {
            repository.sumarGastoACategoria(idCategoria, monto)
        }
    }
}