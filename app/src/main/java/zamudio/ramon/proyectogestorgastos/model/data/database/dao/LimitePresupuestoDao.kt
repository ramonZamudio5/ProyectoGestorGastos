package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.LimitePresupuesto

@Dao
interface LimitePresupuestoDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodos(limites: List<LimitePresupuesto>)

    @Insert
    suspend fun insertar(limite: LimitePresupuesto): Long

    @Update
    suspend fun actualizar(limite: LimitePresupuesto)

    @Delete
    suspend fun eliminar(limite: LimitePresupuesto)

    @Query("SELECT * FROM Categorias WHERE idUsuario = :idUsuario AND esGrupal = 0")
    fun observarDeUsuario(idUsuario: Int): Flow<List<LimitePresupuesto>>

    @Query("SELECT * FROM Categorias WHERE idCategoria = :id")
    suspend fun obtenerPorId(id: Int): LimitePresupuesto?

    @Query("UPDATE Categorias SET limite = :limite WHERE idUsuario = :idUsuario AND categoriaKey = :categoriaKey AND esGrupal = 0")
    suspend fun actualizarLimite(idUsuario: Int, categoriaKey: String, limite: Double)
}
