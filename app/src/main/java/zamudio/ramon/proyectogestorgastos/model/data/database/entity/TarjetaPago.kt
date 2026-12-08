package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoTarjeta
import java.util.UUID

@Entity(
    tableName = "TarjetasPago",
    indices = [
        Index(value = ["uuid"], unique = true),
        Index(value = ["usuarioUuid"])
    ]
)
data class TarjetaPago(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idTarjeta")
    val id: Int = 0,

    @ColumnInfo(name = "uuid")
    val uuid: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "usuarioUuid")
    val usuarioUuid: String,

    @ColumnInfo(name = "banco")
    val banco: String,

    @ColumnInfo(name = "alias")
    val alias: String,

    @ColumnInfo(name = "tipoTarjeta")
    val tipoTarjeta: TipoTarjeta,

    @ColumnInfo(name = "titular")
    val titular: String,

    @ColumnInfo(name = "ultimosDigitos")
    val ultimosCuatroDigitos: String,

    @ColumnInfo(name = "sincronizado")
    val sincronizado: Boolean = false,

    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "eliminado")
    val eliminado: Boolean = false
)
