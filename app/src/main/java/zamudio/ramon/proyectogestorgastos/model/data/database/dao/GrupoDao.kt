package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.GrupoUsuario
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GrupoCompleto

@Dao
interface GrupoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrupo(grupo: Grupo): Long

    @Update
    suspend fun updateGrupo(grupo: Grupo)

    @Delete
    suspend fun deleteGrupo(grupo: Grupo)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun agregarMiembroAGrupo(crossRef: GrupoUsuario)

    @Delete
    suspend fun eliminarMiembroDeGrupo(crossRef: GrupoUsuario)

    @Query("DELETE FROM GrupoUsuarioCrossRef WHERE idGrupo = :idGrupo")
    suspend fun eliminarMiembrosDeGrupo(idGrupo: Int)

    @Query("SELECT * FROM Grupos ORDER BY nombre ASC")
    fun getAllGrupos(): Flow<List<Grupo>>

    @Query("SELECT * FROM Grupos WHERE idGrupo = :idGrupo")
    suspend fun getGrupoById(idGrupo: Int): Grupo?

    @Query("UPDATE Grupos SET totalGasto = totalGasto + :monto WHERE idGrupo = :idGrupo")
    suspend fun sumarGastoAGrupo(idGrupo: Int, monto: Double)

    @Query("UPDATE Grupos SET numMiembros = (SELECT COUNT(*) FROM GrupoUsuarioCrossRef WHERE idGrupo = :idGrupo) WHERE idGrupo = :idGrupo")
    suspend fun recalcularNumMiembros(idGrupo: Int)

    @Query("SELECT * FROM Grupos WHERE inviteCode = :code COLLATE NOCASE LIMIT 1")
    suspend fun getGrupoByInviteCode(code: String): Grupo?

    @Transaction
    @Query("SELECT * FROM Grupos")
    fun getAllGruposCompletos(): Flow<List<GrupoCompleto>>

    @Transaction
    @Query("SELECT * FROM Grupos WHERE idGrupo = :idGrupo")
    fun getGrupoCompletoById(idGrupo: Int): Flow<GrupoCompleto?>
}