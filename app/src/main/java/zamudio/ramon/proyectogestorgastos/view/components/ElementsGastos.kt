package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.Icons
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import zamudio.ramon.proyectogestorgastos.model.domain.CategoriaPresupuestoUsuario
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoPago
import zamudio.ramon.proyectogestorgastos.model.domain.getGastosTotales
import zamudio.ramon.proyectogestorgastos.viewmodel.CategoriaGastoUiState
import zamudio.ramon.proyectogestorgastos.viewmodel.GraficosUiState
import zamudio.ramon.proyectogestorgastos.ui.theme.BackgroundRed
import zamudio.ramon.proyectogestorgastos.ui.theme.DarkGray
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupFieldBackground
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupSuccessBackground
import zamudio.ramon.proyectogestorgastos.ui.theme.LightOrange
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.ui.theme.Purple80
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.ui.theme.OffWhite
import zamudio.ramon.proyectogestorgastos.ui.theme.colorMontoIngreso
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private fun formatearMontoConSigno(gasto: Gasto): String =
    "${if (gasto.esIngreso) "+" else "-"}$${gasto.cantidad.formatoDinero()}"

@Composable
fun ColumnaGastos(gastos: List<Gasto>) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        gastos.forEach { gasto -> BannerGasto(gasto) }
    }
}

@Composable
fun ColumnaGastosPorFiltro(
    filtro: String,
    gastos: List<Gasto>,
    onEditar: ((Gasto) -> Unit)? = null,
    onEliminar: ((Gasto) -> Unit)? = null
) {
    val filtroLower = filtro.lowercase()

    val gastosAgrupados = when (filtroLower) {
        "todo" -> gastos.groupBy { if (gastos.any { gasto -> gasto.esIngreso }) "Todos tus movimientos" else "Todos tus gastos" }
        "dia" -> gastos.groupBy { "${it.fecha.dayOfMonth} ${it.fecha.month.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-MX"))
            .replaceFirstChar { c -> c.uppercase() }} ${it.fecha.year}" }
        "mes" -> gastos.groupBy {
            val nombreMes = it.fecha.month
                .getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-MX"))
                .replaceFirstChar { c -> c.uppercase() }

            "$nombreMes ${it.fecha.year}"
        }
        "ingresos" -> gastos.groupBy { "Tus ingresos" }
        else -> {
            gastos.filter { !it.esIngreso && it.categoriaPresupuesto.name.equals(filtro, ignoreCase = true) }
                .groupBy { it.categoriaPresupuesto.nombre }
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
                items(gastosDelGrupo, key = { it.uuid }) { gasto ->
                    BannerGasto(
                        gasto,
                        onEditar = onEditar?.let { editar -> { editar(gasto) } },
                        onEliminar = onEliminar?.let { eliminar -> { eliminar(gasto) } }
                    )
                }
            }
        }
    }
}

@Composable
fun RowDeFiltros(
    categorias: List<CategoriaPresupuesto>,
    filtroSeleccionado: String,
    mostrarFiltroIngresos: Boolean = false,
    onFiltroSelected: (String) -> Unit
) {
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
        if (mostrarFiltroIngresos) {
            item {
                FiltroChip(
                    texto = "Ingresos",
                    seleccionado = filtroSeleccionado.equals("ingresos", ignoreCase = true),
                    onClick = { onFiltroSelected("ingresos") }
                )
            }
        }
        items(categorias) { tipo ->
            val esSeleccionado = filtroSeleccionado.equals(tipo.name, ignoreCase = true)
            FiltroChip(
                texto = tipo.nombre,
                seleccionado = esSeleccionado,
                colorActivo = tipo.color,
                onClick = { onFiltroSelected(tipo.name) }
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
fun BannerGasto(gasto: Gasto, onEditar: (() -> Unit)? = null, onEliminar: (() -> Unit)? = null) {
    var verTicket by remember { mutableStateOf(false) }
    var menuAbierto by remember { mutableStateOf(false) }
    var confirmarEliminar by remember { mutableStateOf(false) }
    var offsetX by remember(gasto.uuid) { mutableFloatStateOf(0f) }
    val offsetAnimado by animateFloatAsState(offsetX, label = "swipe-delete")
    val umbralDeslizamiento = with(LocalDensity.current) { 64.dp.toPx() }
    val tieneAcciones = onEditar != null || onEliminar != null || gasto.comprobantePath != null
    val forma = RoundedCornerShape(10.dp)

    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .clip(forma)
            .draggable(
                orientation = Orientation.Horizontal,
                enabled = onEliminar != null,
                state = rememberDraggableState { delta ->
                    offsetX = (offsetX + delta).coerceIn(-umbralDeslizamiento * 1.25f, umbralDeslizamiento * 1.25f)
                },
                onDragStopped = {
                    if (kotlin.math.abs(offsetX) >= umbralDeslizamiento) confirmarEliminar = true
                    offsetX = 0f
                }
            )
            .background(MaterialTheme.colorScheme.errorContainer)
    ) {
        if (onEliminar != null) {
            Row(
                Modifier.align(if (offsetX < 0) Alignment.CenterEnd else Alignment.CenterStart).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Text("Eliminar", color = MaterialTheme.colorScheme.onErrorContainer, style = Typography.labelMedium)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetAnimado.roundToInt(), 0) }
                .background(color = MaterialTheme.colorScheme.secondary, shape = forma)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
                .clickable(enabled = tieneAcciones) { menuAbierto = true }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        color = if (gasto.esIngreso) GroupSuccessBackground else Purple80,
                        shape = RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(gasto.categoriaPresupuesto.icono),
                    contentDescription = "${gasto.nombre} imagen",
                    modifier = Modifier.size(23.dp)
                )
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    gasto.nombre.lowercase().replaceFirstChar { it.titlecase() },
                    style = Typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondary,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    "${if (gasto.esIngreso) "Ingreso" else gasto.categoriaPresupuesto.nombre} • ${gasto.fecha.dayOfMonth} ${gasto.fecha.month.getDisplayName(TextStyle.SHORT, Locale("es", "MX")).replaceFirstChar { it.titlecase() }}",
                    style = Typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    formatearMontoConSigno(gasto),
                    style = Typography.titleMedium,
                    color = if (gasto.esIngreso) colorMontoIngreso() else MaterialTheme.colorScheme.onSecondary,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (gasto.comprobantePath != null) {
                        Icon(
                            painter = painterResource(R.drawable.ic_recipt),
                            contentDescription = "Tiene comprobante",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = when (gasto.tipoPago) {
                            TipoPago.EFECTIVO -> Icons.Default.Payments
                            TipoPago.TARJETA -> Icons.Default.CreditCard
                        },
                        contentDescription = when (gasto.tipoPago) {
                            TipoPago.EFECTIVO -> "Pago en efectivo"
                            TipoPago.TARJETA -> "Pago con tarjeta"
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                            .padding(5.dp)
                            .size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    if (gasto.comprobantePath != null) {
                        DropdownMenuItem(
                            text = { Text("Ver comprobante") },
                            onClick = { menuAbierto = false; verTicket = true }
                        )
                    }
                    onEditar?.let { editar ->
                        DropdownMenuItem(text = { Text("Editar") }, onClick = { menuAbierto = false; editar() })
                    }
                    if (onEliminar != null) {
                        DropdownMenuItem(text = { Text("Eliminar") }, onClick = { menuAbierto = false; confirmarEliminar = true })
                    }
                }
            }
        }
    }

    if (confirmarEliminar && onEliminar != null) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("Eliminar movimiento") },
            text = { Text("¿Seguro que quieres eliminar \"${gasto.nombre}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { confirmarEliminar = false; onEliminar() }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") } }
        )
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
fun BannerPresupuestoDelMes(gastadoDelMes: Double, presupuestoMensual: Double, ingresosDelMes: Double) {
    Column(
        Modifier
            .background(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(10.dp))
            .fillMaxWidth()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("TU PRESUPUESTO DEL MES", style = Typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (presupuestoMensual <= 0.0) {
            Text("Aún no defines tu presupuesto del mes. Hazlo en la sección Presupuesto.",
                style = Typography.bodySmall, color = MaterialTheme.colorScheme.onSecondary)
            return@Column
        }
        val proporcionGastada = (gastadoDelMes / presupuestoMensual).coerceIn(0.0, 1.0).toFloat()
        val colorBarra = if (gastadoDelMes > presupuestoMensual * 0.9) MaterialTheme.colorScheme.error else PurpleButton
        Text(
            "Llevas $${gastadoDelMes.formatoDinero()} de tus $${presupuestoMensual.formatoDinero()} presupuestados",
            style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondary
        )
        Box(Modifier.fillMaxWidth().height(8.dp).background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(8.dp))) {
            Box(Modifier.fillMaxWidth(proporcionGastada).height(8.dp).background(colorBarra, RoundedCornerShape(8.dp)))
        }
        Text(
            "Te quedan $${(presupuestoMensual - gastadoDelMes).coerceAtLeast(0.0).formatoDinero()} por gastar este mes",
            style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (presupuestoMensual > ingresosDelMes) {
            Text(
                "⚠ Tu presupuesto supera tus ingresos de este mes ($${ingresosDelMes.formatoDinero()} MXN).",
                style = Typography.labelSmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun BannerBalance(balanceTotal: Double, gastosDelMes: Double, ingresosDelMes: Double) {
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
            Text(if (oculto) "$ ••••" else "${if (balanceTotal < 0) "-" else ""}$${kotlin.math.abs(balanceTotal).formatoDinero()}", style = Typography.headlineLarge, color = MaterialTheme.colorScheme.onSecondary)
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
                    Icon(imageVector = Icons.AutoMirrored.Filled.TrendingUp, contentDescription = "ingresos",
                        tint = DarkGray)
                    Text("Ingresos del mes", style = Typography.labelMedium, color = DarkGray)
                }
                Text(if (oculto) "+$ ••••" else "+$${ingresosDelMes.formatoDinero()}", style = Typography.titleMedium, color = DarkGray)
            }
            Column(
                Modifier
                    .background(color = BackgroundRed, shape = RoundedCornerShape(10.dp))
                    .padding(10.dp).weight(1f)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.TrendingDown, contentDescription = "gastos",
                        tint = DarkGray)
                    Text("Gastos del mes", style = Typography.labelMedium, color = DarkGray)
                }
                Text(if (oculto) "-$ ••••" else "-$${gastosDelMes.formatoDinero()}", style = Typography.titleMedium, color = DarkGray)
            }
        }
    }
}

@Composable
fun BannerDistribucion(distribucion: List<CategoriaGastoUiState>) {
    val conGasto = distribucion.filter { it.total > 0.0 }
    val totalMes = conGasto.sumOf { it.total }

    Column(
        Modifier
            .background(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(16.dp))
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "¿En qué se fue tu dinero este mes?",
                style = Typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondary
            )
            Text(
                if (conGasto.isEmpty()) "Aún no registras gastos este mes"
                else "$${totalMes.formatoDinero()} MXN en total",
                style = Typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (conGasto.isEmpty()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.tertiary)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painterResource(R.drawable.ic_pie_chart),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    "Registra tu primer gasto y aquí verás el reparto por categoría.",
                    style = Typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Column
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
        ) {
            conGasto.forEach { item ->
                val fraccion = (item.porcentajeDelTotal / 100.0).toFloat()
                if (fraccion > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(fraccion)
                            .fillMaxHeight()
                            .background(item.categoria.color)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            conGasto.sortedByDescending { it.total }.forEach { item ->
                FilaCategoriaGasto(item)
            }
        }
    }
}

@Composable
private fun FilaCategoriaGasto(item: CategoriaGastoUiState) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(item.categoria.color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(item.categoria.icono),
                contentDescription = null,
                tint = item.categoria.color,
                modifier = Modifier.size(19.dp)
            )
        }

        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    item.categoria.nombre,
                    style = Typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondary
                )
                Text(
                    "$${item.total.formatoDinero()}",
                    style = Typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondary
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.tertiary)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth((item.porcentajeDelTotal / 100.0).toFloat().coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(item.categoria.color)
                    )
                }
                Text(
                    "${"%.1f".format(item.porcentajeDelTotal)}%",
                    style = Typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun GraficaGastos(uiState: GraficosUiState) {
    val categorias = uiState.categorias
        .filter { it.total > 0.0 && it.porcentajeDelTotal > 0.0 }
        .sortedByDescending { it.total }
    val strokeWidthPx = with(LocalDensity.current) { 15.dp.toPx() }
    val colorFondoGrafica = MaterialTheme.colorScheme.tertiary
    val formaTarjeta = RoundedCornerShape(22.dp)
    Column(Modifier
        .clip(formaTarjeta)
        .background(color = MaterialTheme.colorScheme.secondary, shape = formaTarjeta)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, formaTarjeta)
        .fillMaxWidth()
        .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "Gastos totales",
                    style = Typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Resumen por categoría",
                    style = Typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                Modifier
                    .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                    .padding(10.dp)
            ) {
                Icon(
                    painterResource(R.drawable.ic_pie_chart),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(Modifier.size(184.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                    drawArc(
                        color = colorFondoGrafica,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(strokeWidthPx, cap = StrokeCap.Round)
                    )
                    var posicion = -90f
                    categorias.forEach { item ->
                        val fraccion = (item.porcentajeDelTotal / 100.0)
                            .toFloat()
                            .coerceIn(0f, 1f)
                        val barrido = 360f * fraccion
                        if (barrido > 0f) {
                            drawArc(
                                color = item.categoria.color,
                                startAngle = posicion,
                                sweepAngle = barrido,
                                useCenter = false,
                                style = Stroke(strokeWidthPx, cap = StrokeCap.Round)
                            )
                            posicion += barrido
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "TOTAL",
                        style = Typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "$${uiState.totalGastos.formatoDinero()}",
                        style = Typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        "MXN",
                        style = Typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.tertiary)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Presupuesto asignado",
                style = Typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiary
            )
            Text(
                "$${uiState.presupuestoAsignado.formatoDinero()} MXN",
                style = Typography.labelLarge,
                color = MaterialTheme.colorScheme.onTertiary,
                fontWeight = FontWeight.Bold
            )
        }

        if (categorias.isEmpty()) {
            Text(
                "Aún no hay gastos para mostrar en este periodo.",
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                style = Typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                "Desglose por categoría",
                style = Typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondary,
                fontWeight = FontWeight.Bold
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                categorias.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.tertiary)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(item.categoria.color.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painterResource(item.categoria.icono),
                                contentDescription = null,
                                tint = item.categoria.color,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    item.categoria.nombre,
                                    style = Typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "$${item.total.formatoDinero()}",
                                    style = Typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(MaterialTheme.colorScheme.secondary)
                                ) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth(
                                                (item.porcentajeDelTotal / 100.0)
                                                    .toFloat()
                                                    .coerceIn(0f, 1f)
                                            )
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(item.categoria.color)
                                    )
                                }
                                Text(
                                    "${"%.1f".format(item.porcentajeDelTotal)}%",
                                    style = Typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BannerPromedioDiario(promedioDiario: Double) {
    Row(modifier = Modifier
        .background(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(10.dp))
        .fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Icon(Icons.Default.Insights, contentDescription = "promedio",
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
fun ColumnaGastosVSEstimado(categorias: List<CategoriaGastoUiState>) {
    Column(modifier = Modifier.background(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(10.dp))
        .fillMaxWidth().padding(15.dp)) {
        Text(text = "Gastado vs presupuesto mensual", style = Typography.titleSmall, color = MaterialTheme.colorScheme.onSecondary)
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
                val sinPresupuesto = categoria.limite <= 0.0
                val colorMonto = when {
                    categoria.excedeLimite -> MaterialTheme.colorScheme.error
                    sinPresupuesto -> LightOrange
                    else -> MaterialTheme.colorScheme.onSecondary
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = categoria.categoria.nombre,
                            modifier = Modifier.weight(1f),
                            style = Typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                        Text(
                            text = if (sinPresupuesto) {
                                "$${categoria.total.formatoDinero()} · Sin presupuesto"
                            } else {
                                "$${categoria.total.formatoDinero()} / $${categoria.limite.formatoDinero()}"
                            },
                            style = Typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colorMonto
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.tertiary)
                    ) {
                        if (categoria.porcentajeDelLimite > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fraction = categoria.porcentajeDelLimite)
                                    .background(color = if (categoria.excedeLimite) MaterialTheme.colorScheme.error else categoria.categoria.color)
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
    BannerBalance(40000.0, getGastosTotales(emptyList()), 40000.0)
}
