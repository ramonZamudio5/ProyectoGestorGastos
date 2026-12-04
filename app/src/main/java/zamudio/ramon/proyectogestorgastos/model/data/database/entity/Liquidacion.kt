package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.MetodoPagoGrupo
import java.time.LocalDate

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
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idDeudor"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idAcreedor"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idGrupo"]), Index(value = ["idDeudor"]), Index(value = ["idAcreedor"])]
)
data class Liquidacion(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idLiquidacion")
    val id: Int = 0,
    @ColumnInfo(name = "idGrupo")
    val idGrupo: Int,
    @ColumnInfo(name = "idDeudor")
    val idDeudor: Int,
    @ColumnInfo(name = "idAcreedor")
    val idAcreedor: Int,
    @ColumnInfo(name = "monto")
    val monto: Double,
    @ColumnInfo(name = "metodo")
    val metodo: MetodoPagoGrupo,
    @ColumnInfo(name = "fecha")
    val fecha: LocalDate,
    @ColumnInfo(name = "comprobantePath")
    val comprobantePath: String? = null
)
