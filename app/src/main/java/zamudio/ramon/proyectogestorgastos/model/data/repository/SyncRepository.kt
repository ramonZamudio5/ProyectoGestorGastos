package zamudio.ramon.proyectogestorgastos.model.data.repository

import android.content.Context
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.ConfiguracionPresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.GastoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.LimitePresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.TarjetaPagoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.LimitePresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.local.SessionDataStore
import zamudio.ramon.proyectogestorgastos.model.data.local.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.model.data.mappers.toDto
import zamudio.ramon.proyectogestorgastos.model.data.mappers.toEntity
import zamudio.ramon.proyectogestorgastos.model.data.remote.ArchivosApi
import zamudio.ramon.proyectogestorgastos.model.data.remote.SyncApi
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.ConfiguracionDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.GastoDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.LimiteDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.TarjetaDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request.SyncRequest
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response.SyncResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface ResultadoSync {
    data class Exito(val subidos: Int, val bajados: Int) : ResultadoSync
    data object SinSesion : ResultadoSync
    data class Fallo(val mensaje: String, val reintentable: Boolean) : ResultadoSync
}

class SyncRepository(
    private val context: Context,
    private val syncApi: SyncApi,
    private val archivosApi: ArchivosApi,
    private val sesion: SessionDataStore,
    private val gastoDao: GastoDao,
    private val tarjetaPagoDao: TarjetaPagoDao,
    private val limitePresupuestoDao: LimitePresupuestoDao,
    private val configuracionPresupuestoDao: ConfiguracionPresupuestoDao
) {

    private companion object {
        val syncMutex = Mutex()
    }

    suspend fun sincronizar(): ResultadoSync = syncMutex.withLock {
        val usuarioUuid = sesion.obtenerUuidActual()
        val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (usuarioUuid.isNullOrBlank() || firebaseUser == null) {
            return@withLock ResultadoSync.SinSesion
        }

        try {
            val peticion = construirPeticion(usuarioUuid)
            val respuesta = syncApi.empujar(peticion)
            val cuerpo = respuesta.body()

            if (!respuesta.isSuccessful || cuerpo == null) {
                val codigo = respuesta.code()
                val reintentable = codigo == 408 || codigo == 429 || codigo >= 500
                return@withLock ResultadoSync.Fallo(
                    mensaje = "El servidor respondió $codigo",
                    reintentable = reintentable
                )
            }

            val hayConflicto = marcarComoSincronizado(peticion, usuarioUuid, cuerpo)
            val bajados = aplicar(cuerpo, usuarioUuid)
            sesion.guardarUltimoSync(usuarioUuid, cuerpo.servidorEn)

            if (hayConflicto) {
                ResultadoSync.Fallo("Se reintentará sincronizar los cambios locales", reintentable = true)
            } else {
                ResultadoSync.Exito(subidos = contar(peticion), bajados = bajados)
            }
        } catch (e: ErrorHttpSync) {
            val reintentable = e.codigo == 408 || e.codigo == 429 || e.codigo >= 500
            ResultadoSync.Fallo("El servidor respondió ${e.codigo} ${e.operacion}", reintentable)
        } catch (e: IOException) {
            ResultadoSync.Fallo("Sin conexión con el servidor", reintentable = true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ResultadoSync.Fallo(e.message ?: "Error al sincronizar", reintentable = false)
        }
    }

    private suspend fun construirPeticion(usuarioUuid: String): SyncRequest {
        subirComprobantesPendientes(usuarioUuid)

        val gastos = gastoDao.getNoSincronizados()
            .filter { it.usuarioUuid == usuarioUuid && it.idGrupo == null }
            .map { gasto ->
                gasto.toDto(gasto.idTarjetaPago?.let { tarjetaPagoDao.getTarjetaById(it)?.uuid })
            }

        val tarjetas = tarjetaPagoDao.getNoSincronizadas()
            .filter { it.usuarioUuid == usuarioUuid }
            .map { it.toDto() }

        val limites = limitePresupuestoDao.getNoSincronizados()
            .filter { it.usuarioUuid == usuarioUuid }
            .map { it.toDto() }

        val configuracion = configuracionPresupuestoDao.getNoSincronizadas()
            .firstOrNull { it.usuarioUuid == usuarioUuid }
            ?.toDto()

        return SyncRequest(gastos, tarjetas, limites, configuracion)
    }

    private suspend fun subirComprobantesPendientes(usuarioUuid: String) {
        gastoDao.getComprobantesPendientes(usuarioUuid).forEach { gasto ->
            val path = gasto.comprobantePath ?: return@forEach
            val archivo = ImagenesLocales.obtenerArchivoParaSubir(path)
                ?: throw IllegalStateException("No se encontró el comprobante local del gasto ${gasto.nombre}")
            val parte = MultipartBody.Part.createFormData(
                "archivo",
                "${gasto.uuid}.jpg",
                archivo.asRequestBody("image/jpeg".toMediaType())
            )
            val respuesta = archivosApi.subirComprobante(gasto.uuid, parte)
            if (!respuesta.isSuccessful) {
                throw ErrorHttpSync(respuesta.code(), "al subir el comprobante")
            }
            val url = respuesta.body()?.url
                ?: throw IOException("La API no devolvió la ruta del comprobante")

            gastoDao.guardarUrlComprobanteSubido(
                uuid = gasto.uuid,
                comprobantePath = path,
                url = url,
                updatedAt = maxOf(System.currentTimeMillis(), gasto.updatedAt + 1L)
            )
        }
    }

    private suspend fun marcarComoSincronizado(
        peticion: SyncRequest,
        usuarioUuid: String,
        respuesta: SyncResponse
    ): Boolean {
        var hayConflicto = false

        peticion.gastos.forEach { gasto ->
            val remoto = if (gasto.eliminado) {
                respuesta.gastos.firstOrNull { it.id == gasto.id }
            } else {
                null
            }
            if (gasto.eliminado && remoto?.eliminado != true) {
                hayConflicto = true
                gastoDao.reintentarTrasConflicto(
                    gasto.id,
                    siguienteActualizacion(remoto?.actualizadoEn)
                )
            } else {
                gasto.actualizadoEn?.let { gastoDao.marcarSincronizado(gasto.id, it) }
            }
        }
        peticion.tarjetas.forEach { tarjeta ->
            val remoto = respuesta.tarjetas.firstOrNull { it.id == tarjeta.id }
            if (remoto != null && mismoContenido(tarjeta, remoto)) {
                tarjeta.actualizadoEn?.let { tarjetaPagoDao.marcarSincronizada(tarjeta.id, it) }
            } else {
                hayConflicto = true
                tarjetaPagoDao.reintentarTrasConflicto(
                    tarjeta.id,
                    siguienteActualizacion(remoto?.actualizadoEn)
                )
            }
        }
        peticion.limites.forEach { limite ->
            val remoto = respuesta.limites.firstOrNull { it.id == limite.id }
                ?: respuesta.limites.firstOrNull { it.categoria == limite.categoria }
            if (remoto != null && mismoContenido(limite, remoto)) {
                limite.actualizadoEn?.let { limitePresupuestoDao.marcarSincronizado(limite.id, it) }
            } else {
                hayConflicto = true
                limitePresupuestoDao.reintentarTrasConflicto(
                    limite.id,
                    siguienteActualizacion(remoto?.actualizadoEn)
                )
            }
        }

        peticion.configuracion?.let { configuracion ->
            val remoto = respuesta.configuracion
            if (remoto != null && mismoContenido(configuracion, remoto)) {
                configuracion.actualizadoEn?.let {
                    configuracionPresupuestoDao.marcarSincronizada(usuarioUuid, it)
                }
            } else {
                hayConflicto = true
                configuracionPresupuestoDao.reintentarTrasConflicto(
                    usuarioUuid,
                    siguienteActualizacion(remoto?.actualizadoEn)
                )
            }
        }

        return hayConflicto
    }

    private suspend fun aplicar(respuesta: SyncResponse, usuarioUuid: String): Int {
        var aplicados = 0

        respuesta.tarjetas.forEach { dto ->
            val local = tarjetaPagoDao.getTarjetaByUuid(dto.id)
            if (local == null || (local.sincronizado && esMasNuevo(dto.actualizadoEn, local.updatedAt))) {
                guardarTarjeta(dto, local, usuarioUuid)
                aplicados++
            }
        }

        respuesta.limites.forEach { dto ->
            val local = limitePresupuestoDao.getLimiteByUuid(dto.id)
                ?: limitePresupuestoDao.getLimiteByUsuarioYCategoria(usuarioUuid, dto.categoria)
            if (local == null || (local.sincronizado && esMasNuevo(dto.actualizadoEn, local.updatedAt))) {
                guardarLimite(dto, local, usuarioUuid)
                aplicados++
            }
        }

        respuesta.gastos.forEach { dto ->
            val local = gastoDao.getGastoByUuid(dto.id)
            if (local == null || (local.sincronizado && esMasNuevo(dto.actualizadoEn, local.updatedAt))) {
                guardarGasto(dto, local, usuarioUuid)
                aplicados++
            }
        }

        respuesta.configuracion?.let { dto ->
            val local = configuracionPresupuestoDao.obtenerPorUsuario(usuarioUuid)
            if (local == null || (local.sincronizado && esMasNuevo(dto.actualizadoEn, local.updatedAt))) {
                guardarConfiguracion(dto, usuarioUuid)
                aplicados++
            }
        }

        return aplicados
    }

    private suspend fun guardarTarjeta(dto: TarjetaDto, local: TarjetaPago?, usuarioUuid: String) {
        val actualizada = dto.toEntity(usuarioUuid, local)
        if (local == null) tarjetaPagoDao.insertTarjeta(actualizada)
        else tarjetaPagoDao.updateTarjeta(actualizada)
    }

    private suspend fun guardarLimite(dto: LimiteDto, local: LimitePresupuesto?, usuarioUuid: String) {
        val actualizado = dto.toEntity(usuarioUuid, local)
        if (local == null) limitePresupuestoDao.insertar(actualizado)
        else limitePresupuestoDao.actualizar(actualizado)
    }

    private suspend fun guardarGasto(dto: GastoDto, local: Gasto?, usuarioUuid: String) {
        val idTarjeta = dto.tarjetaPagoId?.let { tarjetaPagoDao.getTarjetaByUuid(it)?.id }
        val rutaLocalAnterior = local?.comprobantePath
        val comprobantePath = when {
            dto.eliminado || (dto.comprobanteUrl.isNullOrBlank() && local?.comprobanteUrl != null) -> null
            dto.comprobanteUrl.isNullOrBlank() -> local?.comprobantePath
            local?.comprobanteUrl == dto.comprobanteUrl &&
                ImagenesLocales.obtenerArchivoParaSubir(local.comprobantePath) != null -> local.comprobantePath
            else -> descargarComprobante(dto.id, dto.comprobanteUrl!!.substringAfterLast('/'))
        }
        val actualizado = dto.toEntity(usuarioUuid, local, idTarjeta, comprobantePath)
        if (local == null) gastoDao.insertGasto(actualizado)
        else gastoDao.updateGasto(actualizado)
        if (rutaLocalAnterior != comprobantePath) {
            ImagenesLocales.borrar(rutaLocalAnterior)
        }
    }

    private suspend fun descargarComprobante(gastoUuid: String, versionId: String): String? {
        val respuesta = archivosApi.obtenerComprobante(gastoUuid, versionId)
        if (respuesta.code() == 404) return null
        if (!respuesta.isSuccessful) throw ErrorHttpSync(respuesta.code(), "al descargar el comprobante")
        val body = respuesta.body()
            ?: throw IOException("La API devolvió vacío el comprobante")
        val bytes = withContext(Dispatchers.IO) { body.bytes() }
        return ImagenesLocales.guardarDesdeBytes(context, bytes)
            ?: throw IOException("No se pudo guardar el comprobante descargado")
    }

    private suspend fun guardarConfiguracion(dto: ConfiguracionDto, usuarioUuid: String) {
        configuracionPresupuestoDao.guardar(dto.toEntity(usuarioUuid))
    }

    private fun esMasNuevo(remoto: Long?, local: Long): Boolean =
        remoto != null && remoto > local

    private fun siguienteActualizacion(remota: Long?): Long =
        maxOf(System.currentTimeMillis(), remota ?: 0L) + 1L

    private fun mismoContenido(local: LimiteDto, remoto: LimiteDto): Boolean =
        local.categoria == remoto.categoria &&
            local.limite == remoto.limite &&
            local.eliminado == remoto.eliminado

    private fun mismoContenido(local: TarjetaDto, remoto: TarjetaDto): Boolean =
        local.banco == remoto.banco &&
            local.alias == remoto.alias &&
            local.titular == remoto.titular &&
            local.ultimosCuatroDigitos == remoto.ultimosCuatroDigitos &&
            local.eliminado == remoto.eliminado

    private fun mismoContenido(local: ConfiguracionDto, remoto: ConfiguracionDto): Boolean =
        local.ingresoMensual == remoto.ingresoMensual &&
            local.gastosFijos == remoto.gastosFijos &&
            local.alertaActiva == remoto.alertaActiva &&
            local.porcentajeAlerta == remoto.porcentajeAlerta &&
            local.modoCantidadFija == remoto.modoCantidadFija

    private fun contar(peticion: SyncRequest): Int =
        peticion.gastos.size +
            peticion.tarjetas.size +
            peticion.limites.size +
            (if (peticion.configuracion != null) 1 else 0)

    private class ErrorHttpSync(val codigo: Int, val operacion: String) : Exception()
}
