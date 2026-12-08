package zamudio.ramon.proyectogestorgastos.viewmodel

import zamudio.ramon.proyectogestorgastos.model.domain.erroresPassword
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.local.SesionUsuario
import zamudio.ramon.proyectogestorgastos.model.data.local.SessionDataStore
import zamudio.ramon.proyectogestorgastos.model.data.local.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.AuthRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.UsuariosRemoteRepository
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.ActualizarPerfilRequest
import zamudio.ramon.proyectogestorgastos.model.data.repository.SyncRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.ResultadoSync
import zamudio.ramon.proyectogestorgastos.model.data.sync.SyncWorkScheduler
import java.time.LocalDate

/** Datos que se van juntando en los 3 pasos del registro antes de crear la cuenta. */
data class BorradorRegistro(
    val nombre: String = "",
    val primerApellido: String = "",
    val segundoApellido: String = "",
    val correo: String = "",
    val fechaNacimiento: LocalDate? = null,
    val genero: String = ""
) {
    val nombreCompleto: String
        get() = listOf(nombre, primerApellido, segundoApellido)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" ")
}

@OptIn(ExperimentalCoroutinesApi::class)
class UsuariosViewModel(
    private val repository: AppRepository,
    private val sessionDataStore: SessionDataStore,
    private val authRepository: AuthRepository,
    private val usuariosRemoteRepository: UsuariosRemoteRepository,
    private val syncRepository: SyncRepository,
    private val syncWorkScheduler: SyncWorkScheduler
) : ViewModel() {

    // ==========================================
    // SESIÓN con datastore
    // ==========================================
    val sesionActual: StateFlow<SesionUsuario> = sessionDataStore.sesionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SesionUsuario()
        )

    val usuarioUuidActual: StateFlow<String> = sesionActual
        .map { it.usuarioUuid }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val biometriaActiva: StateFlow<Boolean> = sesionActual
        .map { it.biometriaActiva }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val temaOscuro: StateFlow<Boolean> = sessionDataStore.temaOscuroFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)


    /** Devuelve null si entró, o el mensaje de error a mostrar. */
    fun iniciarSesion(correo: String, password: String, onResultado: (String?) -> Unit) {
        val correoLimpio = correo.trim().lowercase()
        if (correoLimpio.isBlank() || password.isBlank()) {
            onResultado("Ingresa tu correo y contraseña.")
            return
        }
        viewModelScope.launch {
            val r = authRepository.login(correoLimpio, password)
                .getOrElse { onResultado(it.message); return@launch }

            sessionDataStore.guardarSesion(
                token = r.token,
                usuarioUuid = r.usuarioId,
                nombre = r.nombre,
                correo = r.correo,
                fotoUrl = null,
                nombrePila = r.nombrePila,
                apellidoPaterno = r.apellidoPaterno,
                apellidoMaterno = r.apellidoMaterno
            )
            usuariosRemoteRepository.descargarFotoPerfil(r.fotoUrl).getOrNull()?.let { fotoLocal ->
                sessionDataStore.actualizarPerfil(nombre = r.nombre, fotoUrl = fotoLocal)
            }
            repository.prepararDatosDeUsuario(r.usuarioId)
            onResultado(null)
            sincronizar()
        }
    }

    fun cambiarBiometria(activa: Boolean) {
        viewModelScope.launch {
            sessionDataStore.configurarBiometria(activa)
        }
    }

    suspend fun obtenerCuentaHuella(): Pair<String, String>? {
        return sessionDataStore.obtenerUsuarioHuella()
    }

    //Entra con el usuario que activo la huella. Devuelve null si entro, o el mensaje de error
    fun iniciarSesionConHuella(onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            val cuentaHuella = sessionDataStore.obtenerUsuarioHuella()
            if (cuentaHuella == null) {
                onResultado("No hay ninguna cuenta vinculada con huella en este dispositivo.")
                return@launch
            }
            val (uuid, nombre) = cuentaHuella
            //todo: ver para renovar el tokjen
            sessionDataStore.guardarSesion(
                token = SessionDataStore.TOKEN_BIOMETRICO_LOCAL,
                usuarioUuid = uuid,
                nombre = nombre,
                correo = ""
            )
            repository.prepararDatosDeUsuario(uuid)
            onResultado(null)
        }
    }

    fun cambiarTemaOscuro(oscuro: Boolean) {
        viewModelScope.launch {
            sessionDataStore.cambiarTemaOscuro(oscuro)
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            sessionDataStore.cerrarSesion()
        }
    }

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()

    private val _mensajeSync = MutableStateFlow<String?>(null)
    val mensajeSync: StateFlow<String?> = _mensajeSync.asStateFlow()

    fun sincronizar() {
        if (_sincronizando.value) return
        viewModelScope.launch {
            _sincronizando.value = true
            _mensajeSync.value = when (val resultado = syncRepository.sincronizar()) {
                is ResultadoSync.Exito ->
                    "Sincronizado: ${resultado.subidos} enviados, ${resultado.bajados} recibidos"
                ResultadoSync.SinSesion -> "Inicia sesión para sincronizar"
                is ResultadoSync.Fallo -> {
                    if (resultado.reintentable) syncWorkScheduler.programarSincronizacion()
                    resultado.mensaje
                }
            }
            _sincronizando.value = false
        }
    }

    fun limpiarMensajeSync() {
        _mensajeSync.value = null
    }

    // ==========================================
    // REGISTRO (3 pasos)
    // ==========================================
    private val _borrador = MutableStateFlow(BorradorRegistro())
    val borrador: StateFlow<BorradorRegistro> = _borrador.asStateFlow()

    /** Paso 1: RegisterScreen */
    fun guardarDatosPersonales(nombre: String, primerApellido: String, segundoApellido: String) {
        _borrador.value = _borrador.value.copy(
            nombre = nombre.trim(),
            primerApellido = primerApellido.trim(),
            segundoApellido = segundoApellido.trim()
        )
    }

    /** Paso 2: RegisterPerfilScreen. Revisa que el correo no esté registrado. */
    fun guardarDatosContacto(
        correo: String,
        fechaNacimiento: LocalDate,
        genero: String,
        onResultado: (String?) -> Unit
    ) {
        val correoLimpio = correo.trim().lowercase()
        if (correoLimpio.isBlank()) {
            onResultado("Ingresa un correo válido.")
            return
        }
        //todo:validar si ya existe el correo (GET /api/auth/existe-correo)
        _borrador.value = _borrador.value.copy(
            correo = correoLimpio,
            fechaNacimiento = fechaNacimiento,
            genero = genero
        )
        onResultado(null)
    }

    /** Paso 3: RegisterPasswordScreen. Crea el usuario en Room e inicia sesión. */
    fun registrarUsuario(password: String, onResultado: (String?) -> Unit) {
        val datos = _borrador.value
        if (datos.nombreCompleto.isBlank() || datos.correo.isBlank() || datos.fechaNacimiento == null) {
            onResultado("Faltan datos de los pasos anteriores.")
            return
        }
        val errores = erroresPassword(password)
        if (errores.isNotEmpty()) {
            onResultado("La contraseña necesita " + errores.joinToString(", ") + ".")
            return
        }

        viewModelScope.launch {
            val r = authRepository.registrar(
                nombre = datos.nombre.trim(),
                apellidoPaterno = datos.primerApellido.trim(),
                apellidoMaterno = datos.segundoApellido.trim().ifBlank { null },
                correo = datos.correo.trim().lowercase(),
                password = password,
                fechaNacimiento = datos.fechaNacimiento,
                genero = datos.genero
            ).getOrElse { onResultado(it.message); return@launch }

            sessionDataStore.guardarSesion(
                token = r.token,
                usuarioUuid = r.usuarioId,
                nombre = r.nombre,
                correo = r.correo,
                fotoUrl = null,
                nombrePila = r.nombrePila,
                apellidoPaterno = r.apellidoPaterno,
                apellidoMaterno = r.apellidoMaterno
            )
            usuariosRemoteRepository.descargarFotoPerfil(r.fotoUrl).getOrNull()?.let { fotoLocal ->
                sessionDataStore.actualizarPerfil(nombre = r.nombre, fotoUrl = fotoLocal)
            }
            sessionDataStore.guardarGeneroYFechaNacimiento(r.usuarioId, datos.genero, datos.fechaNacimiento)
            repository.prepararDatosDeUsuario(r.usuarioId)
            _borrador.value = BorradorRegistro()
            onResultado(null)
            sincronizar()
        }
    }

    // ==========================================
    // Perfil del usuario actual
    // ==========================================

    fun actualizarDatosPersonales(
        nombre: String,
        apellidoPaterno: String,
        apellidoMaterno: String,
        genero: String,
        fechaNacimiento: LocalDate?,
        onResultado: (String?) -> Unit
    ) {
        val actual = sesionActual.value
        if (!actual.estaAutenticado || actual.token == SessionDataStore.TOKEN_BIOMETRICO_LOCAL) {
            onResultado("Inicia sesión con tu contraseña para actualizar el perfil.")
            return
        }
        if (fechaNacimiento == null) {
            onResultado("Selecciona tu fecha de nacimiento.")
            return
        }
        viewModelScope.launch {
            val perfilServidor = usuariosRemoteRepository.obtenerPerfil()
                .getOrElse { onResultado(it.message); return@launch }
            val actualizado = usuariosRemoteRepository.actualizarPerfil(
                ActualizarPerfilRequest(
                    nombre = nombre.trim(),
                    apellidoPaterno = apellidoPaterno.trim(),
                    apellidoMaterno = apellidoMaterno.trim().ifBlank { null },
                    fechaNacimiento = fechaNacimiento.toString(),
                    genero = genero,
                    fotoUrl = perfilServidor.fotoUrl
                )
            ).getOrElse { onResultado(it.message); return@launch }
            val nombreCompleto = listOf(actualizado.nombre, actualizado.apellidoPaterno, actualizado.apellidoMaterno)
                .filterNotNull()
                .filter { it.isNotBlank() }
                .joinToString(" ")
            sessionDataStore.actualizarPerfil(
                nombre = nombreCompleto,
                fotoUrl = actual.fotoUrl,
                nombrePila = actualizado.nombre,
                apellidoPaterno = actualizado.apellidoPaterno,
                apellidoMaterno = actualizado.apellidoMaterno.orEmpty()
            )
            sessionDataStore.guardarGeneroYFechaNacimiento(actual.usuarioUuid, actualizado.genero, fechaNacimiento)
            onResultado(null)
        }
    }

    fun cambiarPassword(actual: String, nueva: String, onResultado: (String?) -> Unit) {
        if (!sesionActual.value.estaAutenticado ||
            sesionActual.value.token == SessionDataStore.TOKEN_BIOMETRICO_LOCAL) {
            onResultado("Vuelve a iniciar sesión.")
            return
        }
        val errores = erroresPassword(nueva)
        if (errores.isNotEmpty()) {
            onResultado("La nueva contraseña necesita " + errores.joinToString(", ") + ".")
            return
        }
        viewModelScope.launch {
            val resultado = usuariosRemoteRepository.cambiarPassword(actual, nueva)
            onResultado(resultado.exceptionOrNull()?.message)
        }
    }

    fun cambiarFotoPerfil(localPath: String?, onResultado: (String?) -> Unit) {
        val actual = sesionActual.value
        if (!actual.estaAutenticado || actual.token == SessionDataStore.TOKEN_BIOMETRICO_LOCAL) {
            onResultado("Inicia sesión con tu contraseña para cambiar la foto.")
            return
        }
        viewModelScope.launch {
            val resultado: Result<String?> = if (localPath == null) {
                usuariosRemoteRepository.eliminarFotoPerfil().map { null }
            } else {
                usuariosRemoteRepository.subirFotoPerfil(localPath).map { it }
            }
            val nuevaRuta = resultado.getOrElse { onResultado(it.message); return@launch }
            sessionDataStore.actualizarPerfil(nombre = actual.nombre, fotoUrl = nuevaRuta)
            if (localPath != actual.fotoUrl) ImagenesLocales.borrar(actual.fotoUrl)
            if (localPath != null && localPath != nuevaRuta) ImagenesLocales.borrar(localPath)
            onResultado(null)
        }
    }

    //==========================================
    // tarjetas
    // ==========================================

    // Solo las tarjetas del usuario con sesión
    val tarjetas: StateFlow<List<TarjetaPago>> = usuarioUuidActual
        .flatMapLatest { uuid ->
            if (uuid.isNotBlank()) repository.getTarjetasDeUsuario(uuid)
            else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun guardarTarjeta(tarjeta: TarjetaPago) {
        val uuid = usuarioUuidActual.value
        if (uuid.isBlank()) return
        viewModelScope.launch {
            repository.insertTarjeta(tarjeta.copy(usuarioUuid = uuid))
            syncWorkScheduler.programarSincronizacion()
        }
    }

    fun actualizarTarjeta(tarjeta: TarjetaPago) {
        viewModelScope.launch {
            repository.updateTarjeta(tarjeta)
            syncWorkScheduler.programarSincronizacion()
        }
    }

    fun eliminarTarjeta(tarjeta: TarjetaPago) {
        viewModelScope.launch {
            repository.deleteTarjeta(tarjeta)
            syncWorkScheduler.programarSincronizacion()
        }
    }
}
