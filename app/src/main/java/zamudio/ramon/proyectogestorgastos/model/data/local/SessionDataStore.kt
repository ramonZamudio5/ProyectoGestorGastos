package zamudio.ramon.proyectogestorgastos.model.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sesion_usuario_prefs")

data class SesionUsuario(
    val usuarioUuid: String = "",
    val firebaseUid: String = "",
    val nombre: String = "",
    val correo: String = "",
    val fotoUrl: String? = null,
    val biometriaActiva: Boolean = false,
    val temaOscuro: Boolean = false,
    val genero: String = "",
    val fechaNacimiento: LocalDate? = null,
    val nombrePila: String = "",
    val apellidoPaterno: String = "",
    val apellidoMaterno: String = ""
){
    val estaAutenticado: Boolean
        get() {
            val firebaseUsuario = FirebaseAuth.getInstance().currentUser
            return firebaseUsuario != null &&
                    firebaseUsuario.uid == firebaseUid &&
                    firebaseUid.isNotBlank() &&
                    usuarioUuid.isNotBlank()
        }
}

class SessionDataStore(private val context: Context){

    private object Keys {
        val USUARIO_UUID = stringPreferencesKey("usuario_uuid")
        val FIREBASE_UID = stringPreferencesKey("firebase_uid")
        val NOMBRE = stringPreferencesKey("nombre")
        val CORREO = stringPreferencesKey("correo")
        val FOTO_URL = stringPreferencesKey("foto_url")
        val NOMBRE_PILA = stringPreferencesKey("nombre_pila")
        val APELLIDO_PATERNO = stringPreferencesKey("apellido_paterno")
        val APELLIDO_MATERNO = stringPreferencesKey("apellido_materno")
        val BIOMETRIA_ACTIVA = booleanPreferencesKey("biometria_activa")
        val TEMA_OSCURO = booleanPreferencesKey("tema_oscuro")

        val HUELLA_USUARIO_UUID = stringPreferencesKey("huella_usuario_uuid")
        fun claveUltimoSync(usuarioUuid: String) = longPreferencesKey("ultimo_sync_$usuarioUuid")
        val HUELLA_NOMBRE = stringPreferencesKey("huella_nombre")
        val HUELLA_IV = stringPreferencesKey("huella_credential_iv")
        val HUELLA_CIPHERTEXT = stringPreferencesKey("huella_credential_ciphertext")
    }

    private val firebaseAuthFlow: Flow<String?> = callbackFlow {
        val auth = FirebaseAuth.getInstance()
        val listener = FirebaseAuth.AuthStateListener { fireAuth ->
            trySend(fireAuth.currentUser?.uid)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    val sesionFlow: Flow<SesionUsuario> = combine(
        context.dataStore.data,
        firebaseAuthFlow
    ) { prefs, _ ->
        val uuid = prefs[Keys.USUARIO_UUID].orEmpty()
        val storedFirebaseUid = prefs[Keys.FIREBASE_UID].orEmpty()
        SesionUsuario(
            usuarioUuid = uuid,
            firebaseUid = storedFirebaseUid,
            nombre = prefs[Keys.NOMBRE].orEmpty(),
            correo = prefs[Keys.CORREO].orEmpty(),
            fotoUrl = prefs[Keys.FOTO_URL],
            biometriaActiva = prefs[Keys.BIOMETRIA_ACTIVA] ?: false,
            temaOscuro = prefs[Keys.TEMA_OSCURO] ?: false,
            genero = prefs[claveGenero(uuid)].orEmpty(),
            fechaNacimiento = prefs[claveFechaNacimiento(uuid)]?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            nombrePila = prefs[Keys.NOMBRE_PILA].orEmpty(),
            apellidoPaterno = prefs[Keys.APELLIDO_PATERNO].orEmpty(),
            apellidoMaterno = prefs[Keys.APELLIDO_MATERNO].orEmpty()
        )
    }.catch { exception ->
        if (exception is IOException) emit(SesionUsuario())
        else throw exception
    }

    private fun claveGenero(usuarioUuid: String) = stringPreferencesKey("genero_$usuarioUuid")

    private fun claveFechaNacimiento(usuarioUuid: String) = stringPreferencesKey("fecha_nacimiento_$usuarioUuid")

    suspend fun guardarGeneroYFechaNacimiento(usuarioUuid: String, genero: String, fechaNacimiento: LocalDate?) {
        if (usuarioUuid.isBlank()) return
        context.dataStore.edit { prefs ->
            if (genero.isNotBlank()) prefs[claveGenero(usuarioUuid)] = genero
            if (fechaNacimiento != null) prefs[claveFechaNacimiento(usuarioUuid)] = fechaNacimiento.toString()
        }
    }

    val temaOscuroFlow: Flow<Boolean> = sesionFlow.map { it.temaOscuro }

    val temaOscuroElegidoFlow: Flow<Boolean?> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences())
            else throw exception
        }
        .map { prefs -> prefs[Keys.TEMA_OSCURO] }

    val usuarioUuidFlow: Flow<String> = sesionFlow.map { it.usuarioUuid }

    //Guarda los datos después del login o registro a la api
    suspend fun guardarSesion(
        usuarioUuid: String,
        firebaseUid: String,
        nombre: String,
        correo: String,
        fotoUrl: String? = null,
        nombrePila: String? = null,
        apellidoPaterno: String? = null,
        apellidoMaterno: String? = null
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USUARIO_UUID] = usuarioUuid
            prefs[Keys.FIREBASE_UID] = firebaseUid
            prefs[Keys.NOMBRE] = nombre
            prefs[Keys.CORREO] = correo
            if (fotoUrl != null) prefs[Keys.FOTO_URL] = fotoUrl else prefs.remove(Keys.FOTO_URL)
            if (nombrePila != null) prefs[Keys.NOMBRE_PILA] = nombrePila
            if (apellidoPaterno != null) prefs[Keys.APELLIDO_PATERNO] = apellidoPaterno
            if (apellidoMaterno != null) prefs[Keys.APELLIDO_MATERNO] = apellidoMaterno

            // Si la biometría ya estaba vinculada a este usuario, actualizamos su nombre
            if (prefs[Keys.HUELLA_USUARIO_UUID] == usuarioUuid) {
                prefs[Keys.HUELLA_NOMBRE] = nombre
            }
        }
    }

    //actualiza el perfil local
    suspend fun actualizarPerfil(
        nombre: String,
        fotoUrl: String?,
        nombrePila: String? = null,
        apellidoPaterno: String? = null,
        apellidoMaterno: String? = null
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOMBRE] = nombre
            if (fotoUrl != null) prefs[Keys.FOTO_URL] = fotoUrl else prefs.remove(Keys.FOTO_URL)
            if (nombrePila != null) prefs[Keys.NOMBRE_PILA] = nombrePila
            if (apellidoPaterno != null) prefs[Keys.APELLIDO_PATERNO] = apellidoPaterno
            if (apellidoMaterno != null) prefs[Keys.APELLIDO_MATERNO] = apellidoMaterno

            val uuidActual = prefs[Keys.USUARIO_UUID]
            if (uuidActual != null && prefs[Keys.HUELLA_USUARIO_UUID] == uuidActual) {
                prefs[Keys.HUELLA_NOMBRE] = nombre
            }
        }
    }

    suspend fun guardarCredencialBiometrica(credencial: EncryptedBiometricCredential, nombre: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BIOMETRIA_ACTIVA] = true
            prefs[Keys.HUELLA_USUARIO_UUID] = credencial.usuarioUuid
            prefs[Keys.HUELLA_NOMBRE] = nombre
            prefs[Keys.HUELLA_IV] = credencial.iv
            prefs[Keys.HUELLA_CIPHERTEXT] = credencial.ciphertext
        }
    }

    suspend fun obtenerCredencialBiometrica(): EncryptedBiometricCredential? {
        val prefs = context.dataStore.data.first()
        if (prefs[Keys.BIOMETRIA_ACTIVA] != true) return null
        val uuid = prefs[Keys.HUELLA_USUARIO_UUID].orEmpty()
        val iv = prefs[Keys.HUELLA_IV].orEmpty()
        val ciphertext = prefs[Keys.HUELLA_CIPHERTEXT].orEmpty()
        return if (uuid.isNotBlank() && iv.isNotBlank() && ciphertext.isNotBlank()) {
            EncryptedBiometricCredential(uuid, iv, ciphertext)
        } else {
            null
        }
    }

    suspend fun eliminarCredencialBiometrica() {
        context.dataStore.edit { prefs ->
            prefs[Keys.BIOMETRIA_ACTIVA] = false
            prefs.remove(Keys.HUELLA_USUARIO_UUID)
            prefs.remove(Keys.HUELLA_NOMBRE)
            prefs.remove(Keys.HUELLA_IV)
            prefs.remove(Keys.HUELLA_CIPHERTEXT)
        }
    }

    suspend fun cambiarTemaOscuro(oscuro: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TEMA_OSCURO] = oscuro
        }
    }

    // retorna el uuid del usuario vinculado a la huella en el dispositivo
    suspend fun obtenerUsuarioHuella(): Pair<String, String>? {
        val prefs = context.dataStore.data.first()
        val uuid = prefs[Keys.HUELLA_USUARIO_UUID]
        val nombre = prefs[Keys.HUELLA_NOMBRE]
        val iv = prefs[Keys.HUELLA_IV]
        val ciphertext = prefs[Keys.HUELLA_CIPHERTEXT]
        return if (prefs[Keys.BIOMETRIA_ACTIVA] == true &&
            !uuid.isNullOrBlank() && !iv.isNullOrBlank() && !ciphertext.isNullOrBlank()
        ) uuid to nombre.orEmpty() else null
    }

    suspend fun obtenerUuidActual(): String? =
        context.dataStore.data.first()[Keys.USUARIO_UUID]?.takeIf { it.isNotBlank() }

    suspend fun obtenerUltimoSync(usuarioUuid: String): Long? =
        context.dataStore.data.first()[Keys.claveUltimoSync(usuarioUuid)]

    suspend fun guardarUltimoSync(usuarioUuid: String, momento: Long) {
        context.dataStore.edit { prefs -> prefs[Keys.claveUltimoSync(usuarioUuid)] = momento }
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.USUARIO_UUID)
            prefs.remove(Keys.FIREBASE_UID)
            prefs.remove(Keys.NOMBRE)
            prefs.remove(Keys.CORREO)
            prefs.remove(Keys.FOTO_URL)
            prefs.remove(Keys.NOMBRE_PILA)
            prefs.remove(Keys.APELLIDO_PATERNO)
            prefs.remove(Keys.APELLIDO_MATERNO)
        }
    }

}
