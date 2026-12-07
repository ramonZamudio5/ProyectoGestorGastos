package zamudio.ramon.proyectogestorgastos.model.data.repository

import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.remote.GruposApi
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.CrearGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.ActualizarGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.AgregarMiembroRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.GastoGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.RegistrarLiquidacionRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.UnirseGrupoRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.GrupoResponse
import java.io.IOException

sealed interface ResultadoGrupoRemoto {
    data class Exito(val grupo: GrupoResponse) : ResultadoGrupoRemoto
    data class Fallo(val mensaje: String, val sinConexion: Boolean) : ResultadoGrupoRemoto
}

sealed interface ResultadoOperacionGrupo {
    data object Exito : ResultadoOperacionGrupo
    data class Fallo(val mensaje: String, val sinConexion: Boolean) : ResultadoOperacionGrupo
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

    suspend fun obtenerDetalle(grupoId: String) = try {
        val respuesta = gruposApi.detalle(grupoId)
        if (respuesta.isSuccessful && respuesta.body() != null) {
            respuesta.body()
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }

    suspend fun actualizar(grupo: Grupo): ResultadoOperacionGrupo = operar {
        gruposApi.actualizar(
            grupo.uuid,
            ActualizarGrupoRequest(
                nombre = grupo.nombre,
                descripcion = grupo.descripcion.ifBlank { null },
                tipo = grupo.tipoGrupo,
                presupuestoGrupo = grupo.presupuestoGrupo,
                fotoUrl = grupo.fotoUrl
            )
        )
    }

    suspend fun eliminar(grupoId: String): ResultadoOperacionGrupo = operar {
        gruposApi.eliminar(grupoId)
    }

    suspend fun agregarMiembro(
        grupoId: String,
        idMiembro: String,
        nombreMostrar: String
    ): ResultadoOperacionGrupo = operar {
        gruposApi.agregarMiembro(grupoId, AgregarMiembroRequest(idMiembro, nombreMostrar))
    }

    suspend fun eliminarMiembro(
        grupoId: String,
        miembroId: String
    ): ResultadoOperacionGrupo = operar {
        gruposApi.eliminarMiembro(grupoId, miembroId)
    }

    suspend fun registrarGasto(
        grupoId: String,
        request: GastoGrupoRequest
    ): ResultadoOperacionGrupo = operar {
        gruposApi.registrarGasto(grupoId, request)
    }

    suspend fun registrarLiquidacion(
        grupoId: String,
        request: RegistrarLiquidacionRequest
    ): ResultadoOperacionGrupo = operar {
        gruposApi.registrarLiquidacion(grupoId, request)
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

    private suspend fun operar(
        bloque: suspend () -> retrofit2.Response<*>
    ): ResultadoOperacionGrupo = try {
        val respuesta = bloque()
        if (respuesta.isSuccessful) {
            ResultadoOperacionGrupo.Exito
        } else {
            ResultadoOperacionGrupo.Fallo(mensajeSegunCodigo(respuesta.code()), sinConexion = false)
        }
    } catch (e: IOException) {
        ResultadoOperacionGrupo.Fallo("Sin conexión con el servidor", sinConexion = true)
    } catch (e: Exception) {
        ResultadoOperacionGrupo.Fallo(e.message ?: "Error al contactar el servidor", sinConexion = false)
    }

    private fun mensajeSegunCodigo(codigo: Int): String = when (codigo) {
        401 -> "Tu sesión expiró, vuelve a iniciar sesión"
        403 -> "No perteneces a este grupo"
        404 -> "No existe un grupo con ese código"
        409 -> "Ese grupo ya existe en el servidor"
        else -> "El servidor respondió $codigo"
    }
}
