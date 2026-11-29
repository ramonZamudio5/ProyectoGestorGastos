package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "TarjetasPago")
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
    val ultimosCuatroDigitos: String
)
