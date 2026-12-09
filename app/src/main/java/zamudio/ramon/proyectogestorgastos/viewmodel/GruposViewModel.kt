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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.MetodoPagoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GrupoCompleto
import zamudio.ramon.proyectogestorgastos.model.data.local.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.GruposRemoteRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.ResultadoGrupoRemoto

data class BorradorGrupo(
    val nombre: String = "",
    val tipo: TipoGrupo? = null,
    val fotoPath: String? = null
)

data class MisGruposUiState(
    val grupos: List<Grupo> = emptyList(),
    val totalTeDeben: Double = 0.0,
    val totalDebes: Double = 0.0,
    val saldosPorGrupo: Map<Int, Double> = emptyMap(),
    val miembrosPorGrupo: Map<Int, List<MiembroGrupo>> = emptyMap(),
    val ultimoGastoPorGrupo: Map<Int, String> = emptyMap(),
    val gastosTotalesPorGrupo: Map<Int, Double> = emptyMap(),
    val usuarioUuidActual: String = ""
)

data class GrupoDetalleUiState(
    val detalle: GrupoCompleto? = null,
    val gastos: List<Gasto> = emptyList(),
    val idMiembroActual: Int? = null,
    val totalGastado: Double = 0.0,
    val deudaPendiente: Double = 0.0,
    val consumoPorMiembro: Double = 0.0,
    val ultimoGasto: String? = null,
    val usuarioUuidActual: String = "",
    val categoriasDisponibles: List<CategoriaPresupuesto> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class GruposViewModel(
    private val repository: AppRepository,
    private val gruposRemote: GruposRemoteRepository
) : ViewModel() {

    private val _avisoGrupo = MutableStateFlow<String?>(null)
    val avisoGrupo: StateFlow<String?> = _avisoGrupo.asStateFlow()

    fun limpiarAvisoGrupo() {
        _avisoGrupo.value = null
    }

    private val _usuarioUuidActual = MutableStateFlow("")

    fun establecerUsuario(usuarioUuid: String) {
        _usuarioUuidActual.value = usuarioUuid
    }

    val gruposCompletos: StateFlow<List<GrupoCompleto>> = repository.allGruposCompletos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val misGrupos: StateFlow<MisGruposUiState> = combine(
        gruposCompletos,
        _usuarioUuidActual
    ) { grupos, usuarioUuid ->
        val propios = if (usuarioUuid.isBlank()) {
            emptyList()
        } else {
            grupos.filter { grupo ->
                grupo.miembros.any { miembro ->
                    !miembro.eliminado && miembro.usuarioUuid == usuarioUuid
                }
            }
        }
        val miembroActualPorGrupo = propios.associate { grupo ->
            grupo.grupo.id to grupo.miembros.firstOrNull {
                !it.eliminado && it.usuarioUuid == usuarioUuid
            }?.id
        }
        val meDebenPorGrupo = propios.associate { grupo ->
            val miembroId = miembroActualPorGrupo[grupo.grupo.id]
            grupo.grupo.id to grupo.deudas
                .filter { it.idMiembroAcreedor == miembroId && !it.saldada && !it.eliminado }
                .sumOf { it.monto }
        }
        val deboPorGrupo = propios.associate { grupo ->
            val miembroId = miembroActualPorGrupo[grupo.grupo.id]
            grupo.grupo.id to grupo.deudas
                .filter { it.idMiembroDeudor == miembroId && !it.saldada && !it.eliminado }
                .sumOf { it.monto }
        }
        MisGruposUiState(
            grupos = propios.map { it.grupo },
            totalTeDeben = meDebenPorGrupo.values.sum(),
            totalDebes = deboPorGrupo.values.sum(),
            saldosPorGrupo = propios.associate { it.grupo.id to (
                (meDebenPorGrupo[it.grupo.id] ?: 0.0) - (deboPorGrupo[it.grupo.id] ?: 0.0)
            ) },
            miembrosPorGrupo = propios.associate { it.grupo.id to it.miembros },
            gastosTotalesPorGrupo = propios.associate { grupo ->
                grupo.grupo.id to grupo.gastos.filterNot { it.eliminado || it.esIngreso }.sumOf { it.cantidad }
            },
            ultimoGastoPorGrupo = propios.mapNotNull { grupo ->
                grupo.gastos.filterNot { it.eliminado }
                    .maxWithOrNull(compareBy<Gasto>({ it.fecha }, { it.id }))
                    ?.let { grupo.grupo.id to it.nombre }
            }.toMap(),
            usuarioUuidActual = usuarioUuid
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MisGruposUiState())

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

    private val revisionGrupo = MutableStateFlow(0)
    private val _actualizandoGrupo = MutableStateFlow(false)
    val actualizandoGrupo = _actualizandoGrupo.asStateFlow()
    private val _errorActualizacion = MutableStateFlow<String?>(null)
    val errorActualizacion = _errorActualizacion.asStateFlow()

    fun actualizarDetalle() {
        revisionGrupo.value++
    }

    val gastosGrupoActual: StateFlow<List<Gasto>> = combine(
        _idGrupoActual, revisionGrupo
    ) { id, revision -> id to revision }.flatMapLatest { (id, _) ->
        if (id == null) return@flatMapLatest flowOf(emptyList<Gasto>())
        val locales = repository.getGastosByGrupo(id)
        kotlinx.coroutines.flow.flow {
            emit(locales.first())
            _actualizandoGrupo.value = true
            _errorActualizacion.value = null
            val remotos = try {
                val grupo = repository.getGrupoCompletoById(id).first()?.grupo
                if (grupo?.esOnline == true) {
                    val detalle = gruposRemote.obtenerDetalle(grupo.uuid)
                    if (detalle == null) _errorActualizacion.value = "No se pudieron actualizar los gastos del grupo."
                    detalle?.gastos.orEmpty().filterNot { it.eliminado || it.esIngreso }.map { gasto ->
                        Gasto(uuid = gasto.id, usuarioUuid = "", nombre = gasto.nombre,
                            categoriaPresupuesto = gasto.categoriaPresupuesto, cantidad = gasto.cantidad,
                            fecha = java.time.LocalDate.parse(gasto.fecha), tipoPago = gasto.tipoPago,
                            idGrupo = id, updatedAt = gasto.actualizadoEn ?: 0L)
                    }
                } else emptyList()
            } finally {
                _actualizandoGrupo.value = false
            }
            locales.collect { actuales ->
                emit((actuales + remotos).distinctBy { it.uuid }
                    .sortedWith(compareByDescending<Gasto> { it.fecha }.thenByDescending { it.updatedAt }))
            }
        }
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pantallaGrupo: StateFlow<GrupoDetalleUiState> = combine(
        grupoDetalleActual,
        gastosGrupoActual,
        _usuarioUuidActual
    ) { detalle, gastos, usuarioUuid ->
        val miembroActual = detalle?.miembros?.firstOrNull {
            it.usuarioUuid == usuarioUuid || (usuarioUuid.isNotBlank() && it.esUsuarioActual)
        }?.id
        val cantidadMiembros = detalle?.miembros?.size ?: 0
        GrupoDetalleUiState(
            detalle = detalle,
            gastos = gastos,
            idMiembroActual = miembroActual,
            totalGastado = gastos.filterNot { it.eliminado || it.esIngreso }.sumOf { it.cantidad },
            deudaPendiente = detalle?.deudas.orEmpty()
                .filter { it.idMiembroDeudor == miembroActual && !it.saldada && !it.eliminado }
                .sumOf { it.monto },
            consumoPorMiembro = if (cantidadMiembros > 0) {
                gastos.filterNot { it.eliminado || it.esIngreso }.sumOf { it.cantidad } / cantidadMiembros
            } else 0.0,
            ultimoGasto = gastos.maxByOrNull { it.fecha }?.nombre,
            usuarioUuidActual = usuarioUuid,
            categoriasDisponibles = gastos.map { it.categoriaPresupuesto }.distinct()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GrupoDetalleUiState())

    private val _borrador = MutableStateFlow(BorradorGrupo())
    val borrador: StateFlow<BorradorGrupo> = _borrador.asStateFlow()

    fun guardarNombreYTipo(nombre: String, tipo: TipoGrupo) {
        _borrador.value = _borrador.value.copy(nombre = nombre.trim(), tipo = tipo)
    }

    fun guardarFotoBorrador(path: String?) {
        val anterior = _borrador.value.fotoPath
        if (anterior != path) ImagenesLocales.borrar(anterior)
        _borrador.value = _borrador.value.copy(fotoPath = path)
    }

    fun crearGrupoDesdeBorrador(
        presupuesto: Double?,
        descripcion: String,
        creadorUuid: String,
        creadorNombre: String,
        creadorFoto: String? = null,
        esOnline: Boolean = true,
        participantesOffline: List<String> = emptyList(),
        onCreado: (idGrupo: Int) -> Unit
    ) {
        val datos = _borrador.value
        val tipo = datos.tipo ?: return
        viewModelScope.launch {
            val grupoBase = Grupo(
                creadorUsuarioUuid = creadorUuid,
                nombre = datos.nombre,
                descripcion = descripcion.trim().ifBlank { tipo.subtitle },
                tipoGrupo = tipo,
                esOnline = esOnline,
                presupuestoGrupo = presupuesto,
                fotoPath = datos.fotoPath
            )
            val idGrupo = if (esOnline) {
                val id = repository.crearGrupoOnline(
                    grupo = grupoBase,
                    nombreCreador = creadorNombre,
                    usuarioUuidCreador = creadorUuid,
                    inviteCode = generarCodigoUnico(),
                    fotoCreador = creadorFoto
                ).toInt()
                when (val remoto = gruposRemote.crear(grupoBase.copy(uuid = grupoBase.uuid))) {
                    is ResultadoGrupoRemoto.Exito -> {
                        repository.confirmarGrupoEnServidor(id, remoto.grupo.codigoInvitacion)
                        _avisoGrupo.value = null
                    }
                    is ResultadoGrupoRemoto.Fallo -> {
                        _avisoGrupo.value = if (remoto.sinConexion) {
                            "Grupo creado en este dispositivo. Se subirá cuando haya conexión."
                        } else {
                            remoto.mensaje
                        }
                    }
                }
                id
            } else {
                repository.crearGrupoOffline(
                    grupo = grupoBase,
                    nombreUsuarioActual = creadorNombre,
                    usuarioUuidActual = creadorUuid,
                    nombresParticipantes = participantesOffline,
                    fotoUsuarioActual = creadorFoto
                ).toInt()
            }
            _borrador.value = BorradorGrupo()
            _idGrupoActual.value = idGrupo
            onCreado(idGrupo)
        }
    }

    private suspend fun generarCodigoUnico(): String {
        val caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        var codigo: String
        do {
            codigo = (1..6).map { caracteres.random() }.joinToString("")
        } while (repository.existeCodigoInvitacion(codigo))
        return codigo
    }

    fun unirseConCodigo(
        codigo: String,
        nombreUsuario: String,
        usuarioUuid: String,
        fotoUsuario: String? = null,
        onResultado: (String?) -> Unit
    ) {
        if (codigo.isBlank()) {
            onResultado("Ingresa el código de invitación.")
            return
        }
        viewModelScope.launch {
            when (val remoto = gruposRemote.unirse(codigo)) {
                is ResultadoGrupoRemoto.Exito -> {
                    val idGrupo = repository.guardarGrupoDesdeServidor(
                        uuid = remoto.grupo.id,
                        creadorUsuarioUuid = remoto.grupo.usuarioCreadorId,
                        nombre = remoto.grupo.nombre,
                        descripcion = remoto.grupo.descripcion.orEmpty(),
                        tipoGrupo = remoto.grupo.tipo,
                        inviteCode = remoto.grupo.codigoInvitacion,
                        presupuestoGrupo = remoto.grupo.presupuestoGrupo,
                        nombreUsuarioActual = nombreUsuario,
                        usuarioUuidActual = usuarioUuid,
                        fotoUsuarioActual = fotoUsuario
                    )
                    _idGrupoActual.value = idGrupo
                    onResultado(null)
                }
                is ResultadoGrupoRemoto.Fallo -> {
                    if (!remoto.sinConexion) {
                        onResultado(remoto.mensaje)
                        return@launch
                    }
                    val idLocal = repository.unirseAGrupo(codigo, nombreUsuario, usuarioUuid, fotoUsuario)
                    if (idLocal == null) {
                        onResultado("Sin conexión y no hay un grupo con ese código en este dispositivo.")
                    } else {
                        _idGrupoActual.value = idLocal
                        onResultado(null)
                    }
                }
            }
        }
    }

    fun registrarGastoDeGrupo(gasto: Gasto, idGrupo: Int, idPagador: Int, idsMiembros: List<Int>) {
        viewModelScope.launch {
            repository.registrarGastoDeGrupo(gasto, idGrupo, idPagador, idsMiembros)
        }
    }

    fun actualizarGrupo(grupo: Grupo) {
        viewModelScope.launch {
            repository.updateGrupo(grupo)
        }
    }

    fun actualizarPresupuesto(idGrupo: Int, nuevoLimite: Double?) {
        viewModelScope.launch { repository.actualizarPresupuestoGrupo(idGrupo, nuevoLimite) }
    }

    fun eliminarGrupo(grupo: Grupo) {
        viewModelScope.launch {
            repository.deleteGrupo(grupo)
        }
    }

    fun agregarMiembroOffline(idGrupo: Int, nombreMostrar: String) {
        viewModelScope.launch {
            repository.agregarMiembroOffline(idGrupo, nombreMostrar)
        }
    }

    fun eliminarMiembro(idMiembro: Int) {
        viewModelScope.launch {
            repository.eliminarMiembroDeGrupo(idMiembro)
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

    fun liquidarDeuda(
        idGrupo: Int,
        idQuienSalda: Int,
        idQuienRecibe: Int,
        monto: Double,
        metodo: MetodoPagoGrupo,
        comprobantePath: String?
    ) {
        viewModelScope.launch {
            repository.liquidarDeuda(idGrupo, idQuienSalda, idQuienRecibe, monto, metodo, comprobantePath)
        }
    }

    fun eliminarDeuda(deuda: DeudaGrupo) {
        viewModelScope.launch {
            repository.deleteDeuda(deuda)
        }
    }
}
