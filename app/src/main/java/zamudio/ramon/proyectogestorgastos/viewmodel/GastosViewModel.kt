package zamudio.ramon.proyectogestorgastos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GastoDetalle
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.ResultadoSync
import zamudio.ramon.proyectogestorgastos.model.data.repository.SyncRepository
import zamudio.ramon.proyectogestorgastos.model.data.sync.SyncWorkScheduler
import zamudio.ramon.proyectogestorgastos.model.domain.buscarGastos
import zamudio.ramon.proyectogestorgastos.model.domain.filtrarGastos

data class PrincipalUiState(
    val ultimosGastos: List<Gasto> = emptyList(),
    val totalIngresos: Double = 0.0,
    val totalGastos: Double = 0.0,
    val balanceTotal: Double = 0.0,
    val distribucion: List<CategoriaGastoUiState> = emptyList(),
    val categoriasDisponibles: List<CategoriaPresupuesto> = emptyList()
)

data class CategoriaGastoUiState(
    val categoria: CategoriaPresupuesto,
    val total: Double = 0.0,
    val porcentajeDelTotal: Double = 0.0,
    val limite: Double = 0.0,
    val porcentajeDelLimite: Float = 0f,
    val excedeLimite: Boolean = false
)

data class HistorialUiState(
    val movimientos: List<Gasto> = emptyList(),
    val movimientosFiltrados: List<Gasto> = emptyList(),
    val textoBusqueda: String = "",
    val filtro: String = "todo",
    val categoriasDisponibles: List<CategoriaPresupuesto> = emptyList()
)

data class GraficosUiState(
    val gastos: List<Gasto> = emptyList(),
    val gastosFiltrados: List<Gasto> = emptyList(),
    val filtro: String = "todo",
    val totalGastos: Double = 0.0,
    val presupuestoAsignado: Double = 0.0,
    val promedioDiario: Double = 0.0,
    val categorias: List<CategoriaGastoUiState> = emptyList(),
    val categoriasVsPresupuesto: List<CategoriaGastoUiState> = emptyList(),
    val categoriasDisponibles: List<CategoriaPresupuesto> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class GastosViewModel(
    private val repository: AppRepository,
    private val syncRepository: SyncRepository,
    private val syncWorkScheduler: SyncWorkScheduler
) : ViewModel() {

    private val _usuarioUuid = MutableStateFlow("")
    private val _filtroHistorial = MutableStateFlow("todo")
    private val _busquedaHistorial = MutableStateFlow("")
    private val _filtroGraficos = MutableStateFlow("todo")
    private val _mensajeSync = MutableStateFlow<String?>(null)
    val mensajeSync: StateFlow<String?> = _mensajeSync.asStateFlow()

    private val categoriasPresupuesto = _usuarioUuid.flatMapLatest { uuid ->
        if (uuid.isBlank()) flowOf(emptyList()) else repository.getCategoriasDeUsuario(uuid)
    }

    fun establecerUsuario(usuarioUuid: String) {
        _usuarioUuid.value = usuarioUuid
        if (usuarioUuid.isNotBlank()) {
            syncWorkScheduler.programarSincronizacion()
        }
    }

    val movimientosDetalle: StateFlow<List<GastoDetalle>> = _usuarioUuid
        .flatMapLatest { uuid ->
            if (uuid.isNotBlank()) repository.getMovimientosDetalleDeUsuario(uuid)
            else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val movimientos = movimientosDetalle.map { detalles -> detalles.map { it.gasto } }

    val gastos: StateFlow<List<Gasto>> = movimientos
        .map { lista -> lista.filter { !it.esIngreso } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalIngresos: StateFlow<Double> = movimientos
        .map { lista ->
            val hoy = java.time.LocalDate.now()
            lista.filter { it.esIngreso && it.fecha.year == hoy.year && it.fecha.month == hoy.month }
                .sumOf { it.cantidad }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    val pantallaPrincipal: StateFlow<PrincipalUiState> = combine(gastos, totalIngresos, categoriasPresupuesto, movimientosDetalle) { movimientos, ingresos, categorias, detalles ->
        val hoy = java.time.LocalDate.now()
        val movimientosDelMes = movimientos.filter { it.fecha.year == hoy.year && it.fecha.month == hoy.month }
        val gastosDelMes = movimientosDelMes.filterNot { it.esIngreso }
        val totalGastos = gastosDelMes.sumOf { it.cantidad }
        PrincipalUiState(
            ultimosGastos = movimientos.filterNot { it.esIngreso }.sortedByDescending { it.fecha }.take(3),
            totalIngresos = ingresos,
            totalGastos = totalGastos,
            balanceTotal = calcularBalanceTotal(detalles.map { it.gasto }),
            distribucion = crearEstadisticasCategoria(gastosDelMes, categorias),
            categoriasDisponibles = movimientos.map { it.categoriaPresupuesto }.distinct()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PrincipalUiState())

    val pantallaHistorial: StateFlow<HistorialUiState> = combine(
        movimientos,
        _filtroHistorial,
        _busquedaHistorial
    ) { movimientos, filtro, busqueda ->
        val porBusqueda = buscarGastos(movimientos, busqueda)
        HistorialUiState(
            movimientos = movimientos,
            movimientosFiltrados = filtrarGastos(porBusqueda, filtro).sortedByDescending { it.fecha },
            textoBusqueda = busqueda,
            filtro = filtro,
            categoriasDisponibles = CategoriaPresupuesto.entries
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HistorialUiState())

    val pantallaGraficos: StateFlow<GraficosUiState> = combine(gastos, _filtroGraficos, categoriasPresupuesto) { movimientos, filtro, categorias ->
        val filtrados = filtrarGastos(movimientos, filtro).filterNot { it.esIngreso }
        val fechaActual = java.time.LocalDate.now()
        val gastosMes = movimientos.filter {
            !it.esIngreso &&
                it.fecha.year == fechaActual.year &&
                it.fecha.month == fechaActual.month
        }
        val gastoMesFiltrado = filtrados.filter {
            it.fecha.year == fechaActual.year && it.fecha.month == fechaActual.month
        }
        GraficosUiState(
            gastos = movimientos,
            gastosFiltrados = filtrados,
            filtro = filtro,
            totalGastos = filtrados.sumOf { it.cantidad },
            presupuestoAsignado = categorias.sumOf { it.limite },
            promedioDiario = gastoMesFiltrado.sumOf { it.cantidad } / fechaActual.lengthOfMonth(),
            categorias = crearEstadisticasCategoria(filtrados, categorias),
            categoriasVsPresupuesto = crearEstadisticasCategoria(gastosMes, categorias),
            categoriasDisponibles = movimientos.map { it.categoriaPresupuesto }.distinct()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GraficosUiState())

    private fun calcularBalanceTotal(movimientos: List<Gasto>): Double =
        movimientos.filter { it.idGrupo == null }
            .sumOf { if (it.esIngreso) it.cantidad else -it.cantidad }

    private fun crearEstadisticasCategoria(
        movimientos: List<Gasto>,
        categoriasPresupuesto: List<zamudio.ramon.proyectogestorgastos.model.domain.CategoriaPresupuestoUsuario>
    ): List<CategoriaGastoUiState> {
        val total = movimientos.sumOf { it.cantidad }
        val limites = categoriasPresupuesto.associate { it.categoria to it.limite }
        val categoriasPresentes = movimientos.map { it.categoriaPresupuesto }.toSet() + limites.keys
        return CategoriaPresupuesto.entries.filter { it in categoriasPresentes }.map { categoria ->
            val gastado = movimientos.filter { it.categoriaPresupuesto == categoria }.sumOf { it.cantidad }
            val limite = limites[categoria] ?: 0.0
            CategoriaGastoUiState(
                categoria = categoria,
                total = gastado,
                porcentajeDelTotal = if (total > 0.0) gastado / total * 100.0 else 0.0,
                limite = limite,
                porcentajeDelLimite = if (limite > 0.0) (gastado / limite).coerceIn(0.0, 1.0).toFloat() else 0f,
                excedeLimite = limite > 0.0 && gastado > limite
            )
        }
    }

    fun actualizarBusquedaHistorial(texto: String) {
        _busquedaHistorial.value = texto
    }

    fun actualizarFiltroHistorial(filtro: String) {
        _filtroHistorial.value = filtro
    }

    fun actualizarFiltroGraficos(filtro: String) {
        _filtroGraficos.value = filtro
    }

    private val _gastoSeleccionado = MutableStateFlow<Gasto?>(null)
    val gastoSeleccionado: StateFlow<Gasto?> = _gastoSeleccionado.asStateFlow()

    fun registrarMovimiento(gasto: Gasto, categoria: CategoriaPresupuesto) {
        val uuid = _usuarioUuid.value.takeIf { it.isNotBlank() } ?: return
        viewModelScope.launch {
            repository.registrarMovimientoPersonal(gasto, categoria, uuid)
            syncWorkScheduler.programarSincronizacion()
            sincronizarCambiosPendientes()
        }
    }

    fun registrarMovimiento(gasto: Gasto, nombreCategoria: String) {
        val categoria = CategoriaPresupuesto.entries.firstOrNull {
            it.nombre.equals(nombreCategoria, ignoreCase = true) ||
                it.name.equals(nombreCategoria, ignoreCase = true)
        } ?: CategoriaPresupuesto.OTROS
        registrarMovimiento(gasto, categoria)
    }

    fun actualizarGasto(gasto: Gasto) {
        viewModelScope.launch {
            repository.editarMovimientoPersonal(gasto)
            syncWorkScheduler.programarSincronizacion()
            sincronizarCambiosPendientes()
        }
    }

    fun eliminarGasto(gasto: Gasto) {
        viewModelScope.launch {
            repository.eliminarMovimientoPersonal(gasto)
            syncWorkScheduler.programarSincronizacion()
            sincronizarCambiosPendientes()
        }
    }

    private suspend fun sincronizarCambiosPendientes() {
        _mensajeSync.value = when (val resultado = syncRepository.sincronizar()) {
            is ResultadoSync.Fallo -> {
                "El cambio quedó guardado en este celular; falta sincronizarlo: ${resultado.mensaje}"
            }
            ResultadoSync.SinSesion ->
                "El cambio quedó guardado en este celular; inicia sesión con tu cuenta para sincronizarlo."
            is ResultadoSync.Exito -> null
        }
    }

    fun limpiarMensajeSync() {
        _mensajeSync.value = null
    }

    fun seleccionarGasto(gasto: Gasto) {
        _gastoSeleccionado.value = gasto
    }

    fun cargarGastoPorId(id: Int) {
        viewModelScope.launch {
            _gastoSeleccionado.value = repository.getGastoById(id)
        }
    }

    fun getGastosPorTipo(categoriaPresupuesto: CategoriaPresupuesto): StateFlow<List<Gasto>> {
        return _usuarioUuid
            .flatMapLatest { uuid ->
                if (uuid.isNotBlank()) repository.getGastosByCategoria(uuid, categoriaPresupuesto)
                else flowOf(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun getGastosPorTarjeta(idTarjeta: Int): StateFlow<List<Gasto>> {
        return repository.getGastosByTarjeta(idTarjeta)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }
}
