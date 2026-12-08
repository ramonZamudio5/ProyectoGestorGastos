package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.compose.ui.graphics.Color
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Categorias",
    // Categorías personales: idUsuario = dueño. Presupuestos de grupo: idUsuario = null
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idUsuario"])]
)
data class CategoriaPresupuesto(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idCategoria")
    val id: Int = 0,
    @ColumnInfo(name = "nombre")
    val nombre: String,
    @ColumnInfo(name = "descripcion")
    val descripcion: String,
    @ColumnInfo(name = "icono")
    val icono: Int,
    @ColumnInfo(name = "limite")
    val limite: Double,
    @ColumnInfo(name = "gastado")
    val gastado: Double,
    @ColumnInfo(name = "color")
    val colorHex: Long,
    @ColumnInfo(name = "colorClaro")
    val colorClaroHex: Long,
    // true = presupuesto de un grupo (no se muestra en el presupuesto personal)
    @ColumnInfo(name = "esGrupal")
    val esGrupal: Boolean = false,
    @ColumnInfo(name = "idUsuario")
    val idUsuario: Int? = null
) {
    @get:Ignore
    val progreso: Float
        get() = if (limite <= 0.0) 0f else (gastado / limite).toFloat().coerceIn(0f, 1f)

    @get:Ignore
    val color: Color
        get() = Color(colorHex)

    @get:Ignore
    val colorClaro: Color
        get() = Color(colorClaroHex)
}
