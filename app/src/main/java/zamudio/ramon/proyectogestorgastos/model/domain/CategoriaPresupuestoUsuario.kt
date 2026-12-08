package zamudio.ramon.proyectogestorgastos.model.domain

import androidx.compose.ui.graphics.Color
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto

data class CategoriaPresupuestoUsuario(
    val categoria: CategoriaPresupuesto,
    val limite: Double = 0.0,
    val gastado: Double = 0.0
) {
    val nombre: String get() = categoria.nombre
    val descripcion: String get() = categoria.descripcion
    val icono: Int get() = categoria.icono
    val color: Color get() = categoria.color
    val colorClaro: Color get() = categoria.colorClaro
    val progreso: Float get() = if (limite <= 0.0) 0f else (gastado / limite).toFloat().coerceIn(0f, 1f)
}