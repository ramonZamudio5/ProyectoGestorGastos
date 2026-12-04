package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "limitesPresupuestos",
    foreignKeys = [ForeignKey(entity = Usuario::class, parentColumns = ["idUsuario"], childColumns = ["idUsuario"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["idUsuario", "categoriaKey"], unique = true), Index("idUsuario")]
)
data class LimitePresupuesto(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "idCategoria") val id: Int = 0,
    @ColumnInfo(name = "idUsuario") val idUsuario: Int? = null,
    @ColumnInfo(name = "categoriaKey") val categoriaKey: String? = null,
    @ColumnInfo(name = "limite") val limite: Double,
    @ColumnInfo(name = "esGrupal") val esGrupal: Boolean = false
)
