package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Ajustes de la pantalla de Presupuesto. Hay una fila por usuario.
 */
@Entity(
    tableName = "ConfiguracionPresupuesto",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ConfiguracionPresupuesto(
    @PrimaryKey
    @ColumnInfo(name = "idUsuario")
    val idUsuario: Int = 0,
    @ColumnInfo(name = "ingresoMensual")
    val ingresoMensual: Double = 0.0,
    @ColumnInfo(name = "alertaActiva")
    val alertaActiva: Boolean = true,
    @ColumnInfo(name = "porcentajeAlerta")
    val porcentajeAlerta: Int = 80,
    @ColumnInfo(name = "modoCantidadFija")
    val modoCantidadFija: Boolean = true
)
