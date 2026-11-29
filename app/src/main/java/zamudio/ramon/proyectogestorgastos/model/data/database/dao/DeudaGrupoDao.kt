package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo

@Dao
interface DeudaGrupoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeuda(deuda: DeudaGrupo): Long

    @Update
    suspend fun updateDeuda(deuda: DeudaGrupo)

    @Delete
    suspend fun deleteDeuda(deuda: DeudaGrupo)

    @Query("SELECT * FROM DeudasGrupo WHERE idGrupo = :idGrupo")
    fun getDeudasByGrupo(idGrupo: Int): Flow<List<DeudaGrupo>>

    @Query("SELECT * FROM DeudasGrupo WHERE idUsuario = :idUsuario")
    fun getDeudasByUsuario(idUsuario: Int): Flow<List<DeudaGrupo>>

    @Query("UPDATE DeudasGrupo SET monto = :nuevoMonto WHERE idDeudaGrupo = :idDeuda")
    suspend fun actualizarMontoDeuda(idDeuda: Int, nuevoMonto: Double): Int
}