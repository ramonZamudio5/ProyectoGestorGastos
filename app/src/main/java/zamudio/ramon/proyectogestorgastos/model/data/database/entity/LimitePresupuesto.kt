package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import java.util.UUID

@Entity(
    tableName = "LimitesPresupuesto",
    indices = [
        Index(value = ["uuid"], unique = true),
        Index(value = ["usuarioUuid", "categoria"], unique = true)
    ]
)
data class LimitePresupuesto(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idLimite")
    val id: Int = 0,

    @ColumnInfo(name = "uuid")
    val uuid: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "usuarioUuid")
    val usuarioUuid: String,

    @ColumnInfo(name = "categoria")
    val categoria: CategoriaPresupuesto,

    @ColumnInfo(name = "limite")
    val limite: Double,

    @ColumnInfo(name = "sincronizado")
    val sincronizado: Boolean = false,

    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "eliminado")
    val eliminado: Boolean = false
)