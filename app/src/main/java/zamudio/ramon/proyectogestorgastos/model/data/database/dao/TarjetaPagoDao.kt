package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago

@Dao
interface TarjetaPagoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTarjeta(tarjeta: TarjetaPago): Long

    @Update
    suspend fun updateTarjeta(tarjeta: TarjetaPago)

    @Query("UPDATE TarjetasPago SET eliminado = 1, sincronizado = 0, updatedAt = MAX(updatedAt + 1, :updatedAt) WHERE idTarjeta = :idTarjeta")
    suspend fun deleteTarjeta(idTarjeta: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM TarjetasPago WHERE usuarioUuid = :usuarioUuid AND eliminado = 0 ORDER BY banco ASC")
    fun getTarjetasDeUsuario(usuarioUuid: String): Flow<List<TarjetaPago>>

    @Query("SELECT * FROM TarjetasPago WHERE idTarjeta = :id")
    suspend fun getTarjetaById(id: Int): TarjetaPago?

    @Query("SELECT * FROM TarjetasPago WHERE uuid = :uuid LIMIT 1")
    suspend fun getTarjetaByUuid(uuid: String): TarjetaPago?

    //para la sincronización
    @Query("SELECT * FROM TarjetasPago WHERE sincronizado = 0")
    suspend fun getNoSincronizadas(): List<TarjetaPago>

    @Query("UPDATE TarjetasPago SET sincronizado = 1 WHERE uuid = :uuid AND updatedAt = :updatedAt")
    suspend fun marcarSincronizada(uuid: String, updatedAt: Long)

    @Query("UPDATE TarjetasPago SET sincronizado = 0, updatedAt = MAX(updatedAt + 1, :updatedAt) WHERE uuid = :uuid")
    suspend fun reintentarTrasConflicto(uuid: String, updatedAt: Long)
}
