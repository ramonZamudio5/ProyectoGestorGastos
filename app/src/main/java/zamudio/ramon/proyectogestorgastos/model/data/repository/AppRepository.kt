package zamudio.ramon.proyectogestorgastos.model.data.repository

import kotlinx.coroutines.flow.Flow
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
    private val tipoGrupoDao: TipoGrupoDao
) {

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

    suspend fun updateGasto(gasto: Gasto) {
        gastoDao.updateGasto(gasto)
    }

    suspend fun deleteGasto(gasto: Gasto) {
        gastoDao.deleteGasto(gasto)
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
        return nuevoGrupoId.toLong()
    }

    suspend fun updateGrupo(grupo: Grupo) {
        grupoDao.updateGrupo(grupo)
    }

    suspend fun deleteGrupo(grupo: Grupo) {
        grupoDao.deleteGrupo(grupo)
    }

    suspend fun getGrupoByInviteCode(code: String): Grupo? {
        return grupoDao.getGrupoByInviteCode(code)
    }

    fun getGrupoCompletoById(idGrupo: Int): Flow<GrupoCompleto?> {
        return grupoDao.getGrupoCompletoById(idGrupo)
    }

    suspend fun agregarMiembroAGrupo(idGrupo: Int, idUsuario: Int) {
        grupoDao.agregarMiembroAGrupo(GrupoUsuario(idGrupo, idUsuario))
    }

    suspend fun eliminarMiembroDeGrupo(idGrupo: Int, idUsuario: Int) {
        grupoDao.eliminarMiembroDeGrupo(GrupoUsuario(idGrupo, idUsuario))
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