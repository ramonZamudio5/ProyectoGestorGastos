package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.compose.ui.graphics.Color
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(tableName = "TiposGrupo")
data class TipoGrupo(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "idTipoGrupo")
    val id: String,
    @ColumnInfo(name = "titulo")
    val title: String,
    @ColumnInfo(name = "subtitulo")
    val subtitle: String,
    @ColumnInfo(name = "icono")
    val iconRes: Int,
    @ColumnInfo(name = "color")
    val colorHex: Long
) {
    @get:Ignore
    val color: Color
        get() = Color(colorHex)
}
