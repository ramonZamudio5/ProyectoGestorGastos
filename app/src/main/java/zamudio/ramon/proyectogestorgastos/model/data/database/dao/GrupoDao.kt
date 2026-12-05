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
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GrupoCompleto

@Dao
interface GrupoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrupo(grupo: Grupo): Long

    @Update
    suspend fun updateGrupo(grupo: Grupo)

    @Query("UPDATE Grupos SET eliminado = 1, sincronizado = 0, updatedAt = :updatedAt WHERE idGrupo = :idGrupo")
    suspend fun deleteGrupo(idGrupo: Int, updatedAt: Long = System.currentTimeMillis())

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMiembro(miembro: MiembroGrupo): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMiembros(miembros: List<MiembroGrupo>)

    @Update
    suspend fun updateMiembro(miembro: MiembroGrupo)

    @Query("UPDATE MiembrosGrupo SET eliminado = 1, sincronizado = 0, updatedAt = :updatedAt WHERE idMiembro = :idMiembro")
    suspend fun deleteMiembro(idMiembro: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE MiembrosGrupo SET eliminado = 1, sincronizado = 0, updatedAt = :updatedAt WHERE idGrupo = :idGrupo AND eliminado = 0")
    suspend fun deleteMiembrosDeGrupo(idGrupo: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM MiembrosGrupo WHERE idGrupo = :idGrupo AND eliminado = 0 ORDER BY nombreMostrar ASC")
    fun getMiembrosActivosDeGrupo(idGrupo: Int): Flow<List<MiembroGrupo>>

    // Dato calculado en tiempo real del número de miembros activos
    @Query("SELECT COUNT(*) FROM MiembrosGrupo WHERE idGrupo = :idGrupo AND eliminado = 0")
    fun observarNumMiembros(idGrupo: Int): Flow<Int>

    @Query("SELECT * FROM Grupos WHERE eliminado = 0 ORDER BY nombre ASC")
    fun getAllGrupos(): Flow<List<Grupo>>

    @Query("SELECT * FROM Grupos WHERE idGrupo = :idGrupo AND eliminado = 0")
    suspend fun getGrupoById(idGrupo: Int): Grupo?

    @Query("SELECT * FROM Grupos WHERE uuid = :uuid LIMIT 1")
    suspend fun getGrupoByUuid(uuid: String): Grupo?

    @Query("SELECT * FROM Grupos WHERE inviteCode = :code COLLATE NOCASE AND eliminado = 0 LIMIT 1")
    suspend fun getGrupoByInviteCode(code: String): Grupo?

    @Transaction
    @Query("SELECT * FROM Grupos WHERE eliminado = 0")
    fun getAllGruposCompletos(): Flow<List<GrupoCompleto>>

    @Transaction
    @Query("SELECT * FROM Grupos WHERE idGrupo = :idGrupo AND eliminado = 0")
    fun getGrupoCompletoById(idGrupo: Int): Flow<GrupoCompleto?>

    //para la sincronización
    @Query("SELECT * FROM Grupos WHERE sincronizado = 0 AND esOnline = 1")
    suspend fun getGruposOnlineNoSincronizados(): List<Grupo>

    @Query("UPDATE Grupos SET sincronizado = 1 WHERE uuid = :uuid")
    suspend fun marcarGrupoSincronizado(uuid: String)

    @Query("SELECT m.* FROM MiembrosGrupo m INNER JOIN Grupos g ON m.idGrupo = g.idGrupo WHERE m.sincronizado = 0 AND g.esOnline = 1")
    suspend fun getMiembrosOnlineNoSincronizados(): List<MiembroGrupo>

    @Query("UPDATE MiembrosGrupo SET sincronizado = 1 WHERE uuid = :uuid")
    suspend fun marcarMiembroSincronizado(uuid: String)
}