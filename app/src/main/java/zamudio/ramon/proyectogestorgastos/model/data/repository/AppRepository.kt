package zamudio.ramon.proyectogestorgastos.model.data.repository

import java.time.LocalDate
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.MetodoPagoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Liquidacion
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.LiquidacionDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import zamudio.ramon.proyectogestorgastos.model.data.local.ImagenesLocales
import kotlin.math.roundToLong
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.ConfiguracionPresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.LimitePresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.DeudaGrupoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.GastoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.GrupoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.TarjetaPagoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.domain.CategoriaPresupuestoUsuario
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.LimitePresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GastoDetalle
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GrupoCompleto

class AppRepository(
    private val limitePresupuestoDao: LimitePresupuestoDao,
    private val tarjetaPagoDao: TarjetaPagoDao,
    private val gastoDao: GastoDao,
    private val grupoDao: GrupoDao,
    private val deudaGrupoDao: DeudaGrupoDao,
    private val configuracionDao: ConfiguracionPresupuestoDao,
    private val liquidacionDao: LiquidacionDao
) {
    private val configuracionWriteMutex = Mutex()

    // ==========================================
    // CONFIGURACIÓN DEL PRESUPUESTO
    // ==========================================
    suspend fun prepararDatosDeUsuario(usuarioUuid: String) {
        limitePresupuestoDao.insertarTodos(
            CategoriaPresupuesto.entries.map {
                LimitePresupuesto(
                    usuarioUuid = usuarioUuid,
                    categoria = it,
                    limite = 0.0
                )
            }
        )
        configuracionDao.insertarSiNoExiste(
            ConfiguracionPresupuesto(usuarioUuid = usuarioUuid)
        )
    }

    fun configuracionPresupuesto(usuarioUuid: String): Flow<ConfiguracionPresupuesto> =
    configuracionDao.observar(usuarioUuid).map {
        it ?: ConfiguracionPresupuesto(usuarioUuid = usuarioUuid)
    }

    suspend fun guardarConfiguracionPresupuesto(configuracion: ConfiguracionPresupuesto) {
        configuracionWriteMutex.withLock {
            val guardada = configuracionDao.obtenerPorUsuario(configuracion.usuarioUuid)
            configuracionDao.guardar(
                configuracion.copy(
                    sincronizado = false,
                    updatedAt = maxOf(System.currentTimeMillis(), (guardada?.updatedAt ?: 0L) + 1L)
                )
            )
        }
    }

    fun getCategoriasDeUsuario(usuarioUuid: String): Flow<List<CategoriaPresupuestoUsuario>> =
        combine(
            limitePresupuestoDao.observarDeUsuario(usuarioUuid),
            gastoDao.getMovimientosDetalleDeUsuario(usuarioUuid)
        ) { limites, movimientosDetalle ->
            val mesActual = java.time.YearMonth.now()
            val gastadoPorCategoria = movimientosDetalle.asSequence()
                .map { it.gasto }
                .filter { !it.esIngreso && it.idGrupo == null && java.time.YearMonth.from(it.fecha) == mesActual }
                .groupBy { it.categoriaPresupuesto }
                .mapValues { (_, gastos) -> gastos.sumOf { it.cantidad } }

            val limitesPorCategoria = limites.associateBy { it.categoria }

            CategoriaPresupuesto.entries.map { categoria ->
                CategoriaPresupuestoUsuario(
                    categoria = categoria,
                    limite = limitesPorCategoria[categoria]?.limite ?: 0.0,
                    gastado = gastadoPorCategoria[categoria] ?: 0.0
                )
            }
        }

    suspend fun actualizarLimiteCategoria(
        usuarioUuid: String,
        categoria: CategoriaPresupuesto,
        limite: Double
    ) {
        limitePresupuestoDao.actualizarLimite(
            usuarioUuid = usuarioUuid,
            categoria = categoria,
            limite = limite.coerceAtLeast(0.0)
        )
    }

    // ==========================================
    // 2. TARJETAS DE PAGO
    // ==========================================
    fun getTarjetasDeUsuario(usuarioUuid: String): Flow<List<TarjetaPago>> =
        tarjetaPagoDao.getTarjetasDeUsuario(usuarioUuid)

    suspend fun insertTarjeta(tarjeta: TarjetaPago): Long {
        return tarjetaPagoDao.insertTarjeta(
            tarjeta.copy(
                sincronizado = false,
                updatedAt = System.currentTimeMillis(),
                eliminado = false
            )
        )
    }

    suspend fun updateTarjeta(tarjeta: TarjetaPago) {
        val existente = tarjetaPagoDao.getTarjetaById(tarjeta.id)
        tarjetaPagoDao.updateTarjeta(
            tarjeta.copy(
                sincronizado = false,
                updatedAt = maxOf(
                    System.currentTimeMillis(),
                    (existente?.updatedAt ?: tarjeta.updatedAt) + 1L
                )
            )
        )
    }

    suspend fun deleteTarjeta(tarjeta: TarjetaPago) {
        tarjetaPagoDao.deleteTarjeta(tarjeta.id)
    }

    suspend fun getTarjetaById(id: Int): TarjetaPago? {
        return tarjetaPagoDao.getTarjetaById(id)
    }

    // ==========================================
    // 3. GASTOS
    // ==========================================
    fun getMovimientosDetalleDeUsuario(usuarioUuid: String): Flow<List<GastoDetalle>> =
        gastoDao.getMovimientosDetalleDeUsuario(usuarioUuid)

    suspend fun registrarMovimientoPersonal(
        gasto: Gasto,
        categoria: CategoriaPresupuesto,
        usuarioUuid: String
    ): Long {
        return gastoDao.insertGasto(
            gasto.copy(
                usuarioUuid = usuarioUuid,
                idGrupo = null,
                idMiembroPagador = null,
                categoriaPresupuesto = categoria,
                sincronizado = false,
                updatedAt = System.currentTimeMillis(),
                eliminado = false
            )
        )
    }

    fun getGastosByGrupo(idGrupo: Int): Flow<List<Gasto>> {
        return gastoDao.getGastosByGrupo(idGrupo)
    }

    suspend fun registrarGastoDeGrupo(
        gasto: Gasto,
        idGrupo: Int,
        idMiembroPagador: Int,
        idsMiembros: List<Int>
    ): Long {
        val ahora = System.currentTimeMillis()
        val idGasto = gastoDao.insertGasto(
            gasto.copy(
                idGrupo = idGrupo,
                idMiembroPagador = idMiembroPagador,
                esIngreso = false,
                sincronizado = false,
                updatedAt = ahora,
                eliminado = false
            )
        ).toInt()

        if (idsMiembros.isNotEmpty()) {
            val totalCentavos = (gasto.cantidad * 100).roundToLong()
            val base = totalCentavos / idsMiembros.size
            val sobrante = (totalCentavos % idsMiembros.size).toInt()

            val deudas = idsMiembros.mapIndexedNotNull { index, idMiembro ->
                val parte = base + if (index < sobrante) 1 else 0
                if (idMiembro != idMiembroPagador && parte > 0) {
                    DeudaGrupo(
                        idGasto = idGasto,
                        idGrupo = idGrupo,
                        idMiembroDeudor = idMiembro,
                        idMiembroAcreedor = idMiembroPagador,
                        monto = parte / 100.0,
                        saldada = false,
                        sincronizado = false,
                        updatedAt = ahora,
                        eliminado = false
                    )
                } else {
                    null
                }
            }
            if (deudas.isNotEmpty()) {
                deudaGrupoDao.insertDeudas(deudas)
            }
        }
        return idGasto.toLong()
    }

    suspend fun updateGasto(gasto: Gasto) {
        gastoDao.updateGasto(
            gasto.copy(
                sincronizado = false,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun editarMovimientoPersonal(nuevo: Gasto) {
        val anterior = gastoDao.getGastoById(nuevo.id) ?: return
        val actualizado = nuevo.copy(
            idGrupo = null,
            idMiembroPagador = null,
            usuarioUuid = anterior.usuarioUuid,
            uuid = anterior.uuid,
            comprobanteUrl = if (nuevo.comprobantePath == anterior.comprobantePath) anterior.comprobanteUrl else null,
            sincronizado = false,
            updatedAt = System.currentTimeMillis()
        )
        gastoDao.updateGasto(actualizado)
        if (anterior.comprobantePath != actualizado.comprobantePath) {
            ImagenesLocales.borrar(anterior.comprobantePath)
        }
    }

    suspend fun eliminarMovimientoPersonal(gasto: Gasto) {
        deleteGasto(gasto)
    }

    suspend fun deleteGasto(gasto: Gasto) {
        val ahora = System.currentTimeMillis()
        gastoDao.deleteGasto(gasto.id, ahora)
        if (gasto.idGrupo != null) {
            deudaGrupoDao.deleteDeudasDeGasto(gasto.id, ahora)
        }
        gasto.comprobantePath?.let { ImagenesLocales.borrar(it) }
    }

    suspend fun getGastoById(id: Int): Gasto? {
        return gastoDao.getGastoById(id)
    }

    fun getGastosByCategoria(usuarioUuid: String, categoria: CategoriaPresupuesto): Flow<List<Gasto>> {
        return gastoDao.getGastosByCategoria(usuarioUuid, categoria)
    }

    fun getGastosByTarjeta(idTarjeta: Int): Flow<List<Gasto>> {
        return gastoDao.getGastosByTarjeta(idTarjeta)
    }

    // ==========================================
    // 4. GRUPOS Y RELACIONES
    // ==========================================
    val allGrupos: Flow<List<Grupo>> = grupoDao.getAllGrupos()
    val allGruposCompletos: Flow<List<GrupoCompleto>> = grupoDao.getAllGruposCompletos()

    suspend fun crearGrupoOffline(
        grupo: Grupo,
        nombreUsuarioActual: String,
        usuarioUuidActual: String,
        nombresParticipantes: List<String>,
        fotoUsuarioActual: String? = null
    ): Long {
        val ahora = System.currentTimeMillis()
        val nuevoGrupoId = grupoDao.insertGrupo(
            grupo.copy(
                creadorUsuarioUuid = usuarioUuidActual,
                esOnline = false,
                inviteCode = null,
                sincronizado = false,
                updatedAt = ahora,
                eliminado = false
            )
        ).toInt()

        val miembros = mutableListOf(
            MiembroGrupo(
                idGrupo = nuevoGrupoId,
                nombreMostrar = nombreUsuarioActual,
                usuarioUuid = usuarioUuidActual,
                fotoPath = fotoUsuarioActual,
                esUsuarioActual = true,
                sincronizado = false,
                updatedAt = ahora
            )
        )

        nombresParticipantes
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { nombre ->
                miembros.add(
                    MiembroGrupo(
                        idGrupo = nuevoGrupoId,
                        nombreMostrar = nombre,
                        usuarioUuid = null,
                        esUsuarioActual = false,
                        sincronizado = false,
                        updatedAt = ahora
                    )
                )
            }

        grupoDao.insertMiembros(miembros)
        return nuevoGrupoId.toLong()
    }

    suspend fun crearGrupoOnline(
        grupo: Grupo,
        nombreCreador: String,
        usuarioUuidCreador: String,
        inviteCode: String,
        fotoCreador: String? = null
    ): Long {
        val ahora = System.currentTimeMillis()
        val nuevoGrupoId = grupoDao.insertGrupo(
            grupo.copy(
                creadorUsuarioUuid = usuarioUuidCreador,
                esOnline = true,
                inviteCode = inviteCode.uppercase(),
                sincronizado = false,
                updatedAt = ahora,
                eliminado = false
            )
        ).toInt()

        grupoDao.insertMiembro(
            MiembroGrupo(
                idGrupo = nuevoGrupoId,
                nombreMostrar = nombreCreador,
                usuarioUuid = usuarioUuidCreador,
                fotoPath = fotoCreador,
                esUsuarioActual = true,
                sincronizado = false,
                updatedAt = ahora
            )
        )
        return nuevoGrupoId.toLong()
    }

    suspend fun unirseAGrupo(codigo: String, nombreUsuario: String, usuarioUuid: String, fotoUsuario: String? = null): Int? {
        val grupo = grupoDao.getGrupoByInviteCode(codigo.trim()) ?: return null
        grupoDao.insertMiembro(
            MiembroGrupo(
                idGrupo = grupo.id,
                nombreMostrar = nombreUsuario,
                usuarioUuid = usuarioUuid,
                fotoPath = fotoUsuario,
                esUsuarioActual = true,
                sincronizado = false,
                updatedAt = System.currentTimeMillis()
            )
        )
        return grupo.id
    }

    suspend fun agregarMiembroOffline(idGrupo: Int, nombreMostrar: String): Long {
        return grupoDao.insertMiembro(
            MiembroGrupo(
                idGrupo = idGrupo,
                nombreMostrar = nombreMostrar.trim(),
                usuarioUuid = null,
                esUsuarioActual = false,
                sincronizado = false,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun eliminarMiembroDeGrupo(idMiembro: Int) {
        grupoDao.deleteMiembro(idMiembro)
    }

    suspend fun existeCodigoInvitacion(codigo: String): Boolean {
        return grupoDao.getGrupoByInviteCode(codigo) != null
    }
    suspend fun updateGrupo(grupo: Grupo) {
        grupoDao.updateGrupo(
            grupo.copy(
                sincronizado = false,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun actualizarPresupuestoGrupo(idGrupo: Int, nuevoLimite: Double?) {
        val grupo = grupoDao.getGrupoById(idGrupo) ?: return
        grupoDao.updateGrupo(
            grupo.copy(
                presupuestoGrupo = nuevoLimite?.coerceAtLeast(0.0),
                sincronizado = false,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteGrupo(grupo: Grupo) {
        val ahora = System.currentTimeMillis()
        val gastos = gastoDao.getGastosDeGrupo(grupo.id)
        val liquidaciones = liquidacionDao.getLiquidacionesDeGrupo(grupo.id)

        grupoDao.deleteMiembrosDeGrupo(grupo.id, ahora)
        gastoDao.deleteGastosDeGrupo(grupo.id, ahora)
        grupoDao.deleteGrupo(grupo.id, ahora)

        ImagenesLocales.borrar(grupo.fotoPath)
        gastos.forEach { ImagenesLocales.borrar(it.comprobantePath) }
        liquidaciones.forEach { ImagenesLocales.borrar(it.comprobantePath) }
    }

    suspend fun getGrupoByInviteCode(code: String): Grupo? {
        return grupoDao.getGrupoByInviteCode(code)
    }

    suspend fun confirmarGrupoEnServidor(idGrupo: Int, codigoInvitacion: String?) {
        val grupo = grupoDao.getGrupoById(idGrupo) ?: return
        grupoDao.updateGrupo(
            grupo.copy(
                inviteCode = codigoInvitacion ?: grupo.inviteCode,
                sincronizado = true
            )
        )
        grupoDao.marcarGrupoSincronizado(grupo.uuid)
    }

    suspend fun guardarGrupoDesdeServidor(
        uuid: String,
        creadorUsuarioUuid: String,
        nombre: String,
        descripcion: String,
        tipoGrupo: TipoGrupo,
        inviteCode: String?,
        presupuestoGrupo: Double?,
        nombreUsuarioActual: String,
        usuarioUuidActual: String,
        fotoUsuarioActual: String? = null
    ): Int {
        val ahora = System.currentTimeMillis()
        val existente = grupoDao.getGrupoByUuid(uuid)

        val idGrupo = if (existente != null) {
            grupoDao.updateGrupo(
                existente.copy(
                    nombre = nombre,
                    descripcion = descripcion,
                    tipoGrupo = tipoGrupo,
                    inviteCode = inviteCode,
                    presupuestoGrupo = presupuestoGrupo,
                    esOnline = true,
                    sincronizado = true,
                    updatedAt = ahora
                )
            )
            existente.id
        } else {
            grupoDao.insertGrupo(
                Grupo(
                    uuid = uuid,
                    creadorUsuarioUuid = creadorUsuarioUuid,
                    nombre = nombre,
                    descripcion = descripcion,
                    tipoGrupo = tipoGrupo,
                    esOnline = true,
                    inviteCode = inviteCode,
                    presupuestoGrupo = presupuestoGrupo,
                    sincronizado = true,
                    updatedAt = ahora
                )
            ).toInt()
        }

        val miembros = grupoDao.getMiembrosActivosDeGrupo(idGrupo).first()
        if (miembros.none { it.usuarioUuid == usuarioUuidActual }) {
            grupoDao.insertMiembro(
                MiembroGrupo(
                    idGrupo = idGrupo,
                    nombreMostrar = nombreUsuarioActual,
                    usuarioUuid = usuarioUuidActual,
                    fotoPath = fotoUsuarioActual,
                    esUsuarioActual = true,
                    sincronizado = true,
                    updatedAt = ahora
                )
            )
        }
        return idGrupo
    }

    fun getGrupoCompletoById(idGrupo: Int): Flow<GrupoCompleto?> {
        return grupoDao.getGrupoCompletoById(idGrupo)
    }

    // ==========================================
    // 5. DEUDAS DE GRUPO
    // ==========================================

    fun getDeudasByGrupo(idGrupo: Int): Flow<List<DeudaGrupo>> {
        return deudaGrupoDao.getDeudasByGrupo(idGrupo)
    }

    fun getDeudasByMiembro(idMiembro: Int): Flow<List<DeudaGrupo>> {
        return deudaGrupoDao.getDeudasByMiembro(idMiembro)
    }
    suspend fun insertDeuda(deuda: DeudaGrupo): Long {
        return deudaGrupoDao.insertDeuda(
            deuda.copy(
                sincronizado = false,
                updatedAt = System.currentTimeMillis(),
                eliminado = false
            )
        )
    }

    suspend fun updateDeuda(deuda: DeudaGrupo) {
        deudaGrupoDao.updateDeuda(
            deuda.copy(
                sincronizado = false,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun getDeudasByUsuario(usuarioUuid: String): Flow<List<DeudaGrupo>> {
        return deudaGrupoDao.getDeudasByUsuarioUuid(usuarioUuid)
    }

    suspend fun deleteDeuda(deuda: DeudaGrupo) {
        deudaGrupoDao.deleteDeuda(deuda.id)
    }

    suspend fun actualizarMontoDeuda(idDeuda: Int, nuevoMonto: Double) {
        val montoLimpio = nuevoMonto.coerceAtLeast(0.0)
        deudaGrupoDao.actualizarMontoDeuda(
            idDeuda = idDeuda,
            nuevoMonto = montoLimpio,
            saldada = (montoLimpio == 0.0),
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun liquidarDeuda(
        idGrupo: Int,
        idMiembroDeudor: Int,
        idMiembroAcreedor: Int,
        monto: Double,
        metodo: MetodoPagoGrupo,
        comprobantePath: String?
    ) {
        val ahora = System.currentTimeMillis()
        var restante = (monto * 100).roundToLong()

        for (deuda in deudaGrupoDao.getDeudasEntre(idGrupo, idMiembroDeudor, idMiembroAcreedor)) {
            if (restante <= 0) break
            val deudaCentavos = (deuda.monto * 100).roundToLong()
            val abono = minOf(deudaCentavos, restante)
            restante -= abono
            val saldo = deudaCentavos - abono

            deudaGrupoDao.actualizarMontoDeuda(
                idDeuda = deuda.id,
                nuevoMonto = saldo / 100.0,
                saldada = (saldo == 0L),
                updatedAt = ahora
            )
        }

        liquidacionDao.insertLiquidacion(
            Liquidacion(
                idGrupo = idGrupo,
                idMiembroDeudor = idMiembroDeudor,
                idMiembroAcreedor = idMiembroAcreedor,
                monto = monto,
                metodo = metodo,
                fecha = LocalDate.now(),
                comprobantePath = comprobantePath,
                sincronizado = false,
                updatedAt = ahora,
                eliminado = false
            )
        )
    }


    // ==========================================
    // 6. TIPOS DE GRUPO
    // ==========================================
    val allTiposGrupo: Flow<List<TipoGrupo>> = flowOf(TipoGrupo.entries.toList())

}
