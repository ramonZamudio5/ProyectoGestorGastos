package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.CategoriaPresupuesto

@Dao
interface CategoriaPresupuestoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategoria(categoria: CategoriaPresupuesto): Long

    @Update
    suspend fun updateCategoria(categoria: CategoriaPresupuesto)

    @Delete
    suspend fun deleteCategoria(categoria: CategoriaPresupuesto)

    @Query("SELECT * FROM Categorias ORDER BY nombre ASC")
    fun getAllCategorias(): Flow<List<CategoriaPresupuesto>>

    @Query("SELECT * FROM Categorias WHERE idCategoria = :id")
    suspend fun getCategoriaById(id: Int): CategoriaPresupuesto?

    @Query("UPDATE Categorias SET gastado = gastado + :monto WHERE idCategoria = :id")
    suspend fun sumarGastoACategoria(id: Int, monto: Double): Int
}