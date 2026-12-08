package zamudio.ramon.proyectogestorgastos.model.data

import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Tipo

// Nombres que se muestran al registrar un movimiento. Las categorías del presupuesto
// usan estos mismos nombres para poder sumarles cada gasto registrado.
val categoriasGasto = listOf("Alimentos", "Hogar y servicios", "Transporte", "Ocio y salidas", "Salud", "Otros")
val categoriasIngreso = listOf("Sueldo", "Ventas", "Inversiones", "Trabajo freelance", "Regalo", "Otros")

/** Categorías con las que arranca el presupuesto personal (se insertan una sola vez). */
val categoriasPresupuestoIniciales = listOf(
    CategoriaPresupuesto(nombre = "Alimentos", descripcion = "Supermercado y despensa", icono = R.drawable.ic_presupuesto,
        limite = 7000.0, gastado = 0.0, colorHex = 0xFF6852E8L, colorClaroHex = 0xFFE7E1FFL),
    CategoriaPresupuesto(nombre = "Hogar y servicios", descripcion = "Luz, agua, internet, gas", icono = R.drawable.ic_energy,
        limite = 5000.0, gastado = 0.0, colorHex = 0xFFD55B25L, colorClaroHex = 0xFFFFE6D8L),
    CategoriaPresupuesto(nombre = "Transporte", descripcion = "Gasolina y viajes diarios", icono = R.drawable.ic_car,
        limite = 3500.0, gastado = 0.0, colorHex = 0xFFC5A800L, colorClaroHex = 0xFFFFF4A8L),
    CategoriaPresupuesto(nombre = "Ocio y salidas", descripcion = "Restaurantes, cine y cafés", icono = R.drawable.ic_celebration,
        limite = 3000.0, gastado = 0.0, colorHex = 0xFFC3222BL, colorClaroHex = 0xFFFFE1E1L),
    CategoriaPresupuesto(nombre = "Salud", descripcion = "Farmacia y consultas", icono = R.drawable.ic_heart,
        limite = 2000.0, gastado = 0.0, colorHex = 0xFF2E9E6BL, colorClaroHex = 0xFFDDF5E9L),
    CategoriaPresupuesto(nombre = "Otros", descripcion = "Gastos varios", icono = R.drawable.ic_circle_empty,
        limite = 2000.0, gastado = 0.0, colorHex = 0xFF78909CL, colorClaroHex = 0xFFECEFF1L)
)

fun String.toTipoGasto(): Tipo = when (this.lowercase()) {
    "alimentos" -> Tipo.COMIDA
    "hogar y servicios" -> Tipo.LUZ
    "transporte" -> Tipo.GASOLINA
    else -> Tipo.OTROS
}

fun String.toIconoGasto(): Int = when (this.lowercase()) {
    "alimentos" -> R.drawable.ic_presupuesto
    "hogar y servicios" -> R.drawable.ic_energy
    "transporte" -> R.drawable.ic_car
    "ocio y salidas" -> R.drawable.ic_celebration
    "salud" -> R.drawable.ic_heart
    "sueldo", "trabajo freelance" -> R.drawable.ic_work
    "ventas", "regalo" -> R.drawable.ic_efectivo
    "inversiones" -> R.drawable.ic_graficas
    else -> R.drawable.ic_circle_empty
}
