package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "DeudasGrupo",
    foreignKeys = [
        ForeignKey(
            entity = Grupo::class,
            parentColumns = ["idGrupo"],
            childColumns = ["idGrupo"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        ),
        // A quién se le debe (quien pagó el gasto)
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idAcreedor"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idGrupo"]), Index(value = ["idUsuario"]), Index(value = ["idAcreedor"])]
)
data class DeudaGrupo(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idDeudaGrupo")
    val id: Int = 0,
    @ColumnInfo(name = "idGrupo")
    val idGrupo: Int,
    @ColumnInfo(name = "idUsuario")
    val idUsuario: Int,
    @ColumnInfo(name = "monto")
    var monto: Double,
    // idUsuario le debe "monto" a idAcreedor
    @ColumnInfo(name = "idAcreedor")
    val idAcreedor: Int? = null
)
