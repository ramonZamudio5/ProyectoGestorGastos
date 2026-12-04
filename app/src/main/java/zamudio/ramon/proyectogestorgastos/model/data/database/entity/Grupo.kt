package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoGrupo

@Entity(
    tableName = "Grupos",
    foreignKeys = [
        ForeignKey(
            entity = LimitePresupuesto::class,
            parentColumns = ["idCategoria"],
            childColumns = ["idPresupuesto"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["idPresupuesto"])]
)
data class Grupo(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idGrupo")
    val id: Int = 0,
    @ColumnInfo(name = "nombre")
    val nombre: String,
    @ColumnInfo(name = "descripcion")
    val descripcion: String,
    @ColumnInfo(name = "tipoGrupo", defaultValue = "'OTRO'")
    val tipoGrupo: TipoGrupo = TipoGrupo.OTRO,
    @ColumnInfo(name = "imagen")
    val imagen: Int,
    @ColumnInfo(name = "numMiembros")
    val numMiembros: Int,
    @ColumnInfo(name = "tipo")
    val tipo: String,
    @ColumnInfo(name = "totalGasto")
    val totalGasto: Double,
    @ColumnInfo(name = "nombreCreador")
    val nombreCreador: String,
    @ColumnInfo(name = "inviteCode")
    val inviteCode: String,
    @ColumnInfo(name = "idPresupuesto")
    val idPresupuesto: Int? = null,
    @ColumnInfo(name = "fotoPath")
    val fotoPath: String? = null
)
