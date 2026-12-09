package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.animation.core.animateFloatAsState
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.CategoriaPresupuesto
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Tipo
import zamudio.ramon.proyectogestorgastos.model.data.gastosMock
import zamudio.ramon.proyectogestorgastos.model.data.getGastosByTipo
import zamudio.ramon.proyectogestorgastos.model.data.getGastosTotales
import zamudio.ramon.proyectogestorgastos.model.data.getPorcentajeTipo
import zamudio.ramon.proyectogestorgastos.model.data.getTiposInGastos
import zamudio.ramon.proyectogestorgastos.ui.theme.BackgroundRed
import zamudio.ramon.proyectogestorgastos.ui.theme.DarkGray
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupFieldBackground
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupSuccessBackground
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.ui.theme.Purple80
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.ui.theme.OffWhite
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ColumnaGastos(gastos: List<Gasto>) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        gastos
            .sortedByDescending { it.fecha }
            .take(3)
            .forEach { gasto ->
                BannerGasto(gasto)
            }
    }
}

@Composable
fun ColumnaGastosPorFiltro(
    filtro: String,
    gastos: List<Gasto>,
    onEditar: ((Gasto) -> Unit)? = null,
    onSolicitarEliminar: ((Gasto) -> Unit)? = null
) {
    val filtroLower = filtro.lowercase()

    val gastosAgrupados = when (filtroLower) {
        "todo" -> gastos.groupBy { "Todos tus gastos" }
        "dia" -> gastos.groupBy { "${it.fecha.dayOfMonth} ${it.fecha.month.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-MX"))
            .replaceFirstChar { c -> c.uppercase() }} ${it.fecha.year}" }
        "mes" -> gastos.groupBy {
            val nombreMes = it.fecha.month
                .getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-MX"))
                .replaceFirstChar { c -> c.uppercase() }

            "$nombreMes ${it.fecha.year}"
        }
        else -> {
            val gastosFiltrados = gastos.filter { it.tipo.toString().equals(filtro, ignoreCase = true) }
            gastosFiltrados.groupBy { it.tipo.toString().lowercase().replaceFirstChar { c -> c.uppercase() }}
        }
    }
    Column(Modifier.heightIn(max= 800.dp)) {
        LazyColumn(modifier = Modifier.padding(5.dp)) {
            gastosAgrupados.forEach { (encabezado, gastosDelGrupo) ->
                item {
                    Text(
                        text = encabezado,
                        style = Typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                items(gastosDelGrupo) { gasto ->
                    BannerGasto(
                        gasto,
                        onEditar = onEditar?.let { editar -> { editar(gasto) } },
                        onSolicitarEliminar = onSolicitarEliminar?.let { solicitar -> { solicitar(gasto) } }
                    )
                }
            }
        }
    }
}

@Composable
fun RowDeFiltros(
    gastos: List<Gasto>,
    filtroSeleccionado: String,
    onFiltroSelected: (String) -> Unit
) {
    val tipos = getTiposInGastos(gastos)

    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FiltroChip(
                texto = "Todo",
                seleccionado = filtroSeleccionado.equals("todo", ignoreCase = true),
                onClick = { onFiltroSelected("todo") },
            )
        }
        item {
            FiltroChip(
                texto = "Día",
                seleccionado = filtroSeleccionado.equals("dia", ignoreCase = true),
                onClick = { onFiltroSelected("dia") }
            )
        }
        item {
            FiltroChip(
                texto = "Mes",
                seleccionado = filtroSeleccionado.equals("mes", ignoreCase = true),
                onClick = { onFiltroSelected("mes") }
            )
        }
        items(tipos) { tipo ->
            val esSeleccionado = filtroSeleccionado.equals(tipo.toString(), ignoreCase = true)
            FiltroChip(
                texto = tipo.toString(),
                seleccionado = esSeleccionado,
                colorActivo = tipo.color,
                onClick = { onFiltroSelected(tipo.toString()) }
            )
        }
    }
}

@Composable
fun FiltroChip(texto: String, seleccionado: Boolean, colorActivo: Color = PurpleButton, onClick: () -> Unit) {
    val colorFondo = if (seleccionado) colorActivo else MaterialTheme.colorScheme.secondary
    val colorTexto = if (seleccionado) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondary

    Box(
        modifier = Modifier
            .background(color = colorFondo, shape = RoundedCornerShape(30.dp))
            .border(
                width = 1.dp,
                color = if (seleccionado) Color.Transparent else Color.LightGray,
                shape = RoundedCornerShape(30.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text = texto.lowercase()
            .replaceFirstChar { it.titlecase() }, color = colorTexto, style = Typography.bodyMedium)
    }
}

@Composable
fun BannerGasto(gasto: Gasto, onEditar: (() -> Unit)? = null, onSolicitarEliminar: (() -> Unit)? = null) {
    var verTicket by remember { mutableStateOf(false) }
    var menuAbierto by remember { mutableStateOf(false) }
    var offsetX by remember(gasto.id) { mutableFloatStateOf(0f) }
    val offsetAnimado by animateFloatAsState(offsetX, label = "swipe-delete")
    val umbralDeslizamiento = with(LocalDensity.current) { 88.dp.toPx() }
    val tieneAcciones = onEditar != null || onSolicitarEliminar != null
    val forma = RoundedCornerShape(10.dp)

    Box(
        Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 2.dp)
            .clip(forma).background(MaterialTheme.colorScheme.errorContainer)
    ) {
        if (onSolicitarEliminar != null) {
            Row(Modifier.align(Alignment.CenterStart).padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onSolicitarEliminar() }) {
                    Icon(painter = painterResource(R.drawable.ic_delete), contentDescription = "Solicitar eliminación de ${gasto.nombre}",
                        tint = MaterialTheme.colorScheme.onErrorContainer)
                }
                Text("Eliminar", color = MaterialTheme.colorScheme.onErrorContainer, style = Typography.labelMedium)
            }
        }

        Row(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(offsetAnimado.roundToInt(), 0) }
            .background(color = MaterialTheme.colorScheme.secondary, shape = forma)
            .clickable(enabled = tieneAcciones) { menuAbierto = true }
            .draggable(
                orientation = Orientation.Horizontal,
                enabled = onSolicitarEliminar != null,
                state = rememberDraggableState { delta ->
                    offsetX = (offsetX + delta).coerceIn(0f, umbralDeslizamiento * 1.25f)
                },
                onDragStopped = {
                    offsetX = if (offsetX >= umbralDeslizamiento) umbralDeslizamiento else 0f
                }
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .background(color = Purple80, shape = CircleShape)
                    .size(30.dp)
            )
            Image(
                painter = painterResource(gasto.imagen),
                contentDescription = "${gasto.nombre} imagen",
                modifier = Modifier.size(20.dp)
            )
        }
        Column(Modifier.padding(5.dp).weight(1f)) {
            Text(gasto.nombre.lowercase()
                .replaceFirstChar { it.titlecase() }, style = Typography.titleMedium, color = MaterialTheme.colorScheme.onSecondary)
            Text(
                "${gasto.tipo.toString().lowercase()
                    .replaceFirstChar { it.titlecase() }} • ${gasto.fecha.dayOfMonth}/${gasto.fecha.month}",
                style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSecondary
            )
        }
        if (gasto.comprobantePath != null) {
            Icon(painterResource(R.drawable.ic_recipt), contentDescription = "Ver ticket",
                modifier = Modifier.size(20.dp).clickable { verTicket = true })
        }
        Column(Modifier.padding(end = 10.dp), horizontalAlignment = Alignment.End) {
            Text("$${gasto.cantidad}", style = Typography.titleMedium, color = MaterialTheme.colorScheme.onSecondary)
            Text(gasto.tipoPago.toString().lowercase()
                .replaceFirstChar { it.titlecase() }, style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSecondary)
            DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                onEditar?.let { editar ->
                    DropdownMenuItem(text = { Text("Editar") }, onClick = { menuAbierto = false; editar() })
                }
                if (onSolicitarEliminar != null) {
                    DropdownMenuItem(text = { Text("Eliminar") }, onClick = { menuAbierto = false; onSolicitarEliminar() })
                }
            }
        }
        }
    }

    if (verTicket) {
        AlertDialog(
            onDismissRequest = { verTicket = false },
            confirmButton = { TextButton(onClick = { verTicket = false }) { Text("Cerrar") } },
            text = {
                FotoIcono(gasto.comprobantePath, R.drawable.ic_recipt, "Ticket",
                    Modifier.fillMaxWidth().height(400.dp))
            }
        )
    }
}

@Composable
fun BannerBalance(gastos: Double, ingresos: Double) {
    var oculto by remember { mutableStateOf(false) }
    Column(
        Modifier
            .background(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(10.dp))
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("BALANCE TOTAL", style = Typography.titleMedium, color = MaterialTheme.colorScheme.onSecondary)
            IconButton({ oculto = !oculto }) {
                Icon(
                    painter = painterResource(if (oculto) R.drawable.ic_ojo_cerrado else R.drawable.ic_ojo_abierto),
                    contentDescription = if (oculto) "Mostrar balance" else "Ocultar balance",
                    tint = MaterialTheme.colorScheme.onSecondary
                )
            }
        }
        Spacer(Modifier.size(5.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            val balance = ingresos - gastos
            Text(if (oculto) "$ ••••" else "$${"%.2f".format(balance)}", style = Typography.headlineLarge, color = MaterialTheme.colorScheme.onSecondary)
            Spacer(Modifier.width(4.dp))
            Text("MXN", style = Typography.bodySmall, color = MaterialTheme.colorScheme.onSecondary)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .background(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(10.dp))
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                Modifier
                    .background(color = GroupSuccessBackground, shape = RoundedCornerShape(10.dp))
                    .padding(10.dp).weight(1f)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(painter = painterResource(R.drawable.ic_gastos), contentDescription = "gastos",
                        tint = DarkGray, modifier = Modifier.rotate(180f))
                    Text("Ingresos del mes", style = Typography.labelMedium, color = DarkGray)
                }
                Text(if (oculto) "+$ ••••" else "+$${ingresos}", style = Typography.titleMedium, color = DarkGray)
            }
            Column(
                Modifier
                    .background(color = BackgroundRed, shape = RoundedCornerShape(10.dp))
                    .padding(10.dp).weight(1f)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(painter = painterResource(R.drawable.ic_gastos), contentDescription = "gastos",
                        tint = DarkGray)
                    Text("Gastos del mes", style = Typography.labelMedium, color = DarkGray)
                }
                Text(if (oculto) "-$ ••••" else "-$${gastos}", style = Typography.titleMedium, color = DarkGray)
            }
        }
    }
}

@Composable
fun BannerDistribucion(gastos: List<Gasto>) {
    Column(
        Modifier
            .background(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(10.dp))
            .fillMaxWidth()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val tipos = getTiposInGastos(gastos)
        val gastosTotales = getGastosTotales(gastos)

        Text("Distribución de Gastos", style = Typography.titleMedium,
            color = MaterialTheme.colorScheme.onSecondary)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(10.dp))
        ) {
            tipos.forEach { tipo ->
                val fraccion = if (gastosTotales > 0) {
                    (getGastosTotales(getGastosByTipo(gastos, tipo)) / gastosTotales).toFloat()
                } else 0f
                if (fraccion > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(fraccion)
                            .fillMaxHeight()
                            .background(tipo.color)
                    )
                }
            }
        }

        val celdasPorFila = tipos.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            celdasPorFila.forEach { fila ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    fila.forEach { tipo ->
                        Box(modifier = Modifier.weight(1f)) {
                            CeldaTipoGasto(tipo, gastos)
                        }
                    }
                    if (fila.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun CeldaTipoGasto(tipo: Tipo, gastos: List<Gasto>) {
    Column(
        Modifier
            .background(color = MaterialTheme.colorScheme.secondary
                , shape = RoundedCornerShape(10.dp))
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                Modifier
                    .background(color = tipo.color, shape = CircleShape)
                    .size(15.dp)
            )
            Text(tipo.toString().lowercase()
                .replaceFirstChar { it.titlecase() },
                style = Typography.bodyLarge, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondary)
        }
        Spacer(Modifier.height(4.dp))
        Row {
            val porcentaje = getPorcentajeTipo(
                getGastosTotales(getGastosByTipo(gastos, tipo)),
                getGastosTotales(gastos)
            )
            Text("$porcentaje%", style = Typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondary)
            Text(" • ", style = Typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondary)
            Text("$${getGastosTotales(getGastosByTipo(gastos, tipo))} MXN", style = Typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondary)
        }
    }
}

@Composable
fun GraficaGastos(gastos: List<Gasto>, presupuestoAsignado: Double = 0.0) {
    var posicion = -90f
    val tipos = getTiposInGastos(gastos)
    val gastosTotales = getGastosTotales(gastos)
    val strokeWidthPx = with(LocalDensity.current) { 15.dp.toPx() }
    Column(Modifier
        .background(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(10.dp))
        .fillMaxWidth()
        .padding(15.dp)) {
        Text("Gastos Totales", style = Typography.labelLarge, color = MaterialTheme.colorScheme.onSecondary)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$$gastosTotales", style = Typography.headlineLarge, color = MaterialTheme.colorScheme.onSecondary)
            Text("Presupuesto asignado: $" + "%.2f".format(presupuestoAsignado) + " MXN", color = MaterialTheme.colorScheme.onSecondary, style = Typography.bodySmall)
            Box(modifier = Modifier.fillMaxWidth().padding(10.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(50.dp * 2f)){
                    drawArc(color = OffWhite, posicion, 360f, false,
                        style = Stroke(strokeWidthPx, cap=StrokeCap.Round))
                }
                tipos.forEach { tipo->
                    val fraccion = if (gastosTotales > 0) {
                        (getGastosTotales(getGastosByTipo(gastos, tipo)) / gastosTotales).toFloat()
                    } else 0f
                    Canvas(Modifier.size(50.dp * 2f)){
                        drawArc(color= tipo.color, posicion, 360f * fraccion, false,
                            style = Stroke(strokeWidthPx, cap=StrokeCap.Round))
                        posicion += 360f * fraccion
                    }
                }
            }
            val celdasPorFila = tipos.chunked(2)
            Column(Modifier.background(color = MaterialTheme.colorScheme.tertiary, shape = RoundedCornerShape(10.dp))
                .fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                celdasPorFila.forEach { fila ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        fila.forEach { tipo ->
                            Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    Modifier.background(color = tipo.color, shape = CircleShape)
                                        .size(15.dp)
                                )
                                Text(tipo.toString().lowercase().replaceFirstChar { it.uppercaseChar() } + ": " +
                                        getPorcentajeTipo(getGastosTotales(getGastosByTipo(gastos, tipo)), gastosTotales)
                                    + "%", style = Typography.labelMedium, color = MaterialTheme.colorScheme.onTertiary)
                            }
                        }
                        if (fila.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BannerPromedioDiario(gastos: List<Gasto>) {
    val fechaActual = LocalDate.now()
    val gastosMesActual = gastos.filter {
        it.fecha.month == fechaActual.month && it.fecha.year == fechaActual.year
    }

    val totalGastadoMes = getGastosTotales(gastosMesActual)
    val diasDelMes = fechaActual.lengthOfMonth()
    val promedioDiario = if (diasDelMes > 0) totalGastadoMes / diasDelMes else 0.0
    Row(modifier = Modifier
        .background(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(10.dp))
        .fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Icon(painterResource(R.drawable.ic_promedio), contentDescription = "promedio",
            tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(30.dp))
        Column() {
            Text("Promedio Diario", style = Typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondary)
            Spacer(modifier = Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$${"%.2f".format(promedioDiario)}",
                    style = Typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSecondary
                )
                Text(
                    text = " MXN",
                    style = Typography.labelMedium, color = MaterialTheme.colorScheme.onSecondary
                )
            }
        }
    }
}

@Composable
fun ColumnaGastosVSEstimado(gastos: List<Gasto>, categorias: List<CategoriaPresupuesto>) {
    Column(modifier = Modifier.background(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(10.dp))
        .fillMaxWidth().padding(15.dp)) {
        Text(text = "Gastado VS Presupuesto", style = Typography.titleSmall, color = MaterialTheme.colorScheme.onSecondary)
        Spacer(modifier = Modifier.height(10.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (categorias.isEmpty()) {
                Text("Aún no tienes categorías en tu presupuesto.", style = Typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondary)
            }
            // Se compara lo gastado en cada categoría contra el límite que tiene en Presupuesto
            categorias.forEach { categoria ->
                val gastado = getGastosTotales(gastos.filter { it.categoria.equals(categoria.nombre, ignoreCase = true) })
                val estimado = categoria.limite
                val porcentajeBarra = if (estimado > 0) {
                    (gastado / estimado).coerceIn(0.0, 1.0).toFloat()
                } else 0f

                val excedePresupuesto = gastado > estimado && estimado > 0

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = categoria.nombre,
                            style = Typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                        Row() {
                            Text(
                                text = "$${"%.2f".format(gastado)}",
                                style = Typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (excedePresupuesto) Color.Red else MaterialTheme.colorScheme.onSecondary
                            )
                            Text(text = "/$${"%.2f".format(estimado)}",
                                style = Typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondary)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(GroupFieldBackground)
                    ) {
                        if (porcentajeBarra > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fraction = porcentajeBarra)
                                    .background(color = if (excedePresupuesto) Color.Red else categoria.color)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BannerGastoPreview() {
    BannerBalance(getGastosTotales(gastosMock), 40000.0)
}
