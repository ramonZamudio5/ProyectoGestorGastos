package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GastoDetalle

@Dao
interface GastoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGasto(gasto: Gasto): Long

    @Update
    suspend fun updateGasto(gasto: Gasto)

    @Query("UPDATE Gastos SET eliminado = 1, sincronizado = 0, updatedAt = MAX(updatedAt + 1, :updatedAt) WHERE idGasto = :idGasto")
    suspend fun deleteGasto(idGasto: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE Gastos SET eliminado = 1, sincronizado = 0, updatedAt = :updatedAt WHERE idGrupo = :idGrupo AND eliminado = 0")
    suspend fun deleteGastosDeGrupo(idGrupo: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM Gastos WHERE idGasto = :id AND eliminado = 0")
    suspend fun getGastoById(id: Int): Gasto?

    @Query("SELECT * FROM Gastos WHERE uuid = :uuid LIMIT 1")
    suspend fun getGastoByUuid(uuid: String): Gasto?

    // Pantalla Principal: Movimientos personales + gastos de grupo donde el usuario participa
    @Transaction
    @Query("""
        SELECT DISTINCT g.* FROM Gastos g
        LEFT JOIN MiembrosGrupo mg ON g.idGrupo = mg.idGrupo AND mg.usuarioUuid = :usuarioUuid AND mg.eliminado = 0
        WHERE g.eliminado = 0 
          AND (g.usuarioUuid = :usuarioUuid OR mg.idMiembro IS NOT NULL)
        ORDER BY g.fecha DESC, g.idGasto DESC
    """)
    fun getMovimientosDetalleDeUsuario(usuarioUuid: String): Flow<List<GastoDetalle>>

    @Query("SELECT * FROM Gastos WHERE usuarioUuid = :usuarioUuid AND categoriaPresupuesto = :categoria AND eliminado = 0 ORDER BY fecha DESC")
    fun getGastosByCategoria(usuarioUuid: String, categoria: CategoriaPresupuesto): Flow<List<Gasto>>

    @Query("SELECT * FROM Gastos WHERE idGrupo = :idGrupo AND eliminado = 0 ORDER BY fecha DESC, idGasto DESC")
    fun getGastosByGrupo(idGrupo: Int): Flow<List<Gasto>>

    @Query("SELECT * FROM Gastos WHERE idGrupo = :idGrupo AND eliminado = 0")
    suspend fun getGastosDeGrupo(idGrupo: Int): List<Gasto>

    // Dato calculado en tiempo real del total gastado en un grupo
    @Query("SELECT COALESCE(SUM(cantidad), 0.0) FROM Gastos WHERE idGrupo = :idGrupo AND eliminado = 0")
    fun observarTotalGastoGrupo(idGrupo: Int): Flow<Double>

    @Query("SELECT * FROM Gastos WHERE idTarjetaPago = :idTarjeta AND eliminado = 0 ORDER BY fecha DESC")
    fun getGastosByTarjeta(idTarjeta: Int): Flow<List<Gasto>>

    //para la sincronización
    @Query("SELECT * FROM Gastos WHERE sincronizado = 0")
    suspend fun getNoSincronizados(): List<Gasto>

    @Query("SELECT * FROM Gastos WHERE usuarioUuid = :usuarioUuid AND idGrupo IS NULL AND eliminado = 0 AND comprobantePath IS NOT NULL AND comprobantePath != '' AND (comprobanteUrl IS NULL OR comprobanteUrl = '')")
    suspend fun getComprobantesPendientes(usuarioUuid: String): List<Gasto>

    @Query("UPDATE Gastos SET comprobanteUrl = :url, sincronizado = 0, updatedAt = :updatedAt WHERE uuid = :uuid AND comprobantePath = :comprobantePath")
    suspend fun guardarUrlComprobanteSubido(
        uuid: String,
        comprobantePath: String,
        url: String,
        updatedAt: Long
    ): Int

    @Query("UPDATE Gastos SET sincronizado = 1 WHERE uuid = :uuid AND updatedAt = :updatedAt")
    suspend fun marcarSincronizado(uuid: String, updatedAt: Long)

    @Query("UPDATE Gastos SET sincronizado = 0, updatedAt = MAX(updatedAt + 1, :updatedAt) WHERE uuid = :uuid")
    suspend fun reintentarTrasConflicto(uuid: String, updatedAt: Long)
}
