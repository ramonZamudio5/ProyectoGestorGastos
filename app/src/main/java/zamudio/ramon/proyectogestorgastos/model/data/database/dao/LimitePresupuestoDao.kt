package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.LimitePresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto

@Dao
interface LimitePresupuestoDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodos(limites: List<LimitePresupuesto>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(limite: LimitePresupuesto): Long

    @Update
    suspend fun actualizar(limite: LimitePresupuesto)

    @Query("UPDATE LimitesPresupuesto SET eliminado = 1, sincronizado = 0, updatedAt = :updatedAt WHERE idLimite = :idLimite")
    suspend fun delete(idLimite: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM LimitesPresupuesto WHERE usuarioUuid = :usuarioUuid AND eliminado = 0")
    fun observarDeUsuario(usuarioUuid: String): Flow<List<LimitePresupuesto>>

    @Query("SELECT * FROM LimitesPresupuesto WHERE idLimite = :id AND eliminado = 0")
    suspend fun obtenerPorId(id: Int): LimitePresupuesto?

    @Query("UPDATE LimitesPresupuesto SET limite = :limite, sincronizado = 0, updatedAt = MAX(updatedAt + 1, :updatedAt) WHERE usuarioUuid = :usuarioUuid AND categoria = :categoria AND eliminado = 0")
    suspend fun actualizarLimite(usuarioUuid: String, categoria: CategoriaPresupuesto, limite: Double, updatedAt: Long = System.currentTimeMillis())

    //para la sicnronización
    @Query("SELECT * FROM LimitesPresupuesto WHERE uuid = :uuid LIMIT 1")
    suspend fun getLimiteByUuid(uuid: String): LimitePresupuesto?

    @Query("SELECT * FROM LimitesPresupuesto WHERE usuarioUuid = :usuarioUuid AND categoria = :categoria LIMIT 1")
    suspend fun getLimiteByUsuarioYCategoria(usuarioUuid: String, categoria: CategoriaPresupuesto): LimitePresupuesto?

    @Query("SELECT * FROM LimitesPresupuesto WHERE sincronizado = 0")
    suspend fun getNoSincronizados(): List<LimitePresupuesto>

    @Query("UPDATE LimitesPresupuesto SET sincronizado = 1 WHERE uuid = :uuid AND updatedAt = :updatedAt")
    suspend fun marcarSincronizado(uuid: String, updatedAt: Long)

    @Query("UPDATE LimitesPresupuesto SET sincronizado = 0, updatedAt = MAX(updatedAt + 1, :updatedAt) WHERE uuid = :uuid")
    suspend fun reintentarTrasConflicto(uuid: String, updatedAt: Long)
}
