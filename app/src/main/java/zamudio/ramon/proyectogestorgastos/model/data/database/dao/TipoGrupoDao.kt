package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TipoGrupo

@Dao
interface TipoGrupoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTipoGrupo(tipoGrupo: TipoGrupo)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTiposGrupo(tipos: List<TipoGrupo>)

    @Update
    suspend fun updateTipoGrupo(tipoGrupo: TipoGrupo)

    @Delete
    suspend fun deleteTipoGrupo(tipoGrupo: TipoGrupo)

    @Query("SELECT COUNT(*) FROM TiposGrupo")
    suspend fun contarTiposGrupo(): Int

    @Query("SELECT * FROM TiposGrupo")
    fun getAllTiposGrupo(): Flow<List<TipoGrupo>>

    @Query("SELECT * FROM TiposGrupo WHERE idTipoGrupo = :id")
    suspend fun getTipoGrupoById(id: String): TipoGrupo?
}