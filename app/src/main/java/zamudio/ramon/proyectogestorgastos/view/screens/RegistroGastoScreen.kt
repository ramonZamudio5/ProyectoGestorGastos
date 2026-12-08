package zamudio.ramon.proyectogestorgastos.view.screens

import zamudio.ramon.proyectogestorgastos.ui.theme.GroupBorder
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.Icons
import android.app.DatePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.local.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoPago
import zamudio.ramon.proyectogestorgastos.ui.theme.OffWhite
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.ui.theme.estiloCalendarioSegunTema
import zamudio.ramon.proyectogestorgastos.view.components.BotonPrincipal
import java.time.LocalDate
import java.time.YearMonth
import zamudio.ramon.proyectogestorgastos.view.components.formatoDinero
import zamudio.ramon.proyectogestorgastos.model.domain.MONTO_MAXIMO_PERMITIDO
import zamudio.ramon.proyectogestorgastos.model.domain.calcularGastadoEnElMes
import zamudio.ramon.proyectogestorgastos.model.domain.esTextoMontoValido
import java.time.format.DateTimeFormatter

@Composable
fun RegistroGastoScreen(
    innerPadding: PaddingValues,
    tarjetasDisponibles: List<TarjetaPago> = emptyList(),
    categoriasDeGasto: List<String> = CategoriaPresupuesto.entries.map { it.nombre },
    gastoInicial: Gasto? = null,
    presupuestoMensual: Double = 0.0,
    gastosRegistrados: List<Gasto> = emptyList(),
    onAgregarTarjeta: () -> Unit = {},
    onGuardar: (gasto: Gasto, categoria: String) -> Unit = { _, _ -> }
) {
    var esGasto by rememberSaveable(gastoInicial) { mutableStateOf(gastoInicial?.esIngreso != true) }
    var monto by rememberSaveable(gastoInicial) { mutableStateOf(gastoInicial?.cantidad?.toString() ?: "") }
    var descripcion by rememberSaveable(gastoInicial) { mutableStateOf(gastoInicial?.nombre ?: "") }
    var categoria by rememberSaveable(gastoInicial) {
        mutableStateOf(
            gastoInicial?.categoriaPresupuesto?.nombre ?: ""
        )
    }
    var tipoPago by rememberSaveable(gastoInicial) { mutableStateOf(gastoInicial?.tipoPago?.etiqueta ?: "") }
    var idTarjetaSeleccionada by rememberSaveable(gastoInicial) { mutableStateOf(gastoInicial?.idTarjetaPago) }
    val tarjetaSeleccionada = tarjetasDisponibles.firstOrNull { it.id == idTarjetaSeleccionada }
    var fecha by rememberSaveable(gastoInicial) {
        mutableStateOf(gastoInicial?.fecha?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: "")
    }
    var reciboPath by rememberSaveable(gastoInicial) { mutableStateOf(gastoInicial?.comprobantePath) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val estiloCalendario = estiloCalendarioSegunTema()

    LaunchedEffect(tarjetasDisponibles) {
        if (idTarjetaSeleccionada == null && tarjetasDisponibles.size == 1) {
            idTarjetaSeleccionada = tarjetasDisponibles.first().id
        }
    }

    val receiptPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            // Si ya había uno nuevo se reemplaza; el del gasto original se borra hasta guardar
            if (reciboPath != gastoInicial?.comprobantePath) ImagenesLocales.borrar(reciboPath)
            reciboPath = ImagenesLocales.guardarDesdeUri(context, uri)
        }
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(innerPadding)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            SelectorTipoMovimiento(
                esGasto = esGasto,
                onSeleccionarGasto = {
                    if (!esGasto) {
                        esGasto = true
                        categoria = ""
                        tipoPago = ""
                        idTarjetaSeleccionada = null
                    }
                },
                onSeleccionarIngreso = {
                    if (esGasto) {
                        esGasto = false
                        categoria = ""
                        tipoPago = ""
                        idTarjetaSeleccionada = null
                    }
                }
            )
            CampoRegistro(
                if (esGasto) "Monto del gasto" else "Monto del ingreso",
                monto, { if (esTextoMontoValido(it)) monto = it }, "0.00", KeyboardType.Decimal
            )
            CampoRegistro(
                if (esGasto) "Descripción del gasto" else "Descripción del ingreso",
                descripcion, { descripcion = it },
                if (esGasto) "¿En qué consiste el gasto?" else "¿De dónde proviene el ingreso?"
            )
            SelectorRegistro(
                if (esGasto) "Categoría del gasto" else "Categoría del ingreso",
                categoria,
                if (esGasto) categoriasDeGasto else listOf("Salario", "Ventas", "Otros ingresos"),
            ) { categoria = it }
            SelectorTipoPago(
                label = if (esGasto) "Tipo de pago" else "Método de recepción",
                seleccionado = TipoPago.desdeEtiqueta(tipoPago)
            ) { elegido ->
                tipoPago = elegido.etiqueta
                if (elegido == TipoPago.EFECTIVO) {
                    idTarjetaSeleccionada = null
                }
            }
            val pagoActual = TipoPago.desdeEtiqueta(tipoPago)
            if (esGasto && pagoActual == TipoPago.TARJETA) {
                if (tarjetasDisponibles.isEmpty()) {
                    AvisoSinTarjetas(onAgregarTarjeta)
                } else {
                    SelectorRegistro(
                        "Tarjeta",
                        tarjetaSeleccionada?.let { "${it.banco} •••• ${it.ultimosCuatroDigitos}" }.orEmpty(),
                        tarjetasDisponibles.map { "${it.banco} •••• ${it.ultimosCuatroDigitos}" }
                    ) { opcion ->
                        idTarjetaSeleccionada = tarjetasDisponibles.firstOrNull { "${it.banco} •••• ${it.ultimosCuatroDigitos}" == opcion }?.id
                    }
                }
            }
            Text(
                if (esGasto) "Foto del recibo (opcional)" else "Comprobante del ingreso (opcional)",
                style = Typography.labelLarge, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.secondary)
                    .clickable { receiptPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (reciboPath.isNullOrBlank()) {
                        if (esGasto) "Toca para subir el recibo" else "Toca para subir el comprobante"
                    } else reciboPath!!.substringAfterLast('/'),
                    style = Typography.bodyMedium, color = if (reciboPath.isNullOrBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSecondary
                )
                Icon(
                    painterResource(R.drawable.ic_camara),
                    contentDescription = if (esGasto) "Adjuntar recibo" else "Adjuntar comprobante",
                    tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(24.dp)
                )
            }
            Text("Fecha", style = Typography.labelLarge, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface)
            Row(
                Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(10.dp)).background(
                    MaterialTheme.colorScheme.secondary)
                    .clickable {
                        val fechaBase = convertirTextoAFecha(fecha) ?: LocalDate.now()
                        DatePickerDialog(
                            context,
                            estiloCalendario,
                            { _, year, month, day -> fecha = "%02d/%02d/%04d".format(day, month + 1, year) },
                            fechaBase.year, fechaBase.monthValue - 1, fechaBase.dayOfMonth
                        ).apply { datePicker.maxDate = System.currentTimeMillis() }.show()
                    }.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(R.drawable.ic_calendar_outline), contentDescription = null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(18.dp))
                Text(if (fecha.isBlank()) "dd/mm/aaaa" else fecha, Modifier.padding(start = 10.dp), style = Typography.bodyMedium, color = if (fecha.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSecondary)
            }
            Spacer(Modifier.height(8.dp))
            BotonPrincipal(if (gastoInicial != null) "Guardar Cambios" else if (esGasto) "Agregar Gasto" else "Agregar Ingreso", {
                val cantidad = monto.replace(",", ".").toDoubleOrNull()
                val pagoSeleccionado = TipoPago.desdeEtiqueta(tipoPago)
                val requiereTarjeta = esGasto && pagoSeleccionado != null && pagoSeleccionado != TipoPago.EFECTIVO
                val fechaElegida = convertirTextoAFecha(fecha)
                val error = when {
                    cantidad == null || cantidad <= 0 -> "Ingresa un monto mayor a 0"
                    cantidad > MONTO_MAXIMO_PERMITIDO -> "El monto no puede ser mayor a \$${MONTO_MAXIMO_PERMITIDO.formatoDinero()}"
                    categoria.isBlank() -> "Selecciona una categoría"
                    pagoSeleccionado == null -> if (esGasto) "Selecciona el tipo de pago" else "Selecciona el método de recepción"
                    requiereTarjeta && tarjetaSeleccionada == null -> "Selecciona la tarjeta con la que pagaste"
                    fechaElegida == null -> "Selecciona la fecha"
                    fechaElegida.isAfter(LocalDate.now()) -> "La fecha no puede ser posterior a hoy"
                    esGasto && presupuestoMensual > 0.0 -> {
                        val disponible = presupuestoMensual - calcularGastadoEnElMes(gastosRegistrados, YearMonth.from(fechaElegida), gastoInicial?.id)
                        if (cantidad > disponible) {
                            "El gasto supera tu presupuesto mensual disponible (\$${disponible.coerceAtLeast(0.0).formatoDinero()} MXN)"
                        } else null
                    }
                    else -> null
                }
                if (error != null || cantidad == null || pagoSeleccionado == null || fechaElegida == null) {
                    Toast.makeText(context, error ?: "Revisa los datos", Toast.LENGTH_SHORT).show()
                    return@BotonPrincipal
                }
                val categoriaEnum = CategoriaPresupuesto.entries.firstOrNull {
                    it.nombre.equals(categoria, ignoreCase = true) ||
                        it.name.equals(categoria, ignoreCase = true)
                } ?: CategoriaPresupuesto.OTROS
                val gasto = Gasto(
                    id = gastoInicial?.id ?: 0,
                    usuarioUuid = gastoInicial?.usuarioUuid.orEmpty(),
                    nombre = descripcion.trim().ifBlank { categoria },
                    categoriaPresupuesto = categoriaEnum,
                    cantidad = cantidad,
                    fecha = fechaElegida,
                    tipoPago = pagoSeleccionado,
                    idTarjetaPago = if (requiereTarjeta) tarjetaSeleccionada?.id else null,
                    esIngreso = !esGasto,
                    comprobantePath = reciboPath
                )
                onGuardar(gasto, categoria)
            }, R.drawable.ic_anadir)
        }
    }
}

private fun convertirTextoAFecha(texto: String): LocalDate? =
    runCatching { LocalDate.parse(texto, DateTimeFormatter.ofPattern("dd/MM/yyyy")) }.getOrNull()

@Composable
private fun AvisoSinTarjetas(onAgregarTarjeta: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.secondary).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "No tienes tarjetas registradas.",
            Modifier.weight(1f),
            style = Typography.bodySmall, color = MaterialTheme.colorScheme.error
        )
        TextButton(onClick = onAgregarTarjeta) {
            Icon(painterResource(R.drawable.ic_anadir), contentDescription = null, tint = PurpleButton, modifier = Modifier.size(16.dp))
            Text("Agregar tarjeta", Modifier.padding(start = 4.dp), style = Typography.labelLarge, color = PurpleButton, fontWeight = FontWeight.SemiBold)
        }
    }
}


@Composable
private fun SelectorTipoPago(
    label: String,
    seleccionado: TipoPago?,
    onSeleccionar: (TipoPago) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            label, style = Typography.labelLarge, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OpcionTipoPago(
                texto = TipoPago.EFECTIVO.etiqueta,
                icono = Icons.Default.Payments,
                seleccionada = seleccionado == TipoPago.EFECTIVO,
                modifier = Modifier.weight(1f)
            ) { onSeleccionar(TipoPago.EFECTIVO) }
            OpcionTipoPago(
                texto = TipoPago.TARJETA.etiqueta,
                icono = Icons.Default.CreditCard,
                seleccionada = seleccionado == TipoPago.TARJETA,
                modifier = Modifier.weight(1f)
            ) { onSeleccionar(TipoPago.TARJETA) }
        }
    }
}

@Composable
private fun OpcionTipoPago(
    texto: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    seleccionada: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val colorBorde = animateColorAsState(
        targetValue = if (seleccionada) PurpleButton else Color.Transparent,
        label = "Borde tipo pago"
    )
    val colorFondo = animateColorAsState(
        targetValue = if (seleccionada) PurpleButton.copy(alpha = 0.12f) else MaterialTheme.colorScheme.secondary,
        label = "Fondo tipo pago"
    )
    val colorContenido = animateColorAsState(
        targetValue = if (seleccionada) PurpleButton else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "Contenido tipo pago"
    )

    Column(
        modifier
            .height(76.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colorFondo.value)
            .border(
                width = if (seleccionada) 2.dp else 1.dp,
                color = if (seleccionada) colorBorde.value else GroupBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = colorContenido.value,
            modifier = Modifier.size(26.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            texto,
            style = Typography.labelLarge,
            fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal,
            color = colorContenido.value
        )
    }
}
@Composable
private fun SelectorTipoMovimiento(
    esGasto: Boolean,
    onSeleccionarGasto: () -> Unit,
    onSeleccionarIngreso: () -> Unit
) {
    BoxWithConstraints(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.secondary).padding(4.dp)
    ) {
        val anchoOpcion = maxWidth / 2
        val desplazamiento = animateDpAsState(
            targetValue = if (esGasto) 0.dp else anchoOpcion,
            label = "Desplazamiento selector gasto ingreso"
        )
        Box(
            Modifier.offset(x = desplazamiento.value).width(anchoOpcion).height(38.dp)
                .clip(RoundedCornerShape(8.dp)).background(PurpleButton)
        )
        Row(Modifier.fillMaxWidth()) {
            OpcionTipoMovimiento("Gasto", esGasto, Modifier.weight(1f), onSeleccionarGasto)
            OpcionTipoMovimiento("Ingreso", !esGasto, Modifier.weight(1f), onSeleccionarIngreso)
        }
    }
}

@Composable
private fun OpcionTipoMovimiento(
    texto: String,
    seleccionada: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val colorTexto = animateColorAsState(
        targetValue = if (seleccionada) OffWhite else MaterialTheme.colorScheme.onSecondary,
        label = "Color texto tipo movimiento"
    )
    Box(
        modifier.height(38.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, style = Typography.labelLarge, color = colorTexto.value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CampoRegistro(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = Typography.labelLarge, fontWeight = FontWeight.SemiBold
            , color = MaterialTheme.colorScheme.onSurface)
        OutlinedTextField(
            value, onValueChange, modifier = Modifier.fillMaxWidth().height(52.dp),
            placeholder = { Text(placeholder, style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(10.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurpleButton, unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.tertiary, unfocusedContainerColor = MaterialTheme.colorScheme.secondary
            )
        )
    }
}

@Composable
private fun SelectorRegistro(label: String, seleccionado: String, opciones: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = Typography.labelLarge, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface)
        Box {
            Surface(
                modifier = Modifier.fillMaxWidth().height(48.dp).clickable { expanded = true },
                shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondary
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        seleccionado.ifBlank { "Selecciona una opción" },
                        style = Typography.bodyMedium,
                        color = if (seleccionado.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSecondary
                    )
                    Icon(
                        painterResource(R.drawable.ic_keyboard_down),
                        contentDescription = if (expanded) "Cerrar opciones" else "Mostrar opciones",
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.width(280.dp)) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion) },
                        onClick = { onSelect(opcion); expanded = false }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegistroGastoPreview() {
    RegistroGastoScreen(PaddingValues())
}
