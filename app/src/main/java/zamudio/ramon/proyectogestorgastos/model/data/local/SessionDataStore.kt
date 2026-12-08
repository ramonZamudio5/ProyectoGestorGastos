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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sesion_usuario_prefs")

data class SesionUsuario(
    val token: String = "",
    val usuarioUuid: String = "",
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
        get() = token.isNotBlank() && usuarioUuid.isNotBlank()
}

class SessionDataStore(private val context: Context){

    companion object {
        const val TOKEN_BIOMETRICO_LOCAL = "token_biometrico_local"
    }

    private object Keys {
        val TOKEN = stringPreferencesKey("auth_token")
        val USUARIO_UUID = stringPreferencesKey("usuario_uuid")
        val NOMBRE = stringPreferencesKey("nombre")
        val CORREO = stringPreferencesKey("correo")
        val FOTO_URL = stringPreferencesKey("foto_url")
        val NOMBRE_PILA = stringPreferencesKey("nombre_pila")
        val APELLIDO_PATERNO = stringPreferencesKey("apellido_paterno")
        val APELLIDO_MATERNO = stringPreferencesKey("apellido_materno")
        val BIOMETRIA_ACTIVA = booleanPreferencesKey("biometria_activa")
        val TEMA_OSCURO = booleanPreferencesKey("tema_oscuro")

        /*
        Voy a explicarlo de q mejor esto por si no la entienden, solo sirve para recordar que cuenta abrir con la biometría
         */
        val HUELLA_USUARIO_UUID = stringPreferencesKey("huella_usuario_uuid")
        fun claveUltimoSync(usuarioUuid: String) = longPreferencesKey("ultimo_sync_$usuarioUuid")
        val HUELLA_NOMBRE = stringPreferencesKey("huella_nombre")
    }

    val sesionFlow: Flow<SesionUsuario> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences())
            else throw exception
        }
        .map { prefs ->
            val uuid = prefs[Keys.USUARIO_UUID].orEmpty()
            SesionUsuario(
                token = prefs[Keys.TOKEN].orEmpty(),
                usuarioUuid = uuid,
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
        token: String,
        usuarioUuid: String,
        nombre: String,
        correo: String,
        fotoUrl: String? = null,
        nombrePila: String? = null,
        apellidoPaterno: String? = null,
        apellidoMaterno: String? = null
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.USUARIO_UUID] = usuarioUuid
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

    //activa o desactiva la biometria
    suspend fun configurarBiometria(activa: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BIOMETRIA_ACTIVA] = activa
            if (activa) {
                val uuid = prefs[Keys.USUARIO_UUID]
                val nombre = prefs[Keys.NOMBRE]
                if (!uuid.isNullOrBlank()) {
                    prefs[Keys.HUELLA_USUARIO_UUID] = uuid
                    prefs[Keys.HUELLA_NOMBRE] = nombre.orEmpty()
                }
            } else {
                prefs.remove(Keys.HUELLA_USUARIO_UUID)
                prefs.remove(Keys.HUELLA_NOMBRE)
            }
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
        return if (!uuid.isNullOrBlank()) uuid to nombre.orEmpty() else null
    }

    suspend fun obtenerTokenActual(): String? =
        context.dataStore.data.first()[Keys.TOKEN]?.takeIf { it.isNotBlank() }

    suspend fun obtenerUuidActual(): String? =
        context.dataStore.data.first()[Keys.USUARIO_UUID]?.takeIf { it.isNotBlank() }

    //cierra la sesion, borra el jwt, deja la huella usuario uuid y el tema oscuro para cuando vuelva a iniciar sesion con la cuenta
    suspend fun obtenerUltimoSync(usuarioUuid: String): Long? =
        context.dataStore.data.first()[Keys.claveUltimoSync(usuarioUuid)]

    suspend fun guardarUltimoSync(usuarioUuid: String, momento: Long) {
        context.dataStore.edit { prefs -> prefs[Keys.claveUltimoSync(usuarioUuid)] = momento }
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.TOKEN)
            prefs.remove(Keys.USUARIO_UUID)
            prefs.remove(Keys.NOMBRE)
            prefs.remove(Keys.CORREO)
            prefs.remove(Keys.FOTO_URL)
            prefs.remove(Keys.NOMBRE_PILA)
            prefs.remove(Keys.APELLIDO_PATERNO)
            prefs.remove(Keys.APELLIDO_MATERNO)
        }
    }

}
