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
        )
    ],
    indices = [Index(value = ["idTarjetaPago"])]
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
    val esIngreso: Boolean = false
)