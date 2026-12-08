package zamudio.ramon.proyectogestorgastos.model.domain
import androidx.compose.runtime.Composable
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import java.time.LocalDate
import kotlin.math.round

/**
 * Aplica los filtros de RowDeFiltros:
 * "todo" = todos, "dia" = solo hoy, "mes" = mes actual, o el nombre de un Tipo (ej. "comida").
 */
fun filtrarGastos(gastos: List<Gasto>, filtro: String): List<Gasto> {
    val hoy = LocalDate.now()
    return when (filtro.lowercase()) {
        "todo" -> gastos
        "dia" -> gastos.filter { it.fecha == hoy }
        "mes" -> gastos.filter { it.fecha.year == hoy.year && it.fecha.month == hoy.month }
        "ingresos" -> gastos.filter { it.esIngreso }
        else -> gastos.filter { !it.esIngreso && it.categoriaPresupuesto.name.equals(filtro, ignoreCase = true) }
    }
}

/** Busca por concepto, categoría o tipo de pago (sin importar mayúsculas). */
fun buscarGastos(gastos: List<Gasto>, texto: String): List<Gasto> {
    val busqueda = texto.trim()
    if (busqueda.isEmpty()) return gastos
    return gastos.filter {
        it.nombre.contains(busqueda, ignoreCase = true) ||
                it.categoriaPresupuesto.nombre.contains(busqueda, ignoreCase = true) ||
                it.tipoPago.etiqueta.contains(busqueda, ignoreCase = true)
    }
}
fun getTiposInGastos(gastos: List<Gasto>): List<CategoriaPresupuesto> {
    return gastos.map { it.categoriaPresupuesto }.distinct()
}

fun getPorcentajeTipo(gastosTipo: Double, gastosTotales: Double): Double {
    if (gastosTotales <= 0.0) return 0.0
    val porcentaje = (gastosTipo / gastosTotales) * 100.0
    return round(porcentaje * 100.0) / 100.0
}
fun getGastosTotales(gastos: List<Gasto>): Double {
    val total = gastos.sumOf { it.cantidad }
    return round(total * 100.0) / 100.0
}