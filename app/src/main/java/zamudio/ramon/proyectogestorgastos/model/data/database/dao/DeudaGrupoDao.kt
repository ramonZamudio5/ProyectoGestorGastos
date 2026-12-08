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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeudas(deudas: List<DeudaGrupo>)

    @Update
    suspend fun updateDeuda(deuda: DeudaGrupo)
    @Query("UPDATE DeudasGrupo SET eliminado = 1, sincronizado = 0, updatedAt = :updatedAt WHERE idDeudaGrupo = :idDeuda")
    suspend fun deleteDeuda(idDeuda: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE DeudasGrupo SET eliminado = 1, sincronizado = 0, updatedAt = :updatedAt WHERE idGasto = :idGasto AND eliminado = 0")
    suspend fun deleteDeudasDeGasto(idGasto: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM DeudasGrupo WHERE idGrupo = :idGrupo AND eliminado = 0")
    fun getDeudasByGrupo(idGrupo: Int): Flow<List<DeudaGrupo>>

    @Query("SELECT * FROM DeudasGrupo WHERE idMiembroDeudor = :idMiembro AND eliminado = 0")
    fun getDeudasByMiembro(idMiembro: Int): Flow<List<DeudaGrupo>>

    @Query("SELECT * FROM DeudasGrupo WHERE idGrupo = :idGrupo AND idMiembroDeudor = :idMiembroDeudor AND idMiembroAcreedor = :idMiembroAcreedor AND saldada = 0 AND eliminado = 0 ORDER BY idDeudaGrupo ASC")
    suspend fun getDeudasEntre(idGrupo: Int, idMiembroDeudor: Int, idMiembroAcreedor: Int): List<DeudaGrupo>

    @Query("UPDATE DeudasGrupo SET monto = :nuevoMonto, saldada = :saldada, sincronizado = 0, updatedAt = :updatedAt WHERE idDeudaGrupo = :idDeuda")
    suspend fun actualizarMontoDeuda(
        idDeuda: Int,
        nuevoMonto: Double,
        saldada: Boolean = (nuevoMonto <= 0.0),
        updatedAt: Long = System.currentTimeMillis()
    ): Int

    //para la sincronización
    @Query("SELECT * FROM DeudasGrupo WHERE sincronizado = 0")
    suspend fun getNoSincronizadas(): List<DeudaGrupo>

    @Query("UPDATE DeudasGrupo SET sincronizado = 1 WHERE uuid = :uuid")
    suspend fun marcarSincronizada(uuid: String)

    @Query("SELECT d.* FROM DeudasGrupo d INNER JOIN MiembrosGrupo m ON d.idMiembroDeudor = m.idMiembro WHERE m.usuarioUuid = :usuarioUuid AND d.saldada = 0 AND d.eliminado = 0 AND m.eliminado = 0")
    fun getDeudasByUsuarioUuid(usuarioUuid: String): Flow<List<DeudaGrupo>>
}