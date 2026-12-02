package zamudio.ramon.proyectogestorgastos.view.screens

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import zamudio.ramon.proyectogestorgastos.model.data.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.model.data.categoriasGasto
import zamudio.ramon.proyectogestorgastos.model.data.categoriasIngreso
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Tipo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TipoPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TipoTarjeta
import zamudio.ramon.proyectogestorgastos.model.data.tarjetasPagoMock
import zamudio.ramon.proyectogestorgastos.model.data.toIconoGasto
import zamudio.ramon.proyectogestorgastos.model.data.toTipoGasto
import zamudio.ramon.proyectogestorgastos.ui.theme.OffWhite
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.view.components.BotonPrincipal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar

@Composable
fun RegistroGastoScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    onNavigateToPerfil: () -> Unit = {},
    onNavigateToPrincipal: () -> Unit = {},
    onNavigateToPresupuesto: () -> Unit = {},
    tarjetasDisponibles: List<TarjetaPago> = emptyList(),
    // Categorías del presupuesto del usuario
    categoriasDeGasto: List<String> = categoriasGasto,
    // Con un gasto aquí la pantalla sirve para editarlo
    gastoInicial: Gasto? = null,
    // Recibe el gasto y el nombre de la categoría (para sumarlo a su presupuesto)
    onGuardar: (gasto: Gasto, categoria: String) -> Unit = { _, _ -> }
) {
    var esGasto by remember(gastoInicial) { mutableStateOf(gastoInicial?.esIngreso != true) }
    var monto by remember(gastoInicial) { mutableStateOf(gastoInicial?.cantidad?.toString() ?: "") }
    var descripcion by remember(gastoInicial) { mutableStateOf(gastoInicial?.nombre ?: "") }
    var categoria by remember(gastoInicial) { mutableStateOf(gastoInicial?.categoria ?: "") }
    var tipoPago by remember(gastoInicial) { mutableStateOf(gastoInicial?.tipoPago?.etiqueta ?: "") }
    var tarjetaSeleccionada by remember(gastoInicial, tarjetasDisponibles) {
        mutableStateOf(tarjetasDisponibles.firstOrNull { it.id == gastoInicial?.idTarjetaPago })
    }
    var fecha by remember(gastoInicial) {
        mutableStateOf(gastoInicial?.fecha?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: "")
    }
    var reciboPath by remember(gastoInicial) { mutableStateOf(gastoInicial?.comprobantePath) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val receiptPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            // Si ya había uno nuevo se reemplaza; el del gasto original se borra hasta guardar
            if (reciboPath != gastoInicial?.comprobantePath) ImagenesLocales.borrar(reciboPath)
            reciboPath = ImagenesLocales.guardarDesdeUri(context, uri)
        }
    }
    val calendar = Calendar.getInstance()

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
                        tarjetaSeleccionada = null
                    }
                },
                onSeleccionarIngreso = {
                    if (esGasto) {
                        esGasto = false
                        categoria = ""
                        tipoPago = ""
                        tarjetaSeleccionada = null
                    }
                }
            )
            CampoRegistro(
                if (esGasto) "Monto del gasto" else "Monto del ingreso",
                monto, { monto = it }, "0.00", KeyboardType.Decimal
            )
            CampoRegistro(
                if (esGasto) "Descripción del gasto" else "Descripción del ingreso",
                descripcion, { descripcion = it },
                if (esGasto) "¿En qué consiste el gasto?" else "¿De dónde proviene el ingreso?"
            )
            SelectorRegistro(
                if (esGasto) "Categoría del gasto" else "Categoría del ingreso",
                categoria,
                if (esGasto) categoriasDeGasto else categoriasIngreso,
            ) { categoria = it }
            SelectorRegistro(
                if (esGasto) "Tipo de pago" else "Método de recepción",
                tipoPago,
                if (esGasto) TipoPago.entries.map { it.etiqueta }
                else listOf(TipoPago.EFECTIVO, TipoPago.DÉBITO).map { it.etiqueta }
            ) {
                tipoPago = it
                val pagoElegido = TipoPago.desdeEtiqueta(it)
                if (pagoElegido == TipoPago.EFECTIVO) {
                    tarjetaSeleccionada = null
                } else if (tarjetaSeleccionada?.tipoTarjeta?.let { tipo ->
                        (pagoElegido == TipoPago.DÉBITO && tipo != TipoTarjeta.DEBITO) ||
                            (pagoElegido == TipoPago.CRÉDITO && tipo != TipoTarjeta.CREDITO)
                    } == true) {
                    tarjetaSeleccionada = null
                }
            }
            val pagoActual = TipoPago.desdeEtiqueta(tipoPago)
            if (esGasto && (pagoActual == TipoPago.DÉBITO || pagoActual == TipoPago.CRÉDITO)) {
                val tipoRequerido = if (pagoActual == TipoPago.CRÉDITO) TipoTarjeta.CREDITO else TipoTarjeta.DEBITO
                val tarjetasDelTipo = tarjetasDisponibles.filter { it.tipoTarjeta == tipoRequerido }
                if (tarjetasDelTipo.isEmpty()) {
                    Text(
                        "No tienes tarjetas de este tipo registradas. Agrégala en Métodos de pago.",
                        style = Typography.bodySmall, color = MaterialTheme.colorScheme.error
                    )
                }
                SelectorRegistro(
                    "Tarjeta",
                    tarjetaSeleccionada?.let { "${it.banco} •••• ${it.ultimosCuatroDigitos}" }.orEmpty(),
                    tarjetasDelTipo.map { "${it.banco} •••• ${it.ultimosCuatroDigitos}" }
                ) { opcion ->
                    tarjetaSeleccionada = tarjetasDelTipo.firstOrNull { "${it.banco} •••• ${it.ultimosCuatroDigitos}" == opcion }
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
                    style = Typography.bodyMedium, color = if (reciboPath.isNullOrBlank()) Color.Gray else MaterialTheme.colorScheme.onSecondary
                )
                Icon(
                    painterResource(R.drawable.ic_camara),
                    contentDescription = if (esGasto) "Adjuntar recibo" else "Adjuntar comprobante",
                    tint = Color.Black, modifier = Modifier.size(24.dp)
                )
            }
            Text("Fecha", style = Typography.labelLarge, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface)
            Row(
                Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(10.dp)).background(
                    MaterialTheme.colorScheme.secondary)
                    .clickable {
                        DatePickerDialog(context, { _, year, month, day -> fecha = "%02d/%02d/%04d".format(day, month + 1, year) },
                            calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
                    }.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(R.drawable.ic_calendar_outline), contentDescription = null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(18.dp))
                Text(if (fecha.isBlank()) "dd/mm/aaaa" else fecha, Modifier.padding(start = 10.dp), style = Typography.bodyMedium, color = if (fecha.isBlank()) Color.Gray else MaterialTheme.colorScheme.onSecondary)
            }
            Spacer(Modifier.height(8.dp))
            BotonPrincipal(if (gastoInicial != null) "Guardar Cambios" else if (esGasto) "Agregar Gasto" else "Agregar Ingreso", {
                val cantidad = monto.replace(",", ".").toDoubleOrNull()
                val pagoSeleccionado = TipoPago.desdeEtiqueta(tipoPago)
                val requiereTarjeta = esGasto && pagoSeleccionado != null && pagoSeleccionado != TipoPago.EFECTIVO
                val error = when {
                    cantidad == null || cantidad <= 0 -> "Ingresa un monto mayor a 0"
                    categoria.isBlank() -> "Selecciona una categoría"
                    pagoSeleccionado == null -> if (esGasto) "Selecciona el tipo de pago" else "Selecciona el método de recepción"
                    requiereTarjeta && tarjetaSeleccionada == null -> "Selecciona la tarjeta con la que pagaste"
                    fecha.isBlank() -> "Selecciona la fecha"
                    else -> null
                }
                if (error != null || cantidad == null || pagoSeleccionado == null) {
                    Toast.makeText(context, error ?: "Revisa los datos", Toast.LENGTH_SHORT).show()
                    return@BotonPrincipal
                }
                val gasto = Gasto(
                    id = gastoInicial?.id ?: 0,
                    nombre = descripcion.trim().ifBlank { categoria },
                    tipo = categoria.toTipoGasto(),
                    cantidad = cantidad,
                    fecha = LocalDate.parse(fecha, DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    imagen = categoria.toIconoGasto(),
                    tipoPago = pagoSeleccionado,
                    idTarjetaPago = if (requiereTarjeta) tarjetaSeleccionada?.id else null,
                    esIngreso = !esGasto,
                    comprobantePath = reciboPath,
                    categoria = categoria
                )
                onGuardar(gasto, categoria)
            }, R.drawable.ic_anadir)
        }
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
            placeholder = { Text(placeholder, style = Typography.bodyMedium, color = Color.Gray) },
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
                        color = if (seleccionado.isBlank()) Color.Gray else MaterialTheme.colorScheme.onSecondary
                    )
                    Icon(
                        painterResource(R.drawable.ic_keyboard_down),
                        contentDescription = if (expanded) "Cerrar opciones" else "Mostrar opciones",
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
    RegistroGastoScreen(PaddingValues(), {}, {}, {},tarjetasPagoMock)
}
