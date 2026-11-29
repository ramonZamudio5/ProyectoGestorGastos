package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.compose.ui.graphics.Color
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(tableName = "Categorias")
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
    val colorClaroHex: Long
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
