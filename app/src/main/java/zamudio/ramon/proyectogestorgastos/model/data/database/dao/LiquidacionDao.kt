package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Liquidacion

@Dao
interface LiquidacionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiquidacion(liquidacion: Liquidacion): Long

    @Update
    suspend fun updateLiquidacion(liquidacion: Liquidacion)

    @Query("UPDATE Liquidaciones SET eliminado = 1, sincronizado = 0, updatedAt = :updatedAt WHERE idLiquidacion = :idLiquidacion")
    suspend fun deleteLiquidacion(idLiquidacion: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM Liquidaciones WHERE idGrupo = :idGrupo AND eliminado = 0 ORDER BY fecha DESC, idLiquidacion DESC")
    fun getLiquidacionesByGrupo(idGrupo: Int): Flow<List<Liquidacion>>

    @Query("SELECT * FROM Liquidaciones WHERE idGrupo = :idGrupo AND eliminado = 0")
    suspend fun getLiquidacionesDeGrupo(idGrupo: Int): List<Liquidacion>

    //para la sincronización
    @Query("SELECT * FROM Liquidaciones WHERE sincronizado = 0")
    suspend fun getNoSincronizadas(): List<Liquidacion>

    @Query("UPDATE Liquidaciones SET sincronizado = 1 WHERE uuid = :uuid")
    suspend fun marcarSincronizada(uuid: String)
}
