package zamudio.ramon.proyectogestorgastos.viewmodel

import kotlinx.coroutines.flow.combine
import zamudio.ramon.proyectogestorgastos.model.data.erroresPassword
import zamudio.ramon.proyectogestorgastos.model.data.SesionGuardada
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
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Usuario
import zamudio.ramon.proyectogestorgastos.model.data.hashPassword
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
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
    private val sesion: SesionGuardada
) : ViewModel() {

    // ==========================================
    // SESIÓN
    // ==========================================
    // Si quedó una sesión guardada, la app entra directo sin pedir login
    private val _idUsuarioActual = MutableStateFlow(sesion.idUsuario)
    val idUsuarioActual: StateFlow<Int?> = _idUsuarioActual.asStateFlow()

    init {
        // Si el usuario guardado ya no existe (por ejemplo, se borró la base), se cierra la sesión
        _idUsuarioActual.value?.let { id ->
            viewModelScope.launch {
                if (repository.getUsuarioById(id) == null) cerrarSesion()
            }
        }
    }

    /** Usuario con sesión iniciada; se actualiza solo si cambia en Room. */
    val usuarioActual: StateFlow<Usuario?> = _idUsuarioActual
        .flatMapLatest { id -> if (id != null) repository.observarUsuario(id) else flowOf(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Devuelve null si entró, o el mensaje de error a mostrar. */
    fun iniciarSesion(correo: String, password: String, onResultado: (String?) -> Unit) {
        val correoLimpio = correo.trim().lowercase()
        if (correoLimpio.isBlank() || password.isBlank()) {
            onResultado("Ingresa tu correo y contraseña.")
            return
        }
        viewModelScope.launch {
            val usuario = repository.getUsuarioByCorreo(correoLimpio)
            if (usuario == null || usuario.passwordHash != hashPassword(password, correoLimpio)) {
                onResultado("Correo o contraseña incorrectos.")
            } else {
                _idUsuarioActual.value = usuario.id
                sesion.guardar(usuario.id)
                onResultado(null)
            }
        }
    }

    // Inicio con huella: se guarda qué usuario la activó en este teléfono
    private val _idUsuarioHuella = MutableStateFlow(sesion.idUsuarioHuella)
    val idUsuarioHuella: StateFlow<Int?> = _idUsuarioHuella.asStateFlow()

    // La huella está activa solo para el usuario que la activó
    val biometriaActiva: StateFlow<Boolean> = combine(_idUsuarioActual, _idUsuarioHuella) { actual, huella ->
        actual != null && actual == huella
    }.stateIn(viewModelScope, SharingStarted.Eagerly, sesion.idUsuario != null && sesion.idUsuario == sesion.idUsuarioHuella)

    fun cambiarBiometria(activa: Boolean) {
        val id = _idUsuarioActual.value ?: return
        val nuevo = if (activa) id else null
        sesion.idUsuarioHuella = nuevo
        _idUsuarioHuella.value = nuevo
    }

    //Entra con el usuario que activo la huella. Devuelve null si entro, o el mensaje de error
    fun iniciarSesionConHuella(onResultado: (String?) -> Unit) {
        val id = _idUsuarioHuella.value ?: return
        viewModelScope.launch {
            if (repository.getUsuarioById(id) == null) {
                // El usuario ya no existe, así que se quita la huella
                sesion.idUsuarioHuella = null
                _idUsuarioHuella.value = null
                onResultado("Esa cuenta ya no existe. Inicia sesión con tu correo.")
            } else {
                _idUsuarioActual.value = id
                sesion.guardar(id)
                onResultado(null)
            }
        }
    }

    fun cerrarSesion() {
        _idUsuarioActual.value = null
        sesion.borrar()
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
        viewModelScope.launch {
            if (repository.getUsuarioByCorreo(correoLimpio) != null) {
                onResultado("Ya existe una cuenta con ese correo.")
            } else {
                _borrador.value = _borrador.value.copy(
                    correo = correoLimpio,
                    fechaNacimiento = fechaNacimiento,
                    genero = genero
                )
                onResultado(null)
            }
        }
    }

    /** Paso 3: RegisterPasswordScreen. Crea el usuario en Room e inicia sesión. */
    fun registrarUsuario(password: String, onResultado: (String?) -> Unit) {
        val datos = _borrador.value
        if (datos.nombreCompleto.isBlank() || datos.correo.isBlank() || datos.fechaNacimiento == null) {
            onResultado("Faltan datos de los pasos anteriores.")
            return
        }
        viewModelScope.launch {
            if (repository.getUsuarioByCorreo(datos.correo) != null) {
                onResultado("Ya existe una cuenta con ese correo.")
                return@launch
            }
            val nuevoId = repository.insertUsuario(
                Usuario(
                    nombre = datos.nombreCompleto,
                    imgRes = R.drawable.profile_picture,
                    correo = datos.correo,
                    passwordHash = hashPassword(password, datos.correo),
                    fechaNacimiento = datos.fechaNacimiento,
                    genero = datos.genero
                )
            )
            _idUsuarioActual.value = nuevoId.toInt()
            sesion.guardar(nuevoId.toInt())
            _borrador.value = BorradorRegistro()
            onResultado(null)
        }
    }

    // ==========================================
    // USUARIOS Y TARJETAS
    // ==========================================

    val usuarios: StateFlow<List<Usuario>> = repository.allUsuarios
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Solo las tarjetas del usuario con sesión
    val tarjetas: StateFlow<List<TarjetaPago>> = _idUsuarioActual
        .flatMapLatest { id -> if (id != null) repository.getTarjetasDeUsuario(id) else flowOf(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun guardarUsuario(usuario: Usuario) {
        viewModelScope.launch {
            repository.insertUsuario(usuario)
        }
    }

    fun actualizarUsuario(usuario: Usuario) {
        viewModelScope.launch {
            repository.updateUsuario(usuario)
        }
    }

    fun eliminarUsuario(usuario: Usuario) {
        viewModelScope.launch {
            repository.deleteUsuario(usuario)
        }
    }

    fun guardarTarjeta(tarjeta: TarjetaPago) {
        val idUsuario = _idUsuarioActual.value ?: return
        viewModelScope.launch {
            repository.insertTarjeta(tarjeta.copy(idUsuario = idUsuario))
        }
    }

    fun actualizarTarjeta(tarjeta: TarjetaPago) {
        viewModelScope.launch {
            repository.updateTarjeta(tarjeta)
        }
    }

    fun eliminarTarjeta(tarjeta: TarjetaPago) {
        viewModelScope.launch {
            repository.deleteTarjeta(tarjeta)
        }
    }

    fun actualizarDatosPersonales(nombre: String, genero: String, fechaNacimiento: LocalDate?) {
        val usuario = usuarioActual.value ?: return
        viewModelScope.launch {
            repository.updateUsuario(usuario.copy(nombre = nombre, genero = genero, fechaNacimiento = fechaNacimiento))
        }
    }

    fun cambiarPassword(actual: String, nueva: String, onResultado: (String?) -> Unit) {
        val usuario = usuarioActual.value
        val correo = usuario?.correo
        if (usuario == null || correo == null) {
            onResultado("Vuelve a iniciar sesión.")
            return
        }
        if (usuario.passwordHash != hashPassword(actual, correo)) {
            onResultado("La contraseña actual no es correcta.")
            return
        }
        val errores = erroresPassword(nueva)
        if (errores.isNotEmpty()) {
            onResultado("La nueva contraseña necesita " + errores.joinToString(", ") + ".")
            return
        }
        viewModelScope.launch {
            repository.updateUsuario(usuario.copy(passwordHash = hashPassword(nueva, correo)))
            onResultado(null)
        }
    }

    fun cambiarFotoPerfil(path: String?){
        val id = _idUsuarioActual.value ?: return
        viewModelScope.launch {
            repository.cambiarFotoUsuario(id,path)
        }
    }
}