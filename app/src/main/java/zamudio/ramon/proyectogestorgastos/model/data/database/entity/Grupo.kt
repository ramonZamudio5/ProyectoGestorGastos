package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoGrupo
import java.util.UUID

@Entity(
    tableName = "Grupos",
    indices = [
        Index(value = ["uuid"], unique = true),
        Index(value = ["inviteCode"], unique = true)
    ]
)
data class Grupo(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idGrupo")
    val id: Int = 0,

    @ColumnInfo(name = "uuid")
    val uuid: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "creadorUsuarioUuid")
    val creadorUsuarioUuid: String,

    @ColumnInfo(name = "nombre")
    val nombre: String,

    @ColumnInfo(name = "descripcion")
    val descripcion: String,

    @ColumnInfo(name = "tipoGrupo", defaultValue = "'OTRO'")
    val tipoGrupo: TipoGrupo = TipoGrupo.OTRO,

    @ColumnInfo(name = "esOnline")
    val esOnline: Boolean = false,

    @ColumnInfo(name = "inviteCode")
    val inviteCode: String? = null,

    @ColumnInfo(name = "presupuestoGrupo")
    val presupuestoGrupo: Double? = null,

    //para guardar la imagen del grupo local
    @ColumnInfo(name = "fotoPath")
    val fotoPath: String? = null,

    //para la foto del grupo
    @ColumnInfo(name = "fotoUrl")
    val fotoUrl: String? = null,

    @ColumnInfo(name = "sincronizado")
    val sincronizado: Boolean = false,

    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "eliminado")
    val eliminado: Boolean = false

)
