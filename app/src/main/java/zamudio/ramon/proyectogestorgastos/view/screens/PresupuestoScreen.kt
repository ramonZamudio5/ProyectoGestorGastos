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
import androidx.compose.runtime.mutableStateListOf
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
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.categoriasPresupuestoIniciales
import zamudio.ramon.proyectogestorgastos.ui.theme.OffBlack
import zamudio.ramon.proyectogestorgastos.view.components.AlertaPresupuesto
import zamudio.ramon.proyectogestorgastos.view.components.TarjetaCategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.view.components.EstadisticasPresupuesto
import zamudio.ramon.proyectogestorgastos.view.components.formatoDinero

@Composable
fun PresupuestoScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    categorias: List<CategoriaPresupuesto> = emptyList(),
    configuracion: ConfiguracionPresupuesto = ConfiguracionPresupuesto(),
    onGuardarConfiguracion: (ConfiguracionPresupuesto) -> Unit = {},
    onActualizarLimite: (categoria: CategoriaPresupuesto, nuevoLimite: Double) -> Unit = { _, _ -> },
    onCrearCategoria: (nombre: String, limite: Double) -> Unit = { _, _ -> },
    onEliminarCategoria: (CategoriaPresupuesto) -> Unit = {}
) {
    var categoriaEditando by remember { mutableStateOf<CategoriaPresupuesto?>(null) }
    var creandoCategoria by remember { mutableStateOf(false) }
    var categoriaPorEliminar by remember { mutableStateOf<CategoriaPresupuesto?>(null) }
    var mostrarEditorIngreso by remember { mutableStateOf(false) }
    // Todo lo que se ajusta en pantalla se guarda en Room
    val alertaActiva = configuracion.alertaActiva
    val porcentajeAlerta = configuracion.porcentajeAlerta
    val cantidadFija = configuracion.modoCantidadFija
    val ingresoMensual = configuracion.ingresoMensual
    // Gastos obligados = lo que ya se gastó en las categorías del presupuesto
    val gastosObligados = categorias.sumOf { it.gastado }
    val disponibleMensual = (ingresoMensual - gastosObligados).coerceAtLeast(0.0)

    Column(Modifier.fillMaxSize().padding(20.dp)
        .background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EstadisticasPresupuesto(
                ingresos = ingresoMensual,
                gastosObligados = gastosObligados,
                disponible = disponibleMensual,
                onAjustarPresupuesto = { categoriaEditando = categorias.firstOrNull() },
                onEditarIngresos = { mostrarEditorIngreso = true }
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_presupuesto), contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                    Text("Asignación por categorías", style = Typography.labelLarge, color = PurpleButton, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 5.dp))
                }
                Text("${categorias.count { it.limite > 0 }} de ${categorias.size} activas", style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFFE8E7FA), RoundedCornerShape(10.dp)).padding(3.dp)) {
                SelectorAsignacion("＄ Por Cantidad", cantidadFija, Modifier.weight(1f)) {
                    onGuardarConfiguracion(configuracion.copy(modoCantidadFija = true))
                }
                SelectorAsignacion("% Por Porcentaje", !cantidadFija, Modifier.weight(1f)) {
                    onGuardarConfiguracion(configuracion.copy(modoCantidadFija = false))
                }
            }
            categorias.forEach { categoria ->
                TarjetaCategoriaPresupuesto(categoria) { categoriaEditando = categoria }
            }
            TextButton(onClick = { creandoCategoria = true }, modifier = Modifier.fillMaxWidth()) {
                Text("+ Agregar categoría", color = PurpleButton, style = Typography.labelLarge)
            }
            AlertaPresupuesto(
                activa = alertaActiva,
                porcentaje = porcentajeAlerta,
                onActivaChange = { onGuardarConfiguracion(configuracion.copy(alertaActiva = it)) },
                onPorcentajeChange = { onGuardarConfiguracion(configuracion.copy(porcentajeAlerta = it)) }
            )
            // Avisa qué categorías ya pasaron el porcentaje configurado en la alerta
            if (alertaActiva) {
                categorias.filter { it.limite > 0 && it.gastado / it.limite * 100 >= porcentajeAlerta }.forEach {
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
            presupuestoDisponible = disponibleMensual,
            onDismiss = { categoriaEditando = null },
            onConfirmar = { nuevoLimite ->
                onActualizarLimite(categoria, nuevoLimite)
                categoriaEditando = null
            },
            onEliminar = {
                categoriaEditando = null
                categoriaPorEliminar = categoria
            }
        )
    }

    if (creandoCategoria) {
        NuevaCategoriaDialog(
            nombresExistentes = categorias.map { it.nombre },
            onDismiss = { creandoCategoria = false },
            onCrear = { nombre, limite ->
                onCrearCategoria(nombre, limite)
                creandoCategoria = false
            }
        )
    }

    categoriaPorEliminar?.let { categoria ->
        AlertDialog(
            onDismissRequest = { categoriaPorEliminar = null },
            title = { Text("Eliminar categoría") },
            text = { Text("¿Seguro que quieres eliminar \"${categoria.nombre}\"? Los gastos que ya registraste no se borran.") },
            confirmButton = {
                TextButton(onClick = {
                    onEliminarCategoria(categoria)
                    categoriaPorEliminar = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { categoriaPorEliminar = null }) { Text("Cancelar") } }
        )
    }

    if (mostrarEditorIngreso) {
        EditorIngresoMensualDialog(
            ingresoActual = ingresoMensual,
            onDismiss = { mostrarEditorIngreso = false },
            onGuardar = { nuevoIngreso ->
                onGuardarConfiguracion(configuracion.copy(ingresoMensual = nuevoIngreso))
                mostrarEditorIngreso = false
            }
        )
    }
}

@Composable
private fun NuevaCategoriaDialog(
    nombresExistentes: List<String>,
    onDismiss: () -> Unit,
    onCrear: (nombre: String, limite: Double) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var limiteTexto by remember { mutableStateOf("") }
    val limite = limiteTexto.toDoubleOrNull()
    val repetido = nombresExistentes.any { it.equals(nombre.trim(), ignoreCase = true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva categoría", style = Typography.titleMedium, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nombre") },
                    singleLine = true,
                    isError = repetido
                )
                if (repetido) {
                    Text("Ya tienes una categoría con ese nombre.", style = Typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
                OutlinedTextField(
                    value = limiteTexto,
                    onValueChange = { nuevo -> if (nuevo.all { it.isDigit() || it == '.' }) limiteTexto = nuevo },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Límite mensual") },
                    suffix = { Text("MXN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { limite?.let { onCrear(nombre.trim(), it) } },
                enabled = nombre.isNotBlank() && !repetido && limite != null && limite > 0
            ) { Text("Crear", color = PurpleButton) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun EditorIngresoMensualDialog(
    ingresoActual: Double,
    onDismiss: () -> Unit,
    onGuardar: (Double) -> Unit
) {
    var montoTexto by remember(ingresoActual) { mutableStateOf(ingresoActual.toLong().toString()) }
    val monto = montoTexto.toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar ingreso mensual", style = Typography.titleMedium, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Actualiza el ingreso mensual para recalcular el disponible del presupuesto.", style = Typography.bodyMedium)
                OutlinedTextField(
                    value = montoTexto,
                    onValueChange = { nuevo -> if (nuevo.all { it.isDigit() || it == '.' }) montoTexto = nuevo },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Ingreso mensual") },
                    suffix = { Text("MXN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { monto?.let(onGuardar) }, enabled = monto != null && monto > 0) {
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
        colors = ButtonDefaults.buttonColors(containerColor = if (seleccionado) MaterialTheme.colorScheme.tertiary else Color.Transparent,
            contentColor = if (seleccionado) MaterialTheme.colorScheme.onTertiary else OffBlack),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) { Text(texto, style = Typography.labelSmall) }
}

@Composable
private fun EditorCategoriaBottomSheet(
    categoria: CategoriaPresupuesto,
    modoCantidadFija: Boolean,
    presupuestoDisponible: Double,
    onDismiss: () -> Unit,
    onConfirmar: (Double) -> Unit,
    onEliminar: () -> Unit = {}
) {
    var modoFijo by remember(categoria.nombre, modoCantidadFija) { mutableStateOf(modoCantidadFija) }
    var cantidadTexto by remember(categoria.nombre, modoCantidadFija) {
        mutableStateOf(
            if (modoCantidadFija) categoria.limite.toLong().toString()
            else (categoria.limite / presupuestoDisponible * 100.0).toInt().toString()
        )
    }
    val valor by remember(cantidadTexto) { mutableDoubleStateOf(cantidadTexto.toDoubleOrNull() ?: 0.0) }
    val porcentaje = if (presupuestoDisponible == 0.0) 0.0 else valor / presupuestoDisponible * 100.0
    val montoAsignado = if (modoFijo) valor else presupuestoDisponible * (valor / 100.0)
    val quedaLibre = (presupuestoDisponible - montoAsignado).coerceAtLeast(0.0)

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                colors = CardDefaults.cardColors(containerColor = OffWhite)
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
                            Text("Categoría: ${categoria.nombre}", style = Typography.labelSmall, color = Color.DarkGray)
                        }
                        Text("×", Modifier.clickable(onClick = onDismiss).padding(8.dp), color = Color.Gray)
                    }
                    Row(Modifier.fillMaxWidth().background(Color(0xFFE9E9FA), RoundedCornerShape(10.dp)).padding(3.dp)) {
                        SelectorAsignacion("＄ Monto Fijo", modoFijo, Modifier.weight(1f)) {
                            if (!modoFijo) cantidadTexto = (presupuestoDisponible * valor / 100.0).toLong().toString()
                            modoFijo = true
                        }
                        SelectorAsignacion("% Porcentaje", !modoFijo, Modifier.weight(1f)) {
                            if (modoFijo) cantidadTexto = (valor / presupuestoDisponible * 100.0).toInt().toString()
                            modoFijo = false
                        }
                    }
                    OutlinedTextField(
                        value = cantidadTexto,
                        onValueChange = { value -> if (value.all { it.isDigit() || it == '.' }) cantidadTexto = value },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (modoFijo) "Monto fijo (MXN)" else "Porcentaje del presupuesto") },
                        suffix = { Text(if (modoFijo) "MXN" else "%") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Text(
                        if (modoFijo) "\$${valor.formatoDinero()} MXN" else "\$${montoAsignado.formatoDinero()} MXN (${valor.formatoDinero()}%)",
                        modifier = Modifier.fillMaxWidth(), style = Typography.headlineSmall,
                        color = PurpleButton, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                    )
                    Text("De un fondo disponible de \$${presupuestoDisponible.formatoDinero()} MXN", modifier = Modifier.fillMaxWidth(), style = Typography.labelSmall, textAlign = TextAlign.Center, color = Color.DarkGray)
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
                    Column(Modifier.fillMaxWidth().background(Color(0xFFF1F0FF), RoundedCornerShape(12.dp)).padding(11.dp)) {
                        Text("◉  Impacto en saldo restante: te quedarán", style = Typography.labelSmall)
                        Text("\$${quedaLibre.formatoDinero()} MXN libres para tus otras categorías.", style = Typography.labelSmall, color = PurpleButton)
                    }
                    Button(
                        onClick = { onConfirmar(montoAsignado) }, modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(11.dp), colors = ButtonDefaults.buttonColors(containerColor = PurpleButton),
                        enabled = montoAsignado > 0
                    ) { Text("✓  Confirmar y Aplicar (\$${montoAsignado.formatoDinero()} MXN)", color = OffWhite, style = Typography.labelLarge) }
                    TextButton(onClick = onEliminar, modifier = Modifier.fillMaxWidth()) {
                        Text("Eliminar categoría", color = MaterialTheme.colorScheme.error, style = Typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PresupuestoPreview() {
    PresupuestoScreen(PaddingValues(), categoriasPresupuestoIniciales, ConfiguracionPresupuesto(ingresoMensual = 35000.0))
}


