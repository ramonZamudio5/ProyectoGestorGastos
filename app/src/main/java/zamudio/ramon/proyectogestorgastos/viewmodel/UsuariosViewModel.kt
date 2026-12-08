package zamudio.ramon.proyectogestorgastos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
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
import kotlinx.coroutines.tasks.await
import retrofit2.HttpException
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.local.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.model.data.local.SesionUsuario
import zamudio.ramon.proyectogestorgastos.model.data.local.SessionDataStore
import zamudio.ramon.proyectogestorgastos.model.data.remote.ApiClient
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.ActualizarPerfilRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.CompletarPerfilRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.ErrorResponse
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.AuthRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.ErrorCreacionCuentaFirebase
import zamudio.ramon.proyectogestorgastos.model.data.repository.ResultadoSync
import zamudio.ramon.proyectogestorgastos.model.data.repository.SyncRepository
import zamudio.ramon.proyectogestorgastos.model.data.repository.UsuariosRemoteRepository
import zamudio.ramon.proyectogestorgastos.model.data.sync.SyncWorkScheduler
import zamudio.ramon.proyectogestorgastos.model.domain.erroresPassword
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

    private val _perfilPendiente = MutableStateFlow(false)
    val perfilPendiente: StateFlow<Boolean> = _perfilPendiente.asStateFlow()

    /** Devuelve null si entró, o el mensaje de error a mostrar. */
    fun iniciarSesion(correo: String, password: String, onResultado: (String?) -> Unit) {
        val correoLimpio = correo.trim().lowercase()
        if (correoLimpio.isBlank() || password.isBlank()) {
            onResultado("Ingresa tu correo y contraseña.")
            return
        }
        viewModelScope.launch {
            try {
                val perfil = authRepository.login(correoLimpio, password)
                val firebaseUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                val usuarioUuid = perfil.id

                sessionDataStore.guardarSesion(
                    usuarioUuid = usuarioUuid,
                    firebaseUid = firebaseUid,
                    nombre = perfil.nombre,
                    correo = perfil.correo,
                    fotoUrl = perfil.fotoUrl,
                    nombrePila = perfil.nombre,
                    apellidoPaterno = perfil.apellidoPaterno,
                    apellidoMaterno = perfil.apellidoMaterno
                )
                usuariosRemoteRepository.descargarFotoPerfil(perfil.fotoUrl).getOrNull()?.let { fotoLocal ->
                    sessionDataStore.actualizarPerfil(nombre = perfil.nombre, fotoUrl = fotoLocal)
                }
                repository.prepararDatosDeUsuario(usuarioUuid)
                _perfilPendiente.value = false
                onResultado(null)
                sincronizar()
            } catch (e: HttpException) {
                if (e.code() == 403) {
                    _borrador.value = _borrador.value.copy(correo = correoLimpio)
                    _perfilPendiente.value = true
                    onResultado("Tu cuenta requiere completar la vinculación del perfil.")
                } else if (e.code() == 409) {
                    onResultado("Tu cuenta anterior necesita ser vinculada.")
                } else {
                    onResultado(obtenerMensajeError(e))
                }
            } catch (e: Exception) {
                onResultado(obtenerMensajeError(e))
            }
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
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            onResultado("No hay una sesión activa de Firebase. Por favor inicia sesión con tu correo y contraseña.")
            return
        }
        viewModelScope.launch {
            val cuentaHuella = sessionDataStore.obtenerUsuarioHuella()
            if (cuentaHuella == null) {
                onResultado("No hay ninguna cuenta vinculada con huella en este dispositivo.")
                return@launch
            }
            val (uuid, _) = cuentaHuella
            val firebaseUidActual = sesionActual.value.firebaseUid
            if (currentUser.uid != firebaseUidActual && firebaseUidActual.isNotBlank()) {
                onResultado("La sesión activa no coincide con la cuenta configurada para huella.")
                return@launch
            }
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
            FirebaseAuth.getInstance().signOut()
            sessionDataStore.cerrarSesion()
            _borrador.value = BorradorRegistro()
            _perfilPendiente.value = false
            _mensajeSync.value = null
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
                is ResultadoSync.Exito -> null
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
        _borrador.value = _borrador.value.copy(
            correo = correoLimpio,
            fechaNacimiento = fechaNacimiento,
            genero = genero
        )
        onResultado(null)
    }

    /** Paso 3: RegisterPasswordScreen. Crea el usuario en Firebase y completa perfil en API. */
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

        val completarReq = CompletarPerfilRequest(
            nombre = datos.nombre.trim(),
            apellidoPaterno = datos.primerApellido.trim(),
            apellidoMaterno = datos.segundoApellido.trim().ifBlank { null },
            fechaNacimiento = datos.fechaNacimiento.toString(),
            genero = datos.genero
        )

        viewModelScope.launch {
            try {
                authRepository.registrar(
                    correo = datos.correo.trim().lowercase(),
                    password = password,
                    datos = completarReq
                )
            } catch (e: ErrorCreacionCuentaFirebase) {
                // Solo se puede reintentar completar el perfil cuando Firebase sí creó la cuenta.
                _perfilPendiente.value = false
                onResultado(obtenerMensajeError(e.cause ?: e))
                return@launch
            } catch (e: HttpException) {
                _perfilPendiente.value = true
                if (e.code() == 409) {
                    onResultado("Tu cuenta anterior necesita ser vinculada.")
                } else {
                    onResultado(obtenerMensajeError(e))
                }
                return@launch
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _perfilPendiente.value = true
                onResultado(obtenerMensajeError(e))
                return@launch
            }

            // Firebase inicia sesión automáticamente al crear la cuenta. El usuario debe
            // autenticarse desde la pantalla de login antes de entrar a la aplicación.
            FirebaseAuth.getInstance().signOut()
            sessionDataStore.cerrarSesion()
            _borrador.value = BorradorRegistro()
            _perfilPendiente.value = false
            onResultado(null)
        }
    }

    /** Si Firebase creó la cuenta pero la API falló, reintenta completar el perfil sin pedir contraseña. */
    fun completarPerfilPendiente(onResultado: (String?) -> Unit) {
        val datos = _borrador.value
        if (datos.nombreCompleto.isBlank() || datos.correo.isBlank() || datos.fechaNacimiento == null) {
            onResultado("Faltan datos del perfil para completar el registro.")
            return
        }

        val completarReq = CompletarPerfilRequest(
            nombre = datos.nombre.trim(),
            apellidoPaterno = datos.primerApellido.trim(),
            apellidoMaterno = datos.segundoApellido.trim().ifBlank { null },
            fechaNacimiento = datos.fechaNacimiento.toString(),
            genero = datos.genero
        )

        viewModelScope.launch {
            try {
                val perfil = authRepository.completarPerfilPendiente(completarReq)
                val firebaseUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                val usuarioUuid = perfil.id

                sessionDataStore.guardarSesion(
                    usuarioUuid = usuarioUuid,
                    firebaseUid = firebaseUid,
                    nombre = perfil.nombre,
                    correo = perfil.correo,
                    fotoUrl = perfil.fotoUrl,
                    nombrePila = perfil.nombre,
                    apellidoPaterno = perfil.apellidoPaterno,
                    apellidoMaterno = perfil.apellidoMaterno
                )
                usuariosRemoteRepository.descargarFotoPerfil(perfil.fotoUrl).getOrNull()?.let { fotoLocal ->
                    sessionDataStore.actualizarPerfil(nombre = perfil.nombre, fotoUrl = fotoLocal)
                }
                sessionDataStore.guardarGeneroYFechaNacimiento(usuarioUuid, datos.genero, datos.fechaNacimiento)
                repository.prepararDatosDeUsuario(usuarioUuid)
                _borrador.value = BorradorRegistro()
                _perfilPendiente.value = false
                onResultado(null)
                sincronizar()
            } catch (e: HttpException) {
                if (e.code() == 409) {
                    onResultado("Tu cuenta anterior necesita ser vinculada.")
                } else {
                    onResultado(obtenerMensajeError(e))
                }
            } catch (e: Exception) {
                onResultado(obtenerMensajeError(e))
            }
        }
    }

    private fun obtenerMensajeError(e: Throwable): String {
        return when (e) {
            is com.google.firebase.auth.FirebaseAuthUserCollisionException ->
                "Este correo ya está registrado en Firebase. Intenta iniciar sesión con tu contraseña."
            is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException ->
                "El correo o la contraseña no tienen un formato válido."
            is com.google.firebase.auth.FirebaseAuthException ->
                e.localizedMessage ?: "Error de autenticación (${e.errorCode})."
            is HttpException -> {
                val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
                if (!body.isNullOrBlank()) {
                    val parsed = runCatching { ApiClient.json.decodeFromString(ErrorResponse.serializer(), body) }.getOrNull()
                    parsed?.mensaje ?: parsed?.error ?: "Error del servidor (${e.code()})."
                } else {
                    when (e.code()) {
                        403 -> "Falta completar la vinculación del perfil."
                        409 -> "Tu cuenta anterior necesita ser vinculada."
                        else -> "Error del servidor (${e.code()})."
                    }
                }
            }
            else -> e.message ?: "No se pudo conectar con el servidor."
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
        if (!actual.estaAutenticado) {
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
        if (!sesionActual.value.estaAutenticado) {
            onResultado("Vuelve a iniciar sesión.")
            return
        }
        val errores = erroresPassword(nueva)
        if (errores.isNotEmpty()) {
            onResultado("La nueva contraseña necesita " + errores.joinToString(", ") + ".")
            return
        }
        viewModelScope.launch {
            try {
                val usuario = FirebaseAuth.getInstance().currentUser
                    ?: error("Inicia sesión para continuar")
                val correo = usuario.email ?: error("La cuenta no tiene correo")

                val credencial = EmailAuthProvider.getCredential(correo, actual)
                usuario.reauthenticate(credencial).await()
                usuario.updatePassword(nueva).await()
                onResultado(null)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudo cambiar la contraseña.")
            }
        }
    }

    fun cambiarFotoPerfil(localPath: String?, onResultado: (String?) -> Unit) {
        val actual = sesionActual.value
        if (!actual.estaAutenticado) {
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
