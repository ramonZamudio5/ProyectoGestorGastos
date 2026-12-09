package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto

@Dao
interface ConfiguracionPresupuestoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(configuracion: ConfiguracionPresupuesto)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarSiNoExiste(configuracion: ConfiguracionPresupuesto)

    @Query("SELECT * FROM ConfiguracionPresupuesto WHERE usuarioUuid = :usuarioUuid")
    fun observar(usuarioUuid: String): Flow<ConfiguracionPresupuesto?>

    @Query("SELECT * FROM ConfiguracionPresupuesto WHERE usuarioUuid = :usuarioUuid LIMIT 1")
    suspend fun obtenerPorUsuario(usuarioUuid: String): ConfiguracionPresupuesto?

    //para la sincronización
    @Query("SELECT * FROM ConfiguracionPresupuesto WHERE sincronizado = 0")
    suspend fun getNoSincronizadas(): List<ConfiguracionPresupuesto>

    @Query("UPDATE ConfiguracionPresupuesto SET sincronizado = 1 WHERE usuarioUuid = :usuarioUuid AND updatedAt = :updatedAt")
    suspend fun marcarSincronizada(usuarioUuid: String, updatedAt: Long)

    @Query("UPDATE ConfiguracionPresupuesto SET sincronizado = 0, updatedAt = MAX(updatedAt + 1, :updatedAt) WHERE usuarioUuid = :usuarioUuid")
    suspend fun reintentarTrasConflicto(usuarioUuid: String, updatedAt: Long)
}
