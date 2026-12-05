package zamudio.ramon.proyectogestorgastos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.MetodoPagoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GrupoCompleto
import zamudio.ramon.proyectogestorgastos.model.data.local.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository

data class BorradorGrupo(
    val nombre: String = "",
    val tipo: TipoGrupo? = null,
    val fotoPath: String? = null
)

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

    /** Gastos compartidos del grupo abierto en InfoGrupo. */
    val gastosGrupoActual: StateFlow<List<Gasto>> = _idGrupoActual
        .flatMapLatest { id -> if (id != null) repository.getGastosByGrupo(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _borrador = MutableStateFlow(BorradorGrupo())
    val borrador: StateFlow<BorradorGrupo> = _borrador.asStateFlow()

    /** Paso 1: CreateEditGroupScreen */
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
                repository.crearGrupoOnline(
                    grupo = grupoBase,
                    nombreCreador = creadorNombre,
                    usuarioUuidCreador = creadorUuid,
                    inviteCode = generarCodigoUnico()
                ).toInt()
            } else {
                repository.crearGrupoOffline(
                    grupo = grupoBase,
                    nombreUsuarioActual = creadorNombre,
                    usuarioUuidActual = creadorUuid,
                    nombresParticipantes = participantesOffline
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
        onResultado: (String?) -> Unit
    ) {
        if (codigo.isBlank()) {
            onResultado("Ingresa el código de invitación.")
            return
        }
        viewModelScope.launch {
            val idGrupo = repository.unirseAGrupo(codigo, nombreUsuario, usuarioUuid)
            if (idGrupo == null) {
                onResultado("No existe un grupo con ese código.")
            } else {
                _idGrupoActual.value = idGrupo
                onResultado(null)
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
