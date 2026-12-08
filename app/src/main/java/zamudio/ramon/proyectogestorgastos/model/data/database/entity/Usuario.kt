package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate


@Entity(
    tableName = "Usuarios",
    // El correo identifica la cuenta: no puede haber dos usuarios con el mismo.
    // Los miembros de grupo sin cuenta tienen correo null (SQLite permite varios null).
    indices = [Index(value = ["correo"], unique = true)]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idUsuario")
    val id: Int = 0,
    @ColumnInfo(name = "nombre")
    val nombre: String,
    @ColumnInfo(name = "imagen")
    val imgRes: Int,
    @ColumnInfo(name = "correo")
    val correo: String? = null,
    // Nunca se guarda la contraseña en texto plano, solo su hash (ver Seguridad.kt)
    @ColumnInfo(name = "passwordHash")
    val passwordHash: String? = null,
    @ColumnInfo(name = "fechaNacimiento")
    val fechaNacimiento: LocalDate? = null,
    @ColumnInfo(name = "genero")
    val genero: String? = null,

    @ColumnInfo(name = "fotoPath")
    val fotoPath: String? = null
)
