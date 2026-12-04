package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.compose.ui.graphics.Color
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import zamudio.ramon.proyectogestorgastos.R

enum class CategoriaPresupuesto(val descripcion: String,
                                val icono: Int,
                                val limite: Double,
                                val gastado: Double,
                                val color: Color,
                                val colorClaro: Color) {
    ALIMENTOS(
        descripcion = "Supermercado y despensa", icono = R.drawable.ic_presupuesto,
        limite = 7000.0, gastado = 0.0, color = Color(0xFF6852E8L), colorClaro = Color(0xFFE7E1FFL)
    ),
    SERVICIOS(
        descripcion = "Luz, agua, internet, gas", icono = R.drawable.ic_energy,
        limite = 5000.0, gastado = 0.0, color = Color(0xFFD55B25L), colorClaro = Color(0xFFFFE6D8L)
    ),
    TRANSPORTE(
        descripcion = "Gasolina y viajes diarios", icono = R.drawable.ic_car,
        limite = 3500.0, gastado = 0.0, color = Color(0xFFC5A800L), colorClaro = Color(0xFFFFF4A8L)
    ),
    OCIO(
        descripcion = "Restaurantes, cine y cafés", icono = R.drawable.ic_celebration,
        limite = 3000.0, gastado = 0.0, color = Color(0xFFC3222BL), colorClaro = Color(0xFFFFE1E1L)
    ),
    SALUD(
        descripcion = "Farmacia y consultas", icono = R.drawable.ic_heart,
        limite = 2000.0, gastado = 0.0, color = Color(0xFF2E9E6BL), colorClaro = Color(0xFFDDF5E9L)
    ),
    OTROS(
        descripcion = "Gastos varios", icono = R.drawable.ic_circle_empty,
        limite = 2000.0, gastado = 0.0, color = Color(0xFF78909CL), colorClaro = Color(0xFFECEFF1L)
    )
}