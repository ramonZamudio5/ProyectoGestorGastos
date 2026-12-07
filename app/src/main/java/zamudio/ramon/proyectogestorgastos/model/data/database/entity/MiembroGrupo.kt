package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "MiembrosGrupo",
    foreignKeys = [
        ForeignKey(
            entity = Grupo::class,
            parentColumns = ["idGrupo"],
            childColumns = ["idGrupo"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["uuid"], unique = true),
        Index(value = ["idGrupo"]),
        Index(value = ["usuarioUuid"])
    ]
)
data class MiembroGrupo(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idMiembro")
    val id: Int = 0,

    @ColumnInfo(name = "uuid")
    val uuid: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "idGrupo")
    val idGrupo: Int,

    @ColumnInfo(name = "nombreMostrar")
    val nombreMostrar: String,

    @ColumnInfo(name = "usuarioUuid")
    val usuarioUuid: String? = null, // Null si es integrante offline agregado a mano

    @ColumnInfo(name = "fotoPath")
    val fotoPath: String? = null,

    @ColumnInfo(name = "fotoUrl")
    val fotoUrl: String? = null,

    @ColumnInfo(name = "esUsuarioActual")
    val esUsuarioActual: Boolean = false,

    @ColumnInfo(name = "sincronizado")
    val sincronizado: Boolean = false,

    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "eliminado")
    val eliminado: Boolean = false
)
