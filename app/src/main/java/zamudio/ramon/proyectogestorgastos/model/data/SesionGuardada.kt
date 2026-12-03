package zamudio.ramon.proyectogestorgastos.model.data

import android.content.Context

/** Guarda el id del usuario con sesión para no pedir login cada vez que se abre la app. */
class SesionGuardada(context: Context) {
    private val prefs = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    val idUsuario: Int?
        get() = prefs.getInt(CLAVE_ID, -1).takeIf { it != -1 }

    fun guardar(idUsuario: Int) {
        prefs.edit().putInt(CLAVE_ID, idUsuario).apply()
    }

    fun borrar() {
        prefs.edit().remove(CLAVE_ID).apply()
    }

    // Usuario que activo la huella en este teléfono (null = nadie)
    // No se borra al cerrar sesion para poder entrar con huella desde el login
    var idUsuarioHuella: Int?
        get() = prefs.getInt(CLAVE_HUELLA, -1).takeIf { it != -1 }
        set(valor) {
            if (valor == null) prefs.edit().remove(CLAVE_HUELLA).apply()
            else prefs.edit().putInt(CLAVE_HUELLA, valor).apply()
        }

    private companion object {
        const val CLAVE_ID = "idUsuario"
        const val CLAVE_HUELLA = "idUsuarioHuella"
    }
}
