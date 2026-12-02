package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "Gastos",
    foreignKeys = [
        ForeignKey(
            entity = TarjetaPago::class,
            parentColumns = ["idTarjeta"],
            childColumns = ["idTarjetaPago"],
            onDelete = ForeignKey.SET_NULL
        ),
        // Si se borra el grupo, se borran sus gastos
        ForeignKey(
            entity = Grupo::class,
            parentColumns = ["idGrupo"],
            childColumns = ["idGrupo"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idPagador"],
            onDelete = ForeignKey.SET_NULL
        ),
        // Dueño de un movimiento personal
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idTarjetaPago"]), Index(value = ["idGrupo"]), Index(value = ["idPagador"]), Index(value = ["idUsuario"])]
)
data class Gasto(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idGasto")
    val id: Int = 0,
    @ColumnInfo(name = "nombre")
    val nombre: String,
    @ColumnInfo(name = "tipo")
    val tipo: Tipo,
    @ColumnInfo(name = "cantidad")
    val cantidad: Double,
    @ColumnInfo(name = "fecha")
    val fecha: LocalDate,
    @ColumnInfo(name = "imagen")
    val imagen: Int,
    @ColumnInfo(name = "tipoPago")
    val tipoPago: TipoPago,
    @ColumnInfo(name = "idTarjetaPago")
    val idTarjetaPago: Int? = null,
    @ColumnInfo(name = "esIngreso")
    val esIngreso: Boolean = false,
    // null = gasto personal; con valor = gasto compartido de ese grupo
    @ColumnInfo(name = "idGrupo")
    val idGrupo: Int? = null,
    // Quién pagó el gasto de grupo
    @ColumnInfo(name = "idPagador")
    val idPagador: Int? = null,
    // Usuario dueño del movimiento personal (null en gastos de grupo)
    @ColumnInfo(name = "idUsuario")
    val idUsuario: Int? = null,
    @ColumnInfo(name = "comprobantePath")
    val comprobantePath: String? = null,
    @ColumnInfo(name = "categoria")
    val categoria: String? = null
)
