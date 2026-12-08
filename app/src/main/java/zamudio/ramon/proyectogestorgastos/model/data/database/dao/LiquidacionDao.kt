package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Liquidacion

@Dao
interface LiquidacionDao {
    @Insert
    suspend fun insertLiquidacion(liquidacion: Liquidacion): Long

    @Query("SELECT * FROM Liquidaciones WHERE idGrupo = :idGrupo ORDER BY fecha DESC, idLiquidacion DESC")
    fun getLiquidacionesByGrupo(idGrupo: Int): Flow<List<Liquidacion>>

    @Query("SELECT * FROM Liquidaciones WHERE idGrupo = :idGrupo")
    suspend fun getLiquidacionesDeGrupo(idGrupo: Int): List<Liquidacion>
}
