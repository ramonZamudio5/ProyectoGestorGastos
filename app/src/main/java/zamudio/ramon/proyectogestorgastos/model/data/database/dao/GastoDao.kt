package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto

@Dao
interface GastoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGasto(gasto: Gasto): Long

    @Update
    suspend fun updateGasto(gasto: Gasto)

    @Delete
    suspend fun deleteGasto(gasto: Gasto)

    @Query("SELECT * FROM Gastos ORDER BY fecha DESC")
    fun getAllGastos(): Flow<List<Gasto>>

    @Query("SELECT * FROM Gastos WHERE idGasto = :id")
    suspend fun getGastoById(id: Int): Gasto?

    @Query("SELECT * FROM Gastos WHERE tipo = :categoriaPresupuesto ORDER BY fecha DESC")
    fun getGastosByTipo(categoriaPresupuesto: CategoriaPresupuesto): Flow<List<Gasto>>

    // Movimientos personales (gastos e ingresos) de un usuario
    @Query("SELECT * FROM Gastos WHERE idUsuario = :idUsuario AND idGrupo IS NULL ORDER BY fecha DESC, idGasto DESC")
    fun getMovimientosDeUsuario(idUsuario: Int): Flow<List<Gasto>>

    @Query("SELECT * FROM Gastos WHERE idGrupo = :idGrupo ORDER BY fecha DESC, idGasto DESC")
    fun getGastosByGrupo(idGrupo: Int): Flow<List<Gasto>>

    @Query("SELECT * FROM Gastos WHERE idGrupo = :idGrupo")
    suspend fun getGastosDeGrupo(idGrupo: Int): List<Gasto>

    @Query("SELECT * FROM Gastos WHERE idTarjetaPago = :idTarjeta ORDER BY fecha DESC")
    fun getGastosByTarjeta(idTarjeta: Int): Flow<List<Gasto>>
}