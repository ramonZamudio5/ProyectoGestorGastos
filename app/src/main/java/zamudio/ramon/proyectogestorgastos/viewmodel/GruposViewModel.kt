package zamudio.ramon.proyectogestorgastos.viewmodel

import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MetodoPagoGrupo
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
import zamudio.ramon.proyectogestorgastos.model.data.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Usuario
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GrupoCompleto
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository

/** Datos del paso 1 de "Crear grupo", que se usan al terminar el paso 2. */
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

    // ==========================================
    // CREAR GRUPO (2 pasos)
    // ==========================================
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

    /** Paso 2: CompleteGroupDataScreen. Crea el grupo con el usuario como primer miembro. */
    fun crearGrupoDesdeBorrador(
        presupuesto: Double?,
        descripcion: String,
        creador: Usuario,
        onCreado: (idGrupo: Int) -> Unit
    ) {
        val datos = _borrador.value
        val tipo = datos.tipo ?: return
        viewModelScope.launch {
            val idGrupo = repository.crearGrupo(
                grupo = Grupo(
                    nombre = datos.nombre,
                    descripcion = descripcion.trim().ifBlank { tipo.subtitle },
                    imagen = tipo.iconRes,
                    numMiembros = 1,
                    tipo = tipo.title,
                    totalGasto = 0.0,
                    nombreCreador = creador.nombre,
                    inviteCode = generarCodigoUnico(),
                    fotoPath = datos.fotoPath
                ),
                presupuesto = presupuesto,
                colorHex = tipo.colorHex,
                idCreador = creador.id
            ).toInt()
            _borrador.value = BorradorGrupo()
            _idGrupoActual.value = idGrupo
            onCreado(idGrupo)
        }
    }

    private suspend fun generarCodigoUnico(): String {
        // Sin 0/O ni 1/I para que el código sea fácil de dictar
        val caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        var codigo: String
        do {
            codigo = (1..6).map { caracteres.random() }.joinToString("")
        } while (repository.existeCodigoInvitacion(codigo))
        return codigo
    }

    /** Devuelve null si se unió, o el mensaje de error. */
    fun unirseConCodigo(codigo: String, idUsuario: Int, onResultado: (String?) -> Unit) {
        if (codigo.isBlank()) {
            onResultado("Ingresa el código de invitación.")
            return
        }
        viewModelScope.launch {
            val idGrupo = repository.unirseAGrupo(codigo, idUsuario)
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

    fun guardarTiposGrupo(tipos: List<TipoGrupo>) {
        viewModelScope.launch {
            repository.insertAllTiposGrupo(tipos)
        }
    }
}