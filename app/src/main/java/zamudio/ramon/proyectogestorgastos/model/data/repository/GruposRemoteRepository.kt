package zamudio.ramon.proyectogestorgastos.model.data.repository

import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.remote.GruposApi
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.CrearGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.UnirseGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.GrupoResponse
import java.io.IOException

sealed interface ResultadoGrupoRemoto {
    data class Exito(val grupo: GrupoResponse) : ResultadoGrupoRemoto
    data class Fallo(val mensaje: String, val sinConexion: Boolean) : ResultadoGrupoRemoto
}

class GruposRemoteRepository(private val gruposApi: GruposApi) {

    suspend fun crear(grupo: Grupo): ResultadoGrupoRemoto = llamar {
        gruposApi.crear(
            CrearGrupoRequest(
                id = grupo.uuid,
                nombre = grupo.nombre,
                descripcion = grupo.descripcion.ifBlank { null },
                tipo = grupo.tipoGrupo,
                presupuestoGrupo = grupo.presupuestoGrupo,
                fotoUrl = grupo.fotoUrl
            )
        )
    }

    suspend fun unirse(codigo: String): ResultadoGrupoRemoto = llamar {
        gruposApi.unirse(UnirseGrupoRequest(codigo.trim().uppercase()))
    }

    private suspend fun llamar(
        bloque: suspend () -> retrofit2.Response<GrupoResponse>
    ): ResultadoGrupoRemoto = try {
        val respuesta = bloque()
        val cuerpo = respuesta.body()
        if (respuesta.isSuccessful && cuerpo != null) {
            ResultadoGrupoRemoto.Exito(cuerpo)
        } else {
            ResultadoGrupoRemoto.Fallo(mensajeSegunCodigo(respuesta.code()), sinConexion = false)
        }
    } catch (e: IOException) {
        ResultadoGrupoRemoto.Fallo("Sin conexión con el servidor", sinConexion = true)
    } catch (e: Exception) {
        ResultadoGrupoRemoto.Fallo(e.message ?: "Error al contactar el servidor", sinConexion = false)
    }

    private fun mensajeSegunCodigo(codigo: Int): String = when (codigo) {
        401 -> "Tu sesión expiró, vuelve a iniciar sesión"
        403 -> "No perteneces a este grupo"
        404 -> "No existe un grupo con ese código"
        409 -> "Ese grupo ya existe en el servidor"
        else -> "El servidor respondió $codigo"
    }
}
