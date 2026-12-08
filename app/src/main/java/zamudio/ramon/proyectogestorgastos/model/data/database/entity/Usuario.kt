package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate


@Entity(
    tableName = "Usuarios",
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
    @ColumnInfo(name = "passwordHash")
    val passwordHash: String? = null,
    @ColumnInfo(name = "fechaNacimiento")
    val fechaNacimiento: LocalDate? = null,
    @ColumnInfo(name = "genero")
    val genero: String? = null,

    @ColumnInfo(name = "fotoPath")
    val fotoPath: String? = null
)
