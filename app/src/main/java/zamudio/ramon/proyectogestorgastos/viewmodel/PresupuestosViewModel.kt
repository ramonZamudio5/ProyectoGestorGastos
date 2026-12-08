package zamudio.ramon.proyectogestorgastos.viewmodel

import zamudio.ramon.proyectogestorgastos.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository

@OptIn(ExperimentalCoroutinesApi::class)
class PresupuestosViewModel(private val repository: AppRepository) : ViewModel() {

    // Usuario con sesión: cada quien tiene su propio presupuesto
    private val _idUsuario = MutableStateFlow<Int?>(null)

    /** Se llama al iniciar sesión: crea el presupuesto del usuario si aún no lo tiene. */
    fun establecerUsuario(idUsuario: Int?) {
        _idUsuario.value = idUsuario
        if (idUsuario != null) {
            viewModelScope.launch { repository.prepararDatosDeUsuario(idUsuario) }
        }
    }

    val categorias: StateFlow<List<CategoriaPresupuesto>> = _idUsuario
        .flatMapLatest { id -> if (id != null) repository.getCategoriasDeUsuario(id) else flowOf(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /** Ingreso mensual, alerta y modo de asignación de la pantalla de Presupuesto. */
    val configuracion: StateFlow<ConfiguracionPresupuesto> = _idUsuario
        .flatMapLatest { id ->
            if (id != null) repository.configuracionPresupuesto(id) else flowOf(ConfiguracionPresupuesto())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConfiguracionPresupuesto())

    fun guardarConfiguracion(configuracion: ConfiguracionPresupuesto) {
        viewModelScope.launch {
            repository.guardarConfiguracionPresupuesto(configuracion)
        }
    }

    fun actualizarLimite(categoria: CategoriaPresupuesto, nuevoLimite: Double) {
        actualizarCategoria(categoria.copy(limite = nuevoLimite))
    }

    fun crearCategoria(nombre: String, limite: Double) {
        val idUsuario = _idUsuario.value ?: return
        crearCategoria(
            CategoriaPresupuesto(
                nombre = nombre.trim(),
                descripcion = "Categoría personalizada",
                icono = R.drawable.ic_circle_empty,
                limite = limite,
                gastado = 0.0,
                colorHex = 0xFF78909CL,
                colorClaroHex = 0xFFECEFF1L,
                idUsuario = idUsuario
            )
        )
    }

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