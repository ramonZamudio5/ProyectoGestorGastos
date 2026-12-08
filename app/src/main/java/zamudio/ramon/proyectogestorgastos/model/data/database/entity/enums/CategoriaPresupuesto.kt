package zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums

import androidx.compose.ui.graphics.Color
import zamudio.ramon.proyectogestorgastos.R

enum class CategoriaPresupuesto(
    val nombre: String,
    val descripcion: String,
    val icono: Int,
    val color: Color,
    val colorClaro: Color
) {
    ALIMENTOS("Alimentos", "Supermercado y despensa", R.drawable.ic_presupuesto,
        Color(0xFF6852E8),
        Color(0xFFE7E1FF)
    ),
    SERVICIOS("Servicios", "Luz, agua, internet, gas", R.drawable.ic_energy,
        Color(0xFFD55B25),
        Color(0xFFFFE6D8)
    ),
    TRANSPORTE("Transporte", "Gasolina y viajes diarios", R.drawable.ic_car,
        Color(0xFFC5A800),
        Color(0xFFFFF4A8)
    ),
    OCIO("Ocio", "Restaurantes, cine y cafés", R.drawable.ic_celebration,
        Color(0xFFC3222B),
        Color(0xFFFFE1E1)
    ),
    SALUD("Salud", "Farmacia y consultas", R.drawable.ic_heart,
        Color(0xFF2E9E6B),
        Color(0xFFDDF5E9)
    ),
    OTROS("Otros", "Gastos varios", R.drawable.ic_circle_empty,
        Color(0xFF78909C),
        Color(0xFFECEFF1)
    );

}