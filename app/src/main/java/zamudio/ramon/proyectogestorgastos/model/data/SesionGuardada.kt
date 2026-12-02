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

    private companion object {
        const val CLAVE_ID = "idUsuario"
    }
}
