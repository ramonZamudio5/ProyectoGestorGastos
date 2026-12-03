package zamudio.ramon.proyectogestorgastos.model.data
import androidx.compose.runtime.Composable
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Tipo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TipoPago
import java.time.LocalDate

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
        else -> gastos.filter { it.tipo.name.equals(filtro, ignoreCase = true) }
    }
}

/** Busca por concepto, categoría o tipo de pago (sin importar mayúsculas). */
fun buscarGastos(gastos: List<Gasto>, texto: String): List<Gasto> {
    val busqueda = texto.trim()
    if (busqueda.isEmpty()) return gastos
    return gastos.filter {
        it.nombre.contains(busqueda, ignoreCase = true) ||
            it.tipo.name.contains(busqueda, ignoreCase = true) ||
            it.tipoPago.etiqueta.contains(busqueda, ignoreCase = true)
    }
}

@Composable
fun getTiposInGastos(gastos: List<Gasto>): List<Tipo>{
    return gastos.map { it.tipo }.distinct()
}

@Composable
fun getPorcentajeTipo(gastosTipo: Double, gastosTotales: Double): Double {
    if (gastosTotales == 0.0) return 0.0
    val porcentaje = gastosTipo / gastosTotales * 100
    return "%.2f".format(porcentaje).toDouble()
}
@Composable
fun getGastosTotales(gastos: List<Gasto>): Double{
    val total = gastos.sumOf { it.cantidad }
    return "%.2f".format(total).toDouble()
}