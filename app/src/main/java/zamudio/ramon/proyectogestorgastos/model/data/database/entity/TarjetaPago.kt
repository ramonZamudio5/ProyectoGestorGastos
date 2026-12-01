package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "TarjetasPago",
    // Cada tarjeta pertenece a un usuario; si se borra el usuario, se borran sus tarjetas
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
data class TarjetaPago(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idTarjeta")
    val id: Int = 0,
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
    @ColumnInfo(name = "idUsuario")
    val idUsuario: Int? = null
)
