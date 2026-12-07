package zamudio.ramon.proyectogestorgastos.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.ui.theme.OffWhite
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.ui.theme.colorMontoIngreso
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.domain.CategoriaPresupuestoUsuario
import zamudio.ramon.proyectogestorgastos.model.domain.MONTO_MAXIMO_PERMITIDO
import zamudio.ramon.proyectogestorgastos.model.domain.esTextoMontoValido
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.viewmodel.PresupuestoUiState
import zamudio.ramon.proyectogestorgastos.view.components.AlertaPresupuesto
import zamudio.ramon.proyectogestorgastos.view.components.TarjetaCategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.view.components.EstadisticasPresupuesto
import zamudio.ramon.proyectogestorgastos.view.components.formatoDinero

@Composable
fun PresupuestoScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    uiState: PresupuestoUiState = PresupuestoUiState(),
    onGuardarConfiguracion: (ConfiguracionPresupuesto) -> Unit = {},
    onActualizarLimite: (categoria: CategoriaPresupuesto, nuevoLimite: Double) -> Unit = { _, _ -> }
) {
    val categorias = uiState.categorias
    val configuracion = uiState.configuracion
    var categoriaEditando by remember { mutableStateOf<CategoriaPresupuestoUsuario?>(null) }
    var mostrarEditorPresupuestoMensual by remember { mutableStateOf(false) }
    // Todo lo que se ajusta en pantalla se guarda en Room
    val alertaActiva = configuracion.alertaActiva
    val porcentajeAlerta = configuracion.porcentajeAlerta
    val cantidadFija = configuracion.modoCantidadFija
    val presupuestoMensual = configuracion.ingresoMensual
    val gastosObligados = uiState.gastosObligados
    val disponibleMensual = uiState.disponibleMensual

    Column(Modifier.fillMaxSize().padding(20.dp)
        .background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EstadisticasPresupuesto(
                presupuestoMensual = presupuestoMensual,
                asignadoCategorias = gastosObligados,
                sinAsignar = disponibleMensual,
                onEditarPresupuestoMensual = { mostrarEditorPresupuestoMensual = true }
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_presupuesto), contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                    Text("Asignación por categorías", style = Typography.labelLarge, color = PurpleButton, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 5.dp))
                }
                Text("${categorias.count { it.limite > 0 }} de ${categorias.size} activas", style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            EstadoAsignacionPresupuesto(presupuestoMensual, gastosObligados)
            Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(10.dp)).padding(3.dp)) {
                SelectorAsignacion("＄ Por Cantidad", cantidadFija, Modifier.weight(1f)) {
                    onGuardarConfiguracion(configuracion.copy(modoCantidadFija = true))
                }
                SelectorAsignacion("% Por Porcentaje", !cantidadFija, Modifier.weight(1f)) {
                    onGuardarConfiguracion(configuracion.copy(modoCantidadFija = false))
                }
            }
            if (!cantidadFija && presupuestoMensual <= 0.0) {
                Text(
                    "Define tu presupuesto mensual para ver cada categoría como porcentaje.",
                    style = Typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            categorias.forEach { categoria ->
                TarjetaCategoriaPresupuesto(
                    categoria = categoria,
                    modoCantidadFija = cantidadFija,
                    presupuestoMensual = presupuestoMensual
                ) { categoriaEditando = categoria }
            }
            AlertaPresupuesto(
                activa = alertaActiva,
                porcentaje = porcentajeAlerta,
                onActivaChange = { onGuardarConfiguracion(configuracion.copy(alertaActiva = it)) },
                onPorcentajeChange = { onGuardarConfiguracion(configuracion.copy(porcentajeAlerta = it)) }
            )
            if (alertaActiva) {
                uiState.categoriasEnAlerta.forEach {
                    Text(
                        "⚠ ${it.nombre} ya usó el ${(it.gastado / it.limite * 100).toInt()}% de su presupuesto",
                        style = Typography.labelSmall, color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }

    categoriaEditando?.let { categoria ->
        EditorCategoriaBottomSheet(
            categoria = categoria,
            modoCantidadFija = cantidadFija,
            presupuestoMensual = presupuestoMensual,
            asignadoOtrasCategorias = (gastosObligados - categoria.limite).coerceAtLeast(0.0),
            onDismiss = { categoriaEditando = null },
            onConfirmar = { nuevoLimite ->
                onActualizarLimite(categoria.categoria, nuevoLimite)
                categoriaEditando = null
            }
        )
    }

    if (mostrarEditorPresupuestoMensual) {
        EditorPresupuestoMensualDialog(
            presupuestoActual = presupuestoMensual,
            totalAsignadoCategorias = gastosObligados,
            onDismiss = { mostrarEditorPresupuestoMensual = false },
            onGuardar = { nuevoPresupuesto ->
                onGuardarConfiguracion(configuracion.copy(ingresoMensual = nuevoPresupuesto))
                mostrarEditorPresupuestoMensual = false
            }
        )
    }
}

@Composable
private fun EstadoAsignacionPresupuesto(presupuestoMensual: Double, totalAsignado: Double) {
    val faltaPorAsignar = presupuestoMensual - totalAsignado
    val (mensaje, color) = when {
        presupuestoMensual <= 0.0 -> "Define tu presupuesto mensual para asignarlo a tus categorías." to MaterialTheme.colorScheme.error
        faltaPorAsignar < 0.0 -> "⚠ Las categorías superan tu presupuesto por \$${(-faltaPorAsignar).formatoDinero()} MXN." to MaterialTheme.colorScheme.error
        faltaPorAsignar == 0.0 -> "✓ Todo tu presupuesto mensual está asignado." to colorMontoIngreso()
        else -> "✓ Asignaciones dentro del presupuesto. Quedan \$${faltaPorAsignar.formatoDinero()} MXN por asignar." to colorMontoIngreso()
    }
    Text(mensaje, style = Typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun EditorPresupuestoMensualDialog(
    presupuestoActual: Double,
    totalAsignadoCategorias: Double,
    onDismiss: () -> Unit,
    onGuardar: (Double) -> Unit
) {
    var montoTexto by remember(presupuestoActual) {
        mutableStateOf(if (presupuestoActual > 0) presupuestoActual.toLong().toString() else "")
    }
    val monto = montoTexto.replace(",", ".").toDoubleOrNull()
    val error = when {
        montoTexto.isBlank() -> null
        monto == null || monto <= 0.0 -> "Ingresa un monto mayor a 0."
        monto > MONTO_MAXIMO_PERMITIDO -> "El monto no puede ser mayor a \$${MONTO_MAXIMO_PERMITIDO.formatoDinero()}."
        monto < totalAsignadoCategorias -> "No puede ser menor a lo asignado en tus categorías (\$${totalAsignadoCategorias.formatoDinero()})."
        else -> null
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar presupuesto mensual", style = Typography.titleMedium, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Este monto es la base para repartir tu dinero entre las categorías.", style = Typography.bodyMedium)
                OutlinedTextField(
                    value = montoTexto,
                    onValueChange = { nuevo -> if (esTextoMontoValido(nuevo)) montoTexto = nuevo },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Presupuesto mensual") },
                    suffix = { Text("MXN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = error != null,
                    supportingText = error?.let { { Text(it) } }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { monto?.let(onGuardar) }, enabled = monto != null && error == null) {
                Text("Guardar", color = PurpleButton)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun SelectorAsignacion(texto: String, seleccionado: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick, modifier = modifier.height(34.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (seleccionado) MaterialTheme.colorScheme.secondary else Color.Transparent,
            contentColor = if (seleccionado) PurpleButton else MaterialTheme.colorScheme.onSurfaceVariant),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) { Text(texto, style = Typography.labelSmall) }
}

@Composable
private fun EditorCategoriaBottomSheet(
    categoria: CategoriaPresupuestoUsuario,
    modoCantidadFija: Boolean,
    presupuestoMensual: Double,
    asignadoOtrasCategorias: Double,
    onDismiss: () -> Unit,
    onConfirmar: (Double) -> Unit
) {
    val maximoAsignable = (presupuestoMensual - asignadoOtrasCategorias).coerceAtLeast(0.0)
    var modoFijo by remember(categoria.nombre, modoCantidadFija) { mutableStateOf(modoCantidadFija) }
    var cantidadTexto by remember(categoria.nombre, modoCantidadFija) {
        mutableStateOf(
            if (modoCantidadFija) categoria.limite.toLong().toString()
            else calcularPorcentajeDelPresupuesto(categoria.limite, presupuestoMensual).toInt().toString()
        )
    }
    val valor by remember(cantidadTexto) { mutableDoubleStateOf(cantidadTexto.replace(",", ".").toDoubleOrNull() ?: 0.0) }
    val montoAsignado = if (modoFijo) valor else presupuestoMensual * (valor / 100.0)
    val quedaLibre = (maximoAsignable - montoAsignado).coerceAtLeast(0.0)
    val errorAsignacion = when {
        presupuestoMensual <= 0.0 -> "Primero define tu presupuesto mensual."
        montoAsignado > maximoAsignable -> "Solo puedes asignar hasta \$${maximoAsignable.formatoDinero()} MXN a esta categoría."
        else -> null
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Column(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(Modifier.width(38.dp).height(4.dp).background(Color(0xFFD9D9E2), RoundedCornerShape(5.dp)).align(Alignment.CenterHorizontally))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(categoria.icono),
                            contentDescription = null,
                            modifier = Modifier.background(categoria.colorClaro, RoundedCornerShape(50)).padding(9.dp).size(22.dp)
                        )
                        Column(Modifier.weight(1f).padding(start = 9.dp)) {
                            Text("Modificar Asignación", style = Typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Categoría: ${categoria.nombre}", style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("×", Modifier.clickable(onClick = onDismiss).padding(8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(10.dp)).padding(3.dp)) {
                        SelectorAsignacion("＄ Monto Fijo", modoFijo, Modifier.weight(1f)) {
                            if (!modoFijo) cantidadTexto = (presupuestoMensual * valor / 100.0).toLong().toString()
                            modoFijo = true
                        }
                        SelectorAsignacion("% Porcentaje", !modoFijo, Modifier.weight(1f)) {
                            if (modoFijo) cantidadTexto = calcularPorcentajeDelPresupuesto(valor, presupuestoMensual).toInt().toString()
                            modoFijo = false
                        }
                    }
                    OutlinedTextField(
                        value = cantidadTexto,
                        onValueChange = { value -> if (esTextoMontoValido(value)) cantidadTexto = value },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (modoFijo) "Monto fijo (MXN)" else "Porcentaje del presupuesto") },
                        suffix = { Text(if (modoFijo) "MXN" else "%") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        isError = errorAsignacion != null,
                        supportingText = errorAsignacion?.let { { Text(it) } }
                    )
                    Text(
                        if (modoFijo) "\$${valor.formatoDinero()} MXN" else "\$${montoAsignado.formatoDinero()} MXN (${valor.formatoDinero()}%)",
                        modifier = Modifier.fillMaxWidth(), style = Typography.headlineSmall,
                        color = PurpleButton, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                    )
                    Text("De un presupuesto mensual de \$${presupuestoMensual.formatoDinero()} MXN", modifier = Modifier.fillMaxWidth(), style = Typography.labelSmall, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(-500, 500, 1000, 2000).forEach { ajuste ->
                            Button(
                                onClick = {
                                    val delta = if (modoFijo) ajuste.toDouble() else ajuste / 100.0
                                    cantidadTexto = (valor + delta).coerceAtLeast(0.0).toLong().toString()
                                },
                                modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F0FF), contentColor = Color(0xFF293044)),
                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp)
                            ) { Text(if (modoFijo) if (ajuste < 0) "-\$${-ajuste}" else "+\$${ajuste}" else "${if (ajuste < 0) "-" else "+"}${kotlin.math.abs(ajuste) / 100}%", style = Typography.labelSmall) }
                        }
                    }
                    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(12.dp)).padding(11.dp)) {
                        Text("◉  Impacto en saldo restante: te quedarán", style = Typography.labelSmall)
                        Text("\$${quedaLibre.formatoDinero()} MXN libres para tus otras categorías.", style = Typography.labelSmall, color = PurpleButton)
                    }
                    Button(
                        onClick = { onConfirmar(montoAsignado) }, modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(11.dp), colors = ButtonDefaults.buttonColors(containerColor = PurpleButton),
                        enabled = errorAsignacion == null && cantidadTexto.isNotBlank()
                    ) { Text("✓  Confirmar y Aplicar (\$${montoAsignado.formatoDinero()} MXN)", color = OffWhite, style = Typography.labelLarge) }
                }
            }
        }
    }
}

private fun calcularPorcentajeDelPresupuesto(monto: Double, presupuestoMensual: Double): Double =
    if (presupuestoMensual <= 0.0) 0.0 else monto / presupuestoMensual * 100.0

@Preview(showBackground = true)
@Composable
private fun PresupuestoPreview() {
    PresupuestoScreen(
        innerPadding = PaddingValues(),
        uiState = PresupuestoUiState(
            categorias = CategoriaPresupuesto.entries.map { CategoriaPresupuestoUsuario(it, 0.0, 0.0) },
            configuracion = ConfiguracionPresupuesto(usuarioUuid = "", ingresoMensual = 35000.0),
            disponibleMensual = 35000.0
        )
    )
}


