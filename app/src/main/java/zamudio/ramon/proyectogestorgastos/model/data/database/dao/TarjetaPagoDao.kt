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

    @Delete
    suspend fun deleteTarjeta(tarjeta: TarjetaPago)

    @Query("SELECT * FROM TarjetasPago ORDER BY banco ASC")
    fun getAllTarjetas(): Flow<List<TarjetaPago>>

    @Query("SELECT * FROM TarjetasPago WHERE idUsuario = :idUsuario ORDER BY banco ASC")
    fun getTarjetasDeUsuario(idUsuario: Int): Flow<List<TarjetaPago>>

    @Query("SELECT * FROM TarjetasPago WHERE idTarjeta = :id")
    suspend fun getTarjetaById(id: Int): TarjetaPago?
}