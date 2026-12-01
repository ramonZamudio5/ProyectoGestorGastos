package zamudio.ramon.proyectogestorgastos.model.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Usuario

@Dao
interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsuario(usuario: Usuario): Long

    @Update
    suspend fun updateUsuario(usuario: Usuario)

    @Delete
    suspend fun deleteUsuario(usuario: Usuario)

    @Query("SELECT * FROM Usuarios ORDER BY nombre ASC")
    fun getAllUsuarios(): Flow<List<Usuario>>

    @Query("SELECT * FROM Usuarios WHERE idUsuario = :id")
    suspend fun getUsuarioById(id: Int): Usuario?

    @Query("SELECT * FROM Usuarios WHERE idUsuario = :id")
    fun observarUsuarioById(id: Int): Flow<Usuario?>

    @Query("SELECT * FROM Usuarios WHERE correo = :correo LIMIT 1")
    suspend fun getUsuarioByCorreo(correo: String): Usuario?

    @Query("UPDATE Usuarios SET fotoPath = :path WHERE idUsuario = :idUsuario")
    suspend fun actualizarFoto(idUsuario: Int, path: String?)

}