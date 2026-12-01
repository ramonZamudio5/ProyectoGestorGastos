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

    @Query("SELECT * FROM ConfiguracionPresupuesto WHERE idUsuario = :idUsuario")
    fun observar(idUsuario: Int): Flow<ConfiguracionPresupuesto?>
}
