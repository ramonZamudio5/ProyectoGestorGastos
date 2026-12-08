package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoPago
import java.time.LocalDate
import java.util.UUID

@Entity(
    tableName = "Gastos",
    foreignKeys = [
        ForeignKey(
            entity = TarjetaPago::class,
            parentColumns = ["idTarjeta"],
            childColumns = ["idTarjetaPago"],
            onDelete = ForeignKey.SET_NULL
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
            childColumns = ["idMiembroPagador"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["uuid"], unique = true),
        Index(value = ["usuarioUuid"]),
        Index(value = ["idTarjetaPago"]),
        Index(value = ["idGrupo"]),
        Index(value = ["idMiembroPagador"])
    ]
)
data class Gasto(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idGasto")
    val id: Int = 0,

    @ColumnInfo(name = "uuid")
    val uuid: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "usuarioUuid")
    val usuarioUuid: String,

    @ColumnInfo(name = "nombre")
    val nombre: String,

    @ColumnInfo(name = "categoriaPresupuesto")
    val categoriaPresupuesto: CategoriaPresupuesto,

    //gasto total del grupo, la parte individual se va al deuda grupo
    @ColumnInfo(name = "cantidad")
    val cantidad: Double,

    @ColumnInfo(name = "fecha")
    val fecha: LocalDate,

    @ColumnInfo(name = "tipoPago")
    val tipoPago: TipoPago,

    @ColumnInfo(name = "idTarjetaPago")
    val idTarjetaPago: Int? = null,

    @ColumnInfo(name = "esIngreso")
    val esIngreso: Boolean = false,

    //null si el movimiento es individual
    @ColumnInfo(name = "idGrupo")
    val idGrupo: Int? = null,

    @ColumnInfo(name = "idMiembroPagador")
    val idMiembroPagador: Int? = null,

    //lo del gps
    @ColumnInfo(name = "lugarNombre")
    val lugarNombre: String? = null,

    @ColumnInfo(name = "latitud")
    val latitud: Double? = null,

    @ColumnInfo(name = "longitud")
    val longitud: Double? = null,

    //comprobante guardado local
    @ColumnInfo(name = "comprobantePath")
    val comprobantePath: String? = null,

    //comprobante cuando se sube
    @ColumnInfo(name = "comprobanteUrl")
    val comprobanteUrl: String? = null,

    @ColumnInfo(name = "sincronizado")
    val sincronizado: Boolean = false,

    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "eliminado")
    val eliminado: Boolean = false
)
