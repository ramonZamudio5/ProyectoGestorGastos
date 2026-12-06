package zamudio.ramon.proyectogestorgastos.view.screens

import zamudio.ramon.proyectogestorgastos.view.components.FiltroChip
import zamudio.ramon.proyectogestorgastos.view.components.FotoIcono
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.local.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoPago
import zamudio.ramon.proyectogestorgastos.ui.theme.*
import zamudio.ramon.proyectogestorgastos.view.components.BotonPrincipal
import zamudio.ramon.proyectogestorgastos.view.components.ItemMiembroPagador
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun convertirFechaAMillisUtc(fecha: LocalDate): Long =
    fecha.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

@OptIn(ExperimentalMaterial3Api::class)
private object FechasHastaHoy : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
        utcTimeMillis <= convertirFechaAMillisUtc(LocalDate.now())

    override fun isSelectableYear(year: Int): Boolean = year <= LocalDate.now().year
}

@Composable
fun AñadirGastoScreen(
    nombreGrupo: String = "",
    miembros: List<MiembroGrupo> = emptyList(),
    idMiembroActual: Int? = null,
    onAñadirGasto: (gasto: Gasto, idPagador: Int) -> Unit = { _, _ -> },
    onCancelar: () -> Unit = {}
) {
    // Categorías guardadas en Room; mientras cargan se usan las de por defecto
    val categorias = CategoriaPresupuesto.entries
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var monto by remember { mutableStateOf("") }
    var concepto by remember { mutableStateOf("") }
    var categoriaSeleccionadaNombre by remember(categorias) { mutableStateOf(categorias.firstOrNull()?.nombre ?: "") }
    // Por defecto pagó el usuario con sesión
    var pagadorSeleccionadoId by remember(miembros, idMiembroActual) {
        mutableStateOf(miembros.firstOrNull { it.id == idMiembroActual }?.id ?: miembros.firstOrNull()?.id)
    }

    var fechaSeleccionada by remember { mutableStateOf(LocalDate.now()) }
    var mostrarDatePicker by remember { mutableStateOf(false) }
    var ticketPath by remember { mutableStateOf<String?>(null) }
    var tipoPagoSeleccionado by remember { mutableStateOf(TipoPago.EFECTIVO) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            ImagenesLocales.borrar(ticketPath)
            ticketPath = ImagenesLocales.guardarDesdeUri(context, uri)
        }
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = convertirFechaAMillisUtc(fechaSeleccionada),
        selectableDates = FechasHastaHoy
    )
    val formatoFecha = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault()) }
    val coloresCalendario = DatePickerDefaults.colors(
        containerColor = MaterialTheme.colorScheme.secondary,
        titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        headlineContentColor = MaterialTheme.colorScheme.onSecondary,
        weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        subheadContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        navigationContentColor = MaterialTheme.colorScheme.onSecondary,
        yearContentColor = MaterialTheme.colorScheme.onSecondary,
        currentYearContentColor = PurpleButton,
        selectedYearContentColor = OffWhite,
        selectedYearContainerColor = PurpleButton,
        dayContentColor = MaterialTheme.colorScheme.onSecondary,
        disabledDayContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
        selectedDayContentColor = OffWhite,
        selectedDayContainerColor = PurpleButton,
        todayContentColor = PurpleButton,
        todayDateBorderColor = PurpleButton,
        dividerColor = MaterialTheme.colorScheme.tertiary
    )

    if (mostrarDatePicker) {
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        fechaSeleccionada = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                    }
                    mostrarDatePicker = false
                }) {
                    Text("Aceptar", color = PurpleButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            colors = coloresCalendario
        ) {
            DatePicker(state = datePickerState, colors = coloresCalendario)
        }
    }


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = GroupBadgeBackground,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_grupos),
                            contentDescription = null,
                            tint = GroupBadgeText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(nombreGrupo, color = GroupBadgeText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).background(PurpleButton, CircleShape))
                    Text("Gasto compartido", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BackGroundPurple),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "$",
                            color = PurpleButton,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))

                        BasicTextField(
                            value = monto,
                            onValueChange = { nuevoMonto ->
                                if (nuevoMonto.isEmpty() || nuevoMonto.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                    monto = nuevoMonto
                                }
                            },
                            textStyle = TextStyle(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GroupTextPrimary,
                                textAlign = TextAlign.Start
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            cursorBrush = SolidColor(PurpleButton),
                            singleLine = true,
                            modifier = Modifier
                                .width(IntrinsicSize.Min)
                                .defaultMinSize(minWidth = 40.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "MXN",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = OffWhite,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GroupBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_edit),
                                    contentDescription = null,
                                    tint = GrayText,
                                    modifier = Modifier.size(18.dp)
                                )
                                BasicTextField(
                                    value = concepto,
                                    onValueChange = { concepto = it },
                                    textStyle = TextStyle(
                                        fontSize = 14.sp,
                                        color = GroupTextPrimary,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    singleLine = true,
                                    cursorBrush = SolidColor(PurpleButton),
                                    decorationBox = { innerTextField ->
                                        if (concepto.isEmpty()) {
                                            Text("Escribe el concepto...", fontSize = 14.sp, color = GrayText)
                                        }
                                        innerTextField()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Surface(
                            color = GroupBadgeBackground,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_recipt),
                                    contentDescription = null,
                                    tint = PurpleButton,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Categoría", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text("${categorias.size} disponibles", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(categorias) { cat ->
                        val esSeleccionado = cat.nombre == categoriaSeleccionadaNombre
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (esSeleccionado) PurpleButton else MaterialTheme.colorScheme.secondary)
                                .border(1.dp, if (esSeleccionado) Color.Transparent else GroupBorder, RoundedCornerShape(16.dp))
                                .clickable { categoriaSeleccionadaNombre = cat.nombre }
                                .padding(vertical = 12.dp, horizontal = 16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (esSeleccionado) OffWhite.copy(alpha = 0.2f) else cat.colorClaro,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = cat.icono),
                                    contentDescription = cat.nombre,
                                    tint = if (esSeleccionado) OffWhite else cat.color,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                cat.nombre,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (esSeleccionado) OffWhite else MaterialTheme.colorScheme.onSecondary
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GroupBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = "¿Quién pagó el gasto?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                        Text(
                            text = "Selecciona quién cubrió el total",
                            fontSize = 12.sp,
                            color = GroupTextSecondary
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(miembros) { miembro ->
                            ItemMiembroPagador(
                                miembro = miembro,
                                esSeleccionado = miembro.id == pagadorSeleccionadoId,
                                onClick = { pagadorSeleccionadoId = miembro.id },
                                esUsuarioActual = miembro.id == idMiembroActual
                            )
                        }
                    }
                }
            }
        }


        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GroupBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Monto por integrante",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSecondary
                    )

                    val montoDouble = monto.toDoubleOrNull() ?: 0.0
                    val totalMiembros = miembros.size.coerceAtLeast(1)
                    val montoPorPersona = montoDouble / totalMiembros
                    val porcentajePorPersona = 100.0 / totalMiembros

                    miembros.forEach { usuario ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(PurpleButton, RoundedCornerShape(4.dp))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(GroupImagePlaceholder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    FotoIcono(
                                        path = null,
                                        respaldo = R.drawable.ic_add_person,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (usuario.id == idMiembroActual) "${usuario.nombreMostrar} (Tú)" else usuario.nombreMostrar,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onTertiary
                                    )
                                    Text(
                                        text = "${String.format("%.0f", porcentajePorPersona)}% del total",
                                        fontSize = 10.sp,
                                        color = GroupTextSecondary
                                    )
                                }
                            }
                            Text(
                                text = "$${String.format("%.2f", montoPorPersona)} MXN",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                    }

                    Surface(
                        color = BackGroundPurple,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_pie_chart),
                                    contentDescription = null,
                                    tint = PurpleButton,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Total $${String.format("%.2f", montoDouble)} MXN • $${String.format("%.2f", montoPorPersona)} c/u",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PurpleButton
                                )
                            }
                            Surface(color = OffWhite, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "$totalMiembros personas",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PurpleButton,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { mostrarDatePicker = true },
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GroupBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(color = BackGroundPurple, shape = RoundedCornerShape(8.dp)) {
                            Box(modifier = Modifier.padding(6.dp)) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_calendar_outline),
                                    contentDescription = null,
                                    tint = PurpleButton,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column {
                            Text("Fecha", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSecondary)
                            Text(
                                text = fechaSeleccionada.format(formatoFecha),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GroupBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(color = LightYellow, shape = RoundedCornerShape(8.dp)) {
                            Box(modifier = Modifier.padding(6.dp)) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_recipt),
                                    contentDescription = null,
                                    tint = GroupIconSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ticket", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSecondary)
                            Text(if (ticketPath == null) "Opcional" else "Adjunto", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary, maxLines = 1)
                        }
                        Icon(
                            painter = painterResource(id = R.drawable.ic_check),
                            contentDescription = null,
                            tint = PurpleButton,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tipo de pago", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TipoPago.entries) { tipo ->
                        FiltroChip(tipo.etiqueta, tipo == tipoPagoSeleccionado) { tipoPagoSeleccionado = tipo }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonPrincipal("Añadir Gasto Grupal", {
                    val cantidad = monto.toDoubleOrNull()
                    val pagador = pagadorSeleccionadoId
                    val error = when {
                        cantidad == null || cantidad <= 0 -> "Ingresa un monto mayor a 0"
                        concepto.isBlank() -> "Escribe el concepto del gasto"
                        categoriaSeleccionadaNombre.isBlank() -> "Selecciona una categoría"
                        pagador == null -> "Selecciona quién pagó"
                        else -> null
                    }
                    if (error != null || cantidad == null || pagador == null) {
                        Toast.makeText(context, error ?: "Revisa los datos", Toast.LENGTH_SHORT).show()
                        return@BotonPrincipal
                    }
                    val categoriaEnum = CategoriaPresupuesto.entries.firstOrNull {
                        it.nombre.equals(categoriaSeleccionadaNombre, ignoreCase = true) ||
                            it.name.equals(categoriaSeleccionadaNombre, ignoreCase = true)
                    } ?: CategoriaPresupuesto.OTROS
                    val pagadorUuid = miembros.firstOrNull { it.id == pagador }?.usuarioUuid.orEmpty()
                    onAñadirGasto(
                        Gasto(
                            usuarioUuid = pagadorUuid,
                            nombre = concepto.trim(),
                            categoriaPresupuesto = categoriaEnum,
                            cantidad = cantidad,
                            fecha = fechaSeleccionada,
                            tipoPago = tipoPagoSeleccionado,
                            comprobantePath = ticketPath
                        ),
                        pagador
                    )
                }, R.drawable.ic_recipt)
                Text(
                    text = "Cancelar",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onCancelar)
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun PanelGrupoScreenPreview() {
    AñadirGastoScreen()
}
