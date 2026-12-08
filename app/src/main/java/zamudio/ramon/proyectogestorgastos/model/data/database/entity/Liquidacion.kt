package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.MetodoPagoGrupo
import java.time.LocalDate
import java.util.UUID

@Entity(
    tableName = "Liquidaciones",
    foreignKeys = [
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
        Index(value = ["idGrupo"]),
        Index(value = ["idMiembroDeudor"]),
        Index(value = ["idMiembroAcreedor"])
    ]
)
data class Liquidacion(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idLiquidacion")
    val id: Int = 0,

    @ColumnInfo(name = "uuid")
    val uuid: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "idGrupo")
    val idGrupo: Int,

    @ColumnInfo(name = "idMiembroDeudor")
    val idMiembroDeudor: Int,

    @ColumnInfo(name = "idMiembroAcreedor")
    val idMiembroAcreedor: Int,

    @ColumnInfo(name = "monto")
    val monto: Double,

    @ColumnInfo(name = "metodo")
    val metodo: MetodoPagoGrupo,

    @ColumnInfo(name = "fecha")
    val fecha: LocalDate,

    @ColumnInfo(name = "comprobantePath")
    val comprobantePath: String? = null,

    @ColumnInfo(name = "comprobanteUrl")
    val comprobanteUrl: String? = null,

    @ColumnInfo(name = "sincronizado")
    val sincronizado: Boolean = false,

    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "eliminado")
    val eliminado: Boolean = false
)