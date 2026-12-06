package zamudio.ramon.proyectogestorgastos.model.domain

import java.time.YearMonth
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto

const val MONTO_MAXIMO_PERMITIDO = 9_999_999.99

private val formatoMontoPermitido = Regex("""^\d{0,7}([.,]\d{0,2})?$""")

fun esTextoMontoValido(texto: String): Boolean =
    texto.isEmpty() || formatoMontoPermitido.matches(texto)

fun calcularGastadoEnElMes(movimientos: List<Gasto>, mes: YearMonth, idGastoExcluido: Int? = null): Double =
    movimientos
        .filter { !it.esIngreso && it.idGrupo == null && it.id != idGastoExcluido && YearMonth.from(it.fecha) == mes }
        .sumOf { it.cantidad }
