package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "ConfiguracionPresupuesto",
    indices = [Index(value = ["uuid"], unique = true)]
)
data class ConfiguracionPresupuesto(
    @PrimaryKey
    @ColumnInfo(name = "usuarioUuid")
    val usuarioUuid: String,

    @ColumnInfo(name = "uuid")
    val uuid: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "ingresoMensual")
    val ingresoMensual: Double = 0.0,

    @ColumnInfo(name = "gastosFijos")
    val gastosFijos: Double = 0.0,

    @ColumnInfo(name = "alertaActiva")
    val alertaActiva: Boolean = true,

    @ColumnInfo(name = "porcentajeAlerta")
    val porcentajeAlerta: Int = 80,

    @ColumnInfo(name = "modoCantidadFija")
    val modoCantidadFija: Boolean = true,

    @ColumnInfo(name = "sincronizado")
    val sincronizado: Boolean = false,

    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis()
)
