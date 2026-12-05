package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "DeudasGrupo",
    foreignKeys = [
        ForeignKey(
            entity = Gasto::class,
            parentColumns = ["idGasto"],
            childColumns = ["idGasto"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Grupo::class,
            parentColumns = ["idGrupo"],
            childColumns = ["idGrupo"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MiembroGrupo::class,
            parentColumns = ["idMiembro"],
            childColumns = ["idMiembroDeudor"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MiembroGrupo::class,
            parentColumns = ["idMiembro"],
            childColumns = ["idMiembroAcreedor"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["uuid"], unique = true),
        Index(value = ["idGasto"]),
        Index(value = ["idGrupo"]),
        Index(value = ["idMiembroDeudor"]),
        Index(value = ["idMiembroAcreedor"])
    ]
)
data class DeudaGrupo(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idDeudaGrupo")
    val id: Int = 0,

    @ColumnInfo(name = "uuid")
    val uuid: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "idGasto")
    val idGasto: Int,

    @ColumnInfo(name = "idGrupo")
    val idGrupo: Int,

    @ColumnInfo(name = "idMiembroDeudor")
    val idMiembroDeudor: Int,

    @ColumnInfo(name = "idMiembroAcreedor")
    val idMiembroAcreedor: Int,

    @ColumnInfo(name = "monto")
    val monto: Double,

    @ColumnInfo(name = "saldada")
    val saldada: Boolean = false,

    @ColumnInfo(name = "sincronizado")
    val sincronizado: Boolean = false,

    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "eliminado")
    val eliminado: Boolean = false
)