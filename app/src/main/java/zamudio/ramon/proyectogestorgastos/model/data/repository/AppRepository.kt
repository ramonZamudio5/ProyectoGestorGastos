package zamudio.ramon.proyectogestorgastos.model.data.repository

import java.time.LocalDate
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MetodoPagoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Liquidacion
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.LiquidacionDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import zamudio.ramon.proyectogestorgastos.model.data.ImagenesLocales
import kotlin.math.roundToLong
import zamudio.ramon.proyectogestorgastos.model.data.categoriasPresupuestoIniciales
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.ConfiguracionPresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.tiposDisponibles
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.CategoriaPresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.DeudaGrupoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.GastoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.GrupoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.TarjetaPagoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.TipoGrupoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.UsuarioDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.GrupoUsuario
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Tipo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Usuario
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GrupoCompleto

class AppRepository(
    private val categoriaDao: CategoriaPresupuestoDao,
    private val usuarioDao: UsuarioDao,
    private val tarjetaPagoDao: TarjetaPagoDao,
    private val gastoDao: GastoDao,
    private val grupoDao: GrupoDao,
    private val deudaGrupoDao: DeudaGrupoDao,
    private val tipoGrupoDao: TipoGrupoDao,
    private val configuracionDao: ConfiguracionPresupuestoDao,
    private val liquidacionDao: LiquidacionDao
) {

    // ==========================================
    // 0. DATOS INICIALES
    // ==========================================
    // Se llama al abrir la app: solo inserta lo que falte, así que es seguro repetirlo.
    suspend fun sembrarDatosIniciales() {
        if (tipoGrupoDao.contarTiposGrupo() == 0) {
            tipoGrupoDao.insertAllTiposGrupo(tiposDisponibles)
        }
    }

    // Cada usuario tiene su propio presupuesto: se crea al iniciar sesión si aún no lo tiene.
    suspend fun prepararDatosDeUsuario(idUsuario: Int) {
        if (categoriaDao.contarCategoriasDeUsuario(idUsuario) == 0) {
            categoriaDao.insertAllCategorias(categoriasPresupuestoIniciales.map { it.copy(idUsuario = idUsuario) })
        }
        configuracionDao.insertarSiNoExiste(ConfiguracionPresupuesto(idUsuario = idUsuario))
    }

    // ==========================================
    // CONFIGURACIÓN DEL PRESUPUESTO
    // ==========================================
    fun configuracionPresupuesto(idUsuario: Int): Flow<ConfiguracionPresupuesto> =
        configuracionDao.observar(idUsuario).map { it ?: ConfiguracionPresupuesto(idUsuario = idUsuario) }

    suspend fun guardarConfiguracionPresupuesto(configuracion: ConfiguracionPresupuesto) {
        configuracionDao.guardar(configuracion)
    }

    fun getCategoriasDeUsuario(idUsuario: Int): Flow<List<CategoriaPresupuesto>> =
        categoriaDao.getCategoriasDeUsuario(idUsuario)

    fun getTarjetasDeUsuario(idUsuario: Int): Flow<List<TarjetaPago>> =
        tarjetaPagoDao.getTarjetasDeUsuario(idUsuario)

    fun getMovimientosDeUsuario(idUsuario: Int): Flow<List<Gasto>> =
        gastoDao.getMovimientosDeUsuario(idUsuario)

    // ==========================================
    // 1. CATEGORÍAS DE PRESUPUESTO
    // ==========================================
    val allCategorias: Flow<List<CategoriaPresupuesto>> = categoriaDao.getAllCategorias()

    suspend fun insertCategoria(categoria: CategoriaPresupuesto): Long {
        return categoriaDao.insertCategoria(categoria)
    }

    suspend fun updateCategoria(categoria: CategoriaPresupuesto) {
        categoriaDao.updateCategoria(categoria)
    }

    suspend fun deleteCategoria(categoria: CategoriaPresupuesto) {
        categoriaDao.deleteCategoria(categoria)
    }

    suspend fun getCategoriaById(id: Int): CategoriaPresupuesto? {
        return categoriaDao.getCategoriaById(id)
    }

    suspend fun sumarGastoACategoria(idCategoria: Int, monto: Double) {
        categoriaDao.sumarGastoACategoria(idCategoria, monto)
    }

    // ==========================================
    // 2. USUARIOS
    // ==========================================
    val allUsuarios: Flow<List<Usuario>> = usuarioDao.getAllUsuarios()

    suspend fun insertUsuario(usuario: Usuario): Long {
        return usuarioDao.insertUsuario(usuario)
    }

    suspend fun updateUsuario(usuario: Usuario) {
        usuarioDao.updateUsuario(usuario)
    }

    suspend fun deleteUsuario(usuario: Usuario) {
        usuarioDao.deleteUsuario(usuario)
    }

    suspend fun getUsuarioById(id: Int): Usuario? {
        return usuarioDao.getUsuarioById(id)
    }

    fun observarUsuario(id: Int): Flow<Usuario?> {
        return usuarioDao.observarUsuarioById(id)
    }

    suspend fun getUsuarioByCorreo(correo: String): Usuario? {
        return usuarioDao.getUsuarioByCorreo(correo)
    }

    suspend fun cambiarFotoUsuario(idUsuario: Int, nuevoPath: String?){
        val anterior = usuarioDao.getUsuarioById(idUsuario)?.fotoPath
        usuarioDao.actualizarFoto(idUsuario, nuevoPath)
        if (anterior != null && anterior != nuevoPath) ImagenesLocales.borrar(anterior)
    }

    // ==========================================
    // 3. TARJETAS DE PAGO
    // ==========================================
    val allTarjetas: Flow<List<TarjetaPago>> = tarjetaPagoDao.getAllTarjetas()

    suspend fun insertTarjeta(tarjeta: TarjetaPago): Long {
        return tarjetaPagoDao.insertTarjeta(tarjeta)
    }

    suspend fun updateTarjeta(tarjeta: TarjetaPago) {
        tarjetaPagoDao.updateTarjeta(tarjeta)
    }

    suspend fun deleteTarjeta(tarjeta: TarjetaPago) {
        tarjetaPagoDao.deleteTarjeta(tarjeta)
    }

    suspend fun getTarjetaById(id: Int): TarjetaPago? {
        return tarjetaPagoDao.getTarjetaById(id)
    }

    // ==========================================
    // 4. GASTOS
    // ==========================================
    val allGastos: Flow<List<Gasto>> = gastoDao.getAllGastos()

    suspend fun insertGasto(gasto: Gasto): Long {
        return gastoDao.insertGasto(gasto)
    }

    // Operación compuesta: Registra el gasto y actualiza el presupuesto de la categoría
    suspend fun registrarGastoYActualizarPresupuesto(gasto: Gasto, idCategoria: Int?): Long {
        val idGasto = gastoDao.insertGasto(gasto)
        if (idCategoria != null) {
            categoriaDao.sumarGastoACategoria(idCategoria, gasto.cantidad)
        }
        return idGasto
    }

    // Registra un movimiento personal. Si es gasto, lo suma a la categoría del
    // presupuesto que tenga el mismo nombre (ej. "Alimentos").
    suspend fun registrarMovimientoPersonal(gasto: Gasto, nombreCategoria: String, idUsuario: Int): Long {
        val categoria = if (gasto.esIngreso) null else categoriaDao.getCategoriaPersonalPorNombre(idUsuario, nombreCategoria)
        return registrarGastoYActualizarPresupuesto(gasto.copy(idGrupo = null, idUsuario = idUsuario), categoria?.id)
    }

    fun getGastosByGrupo(idGrupo: Int): Flow<List<Gasto>> {
        return gastoDao.getGastosByGrupo(idGrupo)
    }

    // Operación compuesta: gasto compartido de un grupo.
    // 1) guarda el gasto, 2) lo suma al total y al presupuesto del grupo,
    // 3) reparte el monto en partes iguales y crea una deuda para cada miembro
    //    que no pagó (quien pagó no se debe a sí mismo).
    suspend fun registrarGastoDeGrupo(gasto: Gasto, idGrupo: Int, idPagador: Int, idsMiembros: List<Int>): Long {
        val idGasto = gastoDao.insertGasto(gasto.copy(idGrupo = idGrupo, idPagador = idPagador, esIngreso = false))
        grupoDao.sumarGastoAGrupo(idGrupo, gasto.cantidad)
        grupoDao.getGrupoById(idGrupo)?.idPresupuesto?.let { idPresupuesto ->
            categoriaDao.sumarGastoACategoria(idPresupuesto, gasto.cantidad)
        }

        if (idsMiembros.isNotEmpty()) {
            val totalCentavos = (gasto.cantidad * 100).roundToLong()
            val base = totalCentavos / idsMiembros.size
            val sobrante = (totalCentavos % idsMiembros.size).toInt()
            idsMiembros.forEachIndexed { index, idUsuario ->
                // Los centavos que no se dividen exacto se reparten entre los primeros
                val parte = base + if (index < sobrante) 1 else 0
                if (idUsuario != idPagador && parte > 0) {
                    deudaGrupoDao.insertDeuda(
                        DeudaGrupo(idGrupo = idGrupo, idUsuario = idUsuario, monto = parte / 100.0, idAcreedor = idPagador)
                    )
                }
            }
        }
        return idGasto
    }

    suspend fun updateGasto(gasto: Gasto) {
        gastoDao.updateGasto(gasto)
    }

    // Suma (o resta, con monto negativo) un gasto personal a su categoría del presupuesto
    private suspend fun ajustarCategoria(gasto: Gasto, monto: Double) {
        val idUsuario = gasto.idUsuario ?: return
        val nombreCategoria = gasto.categoria ?: return
        if (gasto.esIngreso || gasto.idGrupo != null) return
        categoriaDao.getCategoriaPersonalPorNombre(idUsuario, nombreCategoria)?.let { categoria ->
            categoriaDao.sumarGastoACategoria(categoria.id, monto)
        }
    }

    // Edita un movimiento personal: quita el monto viejo de su categoría y suma el nuevo
    suspend fun editarMovimientoPersonal(nuevo: Gasto) {
        val anterior = gastoDao.getGastoById(nuevo.id) ?: return
        val actualizado = nuevo.copy(idGrupo = null, idUsuario = anterior.idUsuario)
        ajustarCategoria(anterior, -anterior.cantidad)
        gastoDao.updateGasto(actualizado)
        ajustarCategoria(actualizado, actualizado.cantidad)
        if (anterior.comprobantePath != actualizado.comprobantePath) {
            ImagenesLocales.borrar(anterior.comprobantePath)
        }
    }

    // Borra un movimiento personal y regresa su monto al presupuesto
    suspend fun eliminarMovimientoPersonal(gasto: Gasto) {
        ajustarCategoria(gasto, -gasto.cantidad)
        deleteGasto(gasto)
    }

    suspend fun deleteGasto(gasto: Gasto) {
        gastoDao.deleteGasto(gasto)
        gasto.comprobantePath?.let { ImagenesLocales.borrar(it) }
    }

    suspend fun getGastoById(id: Int): Gasto? {
        return gastoDao.getGastoById(id)
    }

    fun getGastosByTipo(tipo: Tipo): Flow<List<Gasto>> {
        return gastoDao.getGastosByTipo(tipo)
    }

    fun getGastosByTarjeta(idTarjeta: Int): Flow<List<Gasto>> {
        return gastoDao.getGastosByTarjeta(idTarjeta)
    }

    // ==========================================
    // 5. GRUPOS Y RELACIONES
    // ==========================================
    val allGrupos: Flow<List<Grupo>> = grupoDao.getAllGrupos()
    val allGruposCompletos: Flow<List<GrupoCompleto>> = grupoDao.getAllGruposCompletos()

    suspend fun insertGrupo(grupo: Grupo): Long {
        return grupoDao.insertGrupo(grupo)
    }

    // Operación compuesta: Crea un grupo y asigna automáticamente a sus miembros iniciales
    suspend fun crearGrupoConMiembros(grupo: Grupo, idsUsuarios: List<Int>): Long {
        val nuevoGrupoId = grupoDao.insertGrupo(grupo).toInt()
        idsUsuarios.forEach { idUsuario ->
            grupoDao.agregarMiembroAGrupo(GrupoUsuario(nuevoGrupoId, idUsuario))
        }
        grupoDao.recalcularNumMiembros(nuevoGrupoId)
        return nuevoGrupoId.toLong()
    }

    // Crea el grupo completo: su presupuesto (si se indicó) y al creador como primer miembro.
    suspend fun crearGrupo(grupo: Grupo, presupuesto: Double?, colorHex: Long, idCreador: Int): Long {
        val idPresupuesto = if (presupuesto != null && presupuesto > 0) {
            categoriaDao.insertCategoria(
                CategoriaPresupuesto(
                    nombre = grupo.nombre,
                    descripcion = "Presupuesto del grupo",
                    icono = grupo.imagen,
                    limite = presupuesto,
                    gastado = 0.0,
                    colorHex = colorHex,
                    colorClaroHex = (colorHex and 0x00FFFFFFL) or 0x33000000L,
                    esGrupal = true
                )
            ).toInt()
        } else null
        return crearGrupoConMiembros(grupo.copy(idPresupuesto = idPresupuesto), listOf(idCreador))
    }

    /** Devuelve el id del grupo al que se unió, o null si el código no existe. */
    suspend fun unirseAGrupo(codigo: String, idUsuario: Int): Int? {
        val grupo = grupoDao.getGrupoByInviteCode(codigo.trim()) ?: return null
        agregarMiembroAGrupo(grupo.id, idUsuario)
        return grupo.id
    }

    suspend fun existeCodigoInvitacion(codigo: String): Boolean {
        return grupoDao.getGrupoByInviteCode(codigo) != null
    }

    suspend fun updateGrupo(grupo: Grupo) {
        grupoDao.updateGrupo(grupo)
        // El presupuesto del grupo lleva el mismo nombre que el grupo
        grupo.idPresupuesto?.let { idPresupuesto ->
            categoriaDao.getCategoriaById(idPresupuesto)?.let { categoriaDao.updateCategoria(it.copy(nombre = grupo.nombre)) }
        }
    }

    // Borra el grupo con todo lo suyo: miembros, gastos, deudas, presupuesto y fotos
    suspend fun deleteGrupo(grupo: Grupo) {
        val gastos = gastoDao.getGastosDeGrupo(grupo.id)
        val liquidaciones = liquidacionDao.getLiquidacionesDeGrupo(grupo.id)
        grupoDao.eliminarMiembrosDeGrupo(grupo.id)
        grupoDao.deleteGrupo(grupo) // gastos y deudas se borran en cascada
        grupo.idPresupuesto?.let { idPresupuesto ->
            categoriaDao.getCategoriaById(idPresupuesto)?.let { categoriaDao.deleteCategoria(it) }
        }
        ImagenesLocales.borrar(grupo.fotoPath)
        gastos.forEach { ImagenesLocales.borrar(it.comprobantePath) }
        liquidaciones.forEach { ImagenesLocales.borrar(it.comprobantePath) }
    }

    suspend fun getGrupoByInviteCode(code: String): Grupo? {
        return grupoDao.getGrupoByInviteCode(code)
    }

    fun getGrupoCompletoById(idGrupo: Int): Flow<GrupoCompleto?> {
        return grupoDao.getGrupoCompletoById(idGrupo)
    }

    suspend fun agregarMiembroAGrupo(idGrupo: Int, idUsuario: Int) {
        grupoDao.agregarMiembroAGrupo(GrupoUsuario(idGrupo, idUsuario))
        grupoDao.recalcularNumMiembros(idGrupo)
    }

    suspend fun eliminarMiembroDeGrupo(idGrupo: Int, idUsuario: Int) {
        grupoDao.eliminarMiembroDeGrupo(GrupoUsuario(idGrupo, idUsuario))
        grupoDao.recalcularNumMiembros(idGrupo)
    }

    // ==========================================
    // 6. DEUDAS DE GRUPO
    // ==========================================
    suspend fun insertDeuda(deuda: DeudaGrupo): Long {
        return deudaGrupoDao.insertDeuda(deuda)
    }

    suspend fun updateDeuda(deuda: DeudaGrupo) {
        deudaGrupoDao.updateDeuda(deuda)
    }

    suspend fun deleteDeuda(deuda: DeudaGrupo) {
        deudaGrupoDao.deleteDeuda(deuda)
    }

    fun getDeudasByGrupo(idGrupo: Int): Flow<List<DeudaGrupo>> {
        return deudaGrupoDao.getDeudasByGrupo(idGrupo)
    }

    fun getDeudasByUsuario(idUsuario: Int): Flow<List<DeudaGrupo>> {
        return deudaGrupoDao.getDeudasByUsuario(idUsuario)
    }

    suspend fun actualizarMontoDeuda(idDeuda: Int, nuevoMonto: Double) {
        deudaGrupoDao.actualizarMontoDeuda(idDeuda, nuevoMonto)
    }

    // Operación compuesta: aplica el pago que "deudor" le hizo a "acreedor" dentro del grupo.
    // Se abona de la deuda más antigua a la más reciente; las que quedan en 0 se eliminan.
    // Se trabaja en centavos para evitar errores de redondeo con Double.
    // Al final se guarda la liquidación con su método de pago y comprobante.
    suspend fun liquidarDeuda(
        idGrupo: Int,
        idDeudor: Int,
        idAcreedor: Int,
        monto: Double,
        metodo: MetodoPagoGrupo,
        comprobantePath: String?
    ) {
        var restante = (monto * 100).roundToLong()
        for (deuda in deudaGrupoDao.getDeudasEntre(idGrupo, idDeudor, idAcreedor)) {
            if (restante <= 0) break
            val deudaCentavos = (deuda.monto * 100).roundToLong()
            val abono = minOf(deudaCentavos, restante)
            restante -= abono
            val saldo = deudaCentavos - abono
            if (saldo == 0L) {
                deudaGrupoDao.deleteDeuda(deuda)
            } else {
                deudaGrupoDao.updateDeuda(deuda.copy(monto = saldo / 100.0))
            }
        }
        liquidacionDao.insertLiquidacion(
            Liquidacion(
                idGrupo = idGrupo,
                idDeudor = idDeudor,
                idAcreedor = idAcreedor,
                monto = monto,
                metodo = metodo,
                fecha = LocalDate.now(),
                comprobantePath = comprobantePath
            )
        )
    }

    // ==========================================
    // 7. TIPOS DE GRUPO
    // ==========================================
    val allTiposGrupo: Flow<List<TipoGrupo>> = tipoGrupoDao.getAllTiposGrupo()

    suspend fun insertTipoGrupo(tipoGrupo: TipoGrupo) {
        tipoGrupoDao.insertTipoGrupo(tipoGrupo)
    }

    suspend fun insertAllTiposGrupo(tipos: List<TipoGrupo>) {
        tipoGrupoDao.insertAllTiposGrupo(tipos)
    }

    suspend fun updateTipoGrupo(tipoGrupo: TipoGrupo) {
        tipoGrupoDao.updateTipoGrupo(tipoGrupo)
    }

    suspend fun deleteTipoGrupo(tipoGrupo: TipoGrupo) {
        tipoGrupoDao.deleteTipoGrupo(tipoGrupo)
    }

    suspend fun getTipoGrupoById(id: String): TipoGrupo? {
        return tipoGrupoDao.getTipoGrupoById(id)
    }


}