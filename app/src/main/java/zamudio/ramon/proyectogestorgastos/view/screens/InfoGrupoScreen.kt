package zamudio.ramon.proyectogestorgastos.view.screens

import zamudio.ramon.proyectogestorgastos.view.components.BotonSecundario
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import zamudio.ramon.proyectogestorgastos.view.components.GroupInviteCodeCard
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.view.preview.gastosMock
import zamudio.ramon.proyectogestorgastos.view.preview.grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GrupoCompleto
import zamudio.ramon.proyectogestorgastos.view.preview.presupuesto
import zamudio.ramon.proyectogestorgastos.view.preview.usuarios
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.view.components.BotonPrincipal
import zamudio.ramon.proyectogestorgastos.view.components.ColumnaGastosPorFiltro
import zamudio.ramon.proyectogestorgastos.view.components.GroupCardItemInfo
import zamudio.ramon.proyectogestorgastos.view.components.PosicionDeudaGrupo
import zamudio.ramon.proyectogestorgastos.view.components.RemindGroupMembers
import zamudio.ramon.proyectogestorgastos.view.components.RowDeFiltros
import zamudio.ramon.proyectogestorgastos.view.components.TarjetaCategoriaPresupuesto

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun InfoGrupoScreen(
    detalle: GrupoCompleto,
    gastos: List<Gasto>,
    idMiembroActual: Int?,
    usuarioUuidActual: String = "",
    deudaPendiente: Double = 0.0,
    consumoPorMiembro: Double = 0.0,
    totalGastado: Double = 0.0,
    ultimoGasto: String? = null,
    categoriasDisponibles: List<CategoriaPresupuesto> = emptyList(),
    modifier: Modifier = Modifier,
    onAñadirGasto: () -> Unit = {},
    actualizando: Boolean = false,
    errorActualizacion: String? = null,
    onActualizar: () -> Unit = {},
    onLiquidarCuentas: () -> Unit = {},
    onEditarGrupo: (nombre: String, descripcion: String) -> Unit = { _, _ -> },
    onSalirGrupo: () -> Unit = {},
    onEliminarGrupo: () -> Unit = {},
    onActualizarPresupuesto: (Double) -> Unit = {},
    onAgregarIntegrante: (String) -> Unit = {}
){
    val grupo = detalle.grupo
    var filtroActual by remember { mutableStateOf("todo") }
    var mostrarOpciones by remember { mutableStateOf(false) }
    var editandoPresupuesto by remember { mutableStateOf(false) }
    var agregandoIntegrante by remember { mutableStateOf(false) }
    PullToRefreshBox(isRefreshing = actualizando, onRefresh = onActualizar) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize().background(MaterialTheme.colorScheme.background)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
        ) {
            errorActualizacion?.let { mensaje -> item { Text(mensaje, color = MaterialTheme.colorScheme.error) } }
            item{
                GroupCardItemInfo(
                    grupo, modifier,
                    miembros = detalle.miembros,
                    usuarioUuidActual = usuarioUuidActual,
                    ultimoGasto = ultimoGasto,
                    totalGastado = totalGastado
                )
            }
            item {
                PosicionDeudaGrupo(deudaPendiente = deudaPendiente, consumoReal = consumoPorMiembro)
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BotonPrincipal("Añadir Gasto Grupal", onAñadirGasto, R.drawable.ic_recipt)
                    BotonPrincipal("Liquidar Cuentas", onLiquidarCuentas, R.drawable.ic_check)
                    if (!grupo.esOnline) {
                        BotonSecundario(
                            "Agregar integrante",
                            { agregandoIntegrante = true },
                            R.drawable.ic_person_add
                        )
                    }
                    BotonSecundario("Opciones del grupo", { mostrarOpciones = true }, R.drawable.ic_tune)
                }
            }
            // Solo si el grupo tiene presupuesto asignado
            grupo.presupuestoGrupo?.let { presupuestoGrupo ->
                item {
                    androidx.compose.material3.Card(onClick = { editandoPresupuesto = true }) {
                        Text("Presupuesto del grupo: $$presupuestoGrupo", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            item{
                RemindGroupMembers(detalle.miembros, detalle.deudas, idMiembroActual)
            }
            item {
                Row(Modifier.fillMaxWidth().padding(5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Gastos Recientes", style = Typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    // Quita el filtro para ver todos los gastos del grupo
                    Row(Modifier.clickable { filtroActual = "todo" }) {Text("Ver todos", style = Typography.labelMedium, color = MaterialTheme.colorScheme.onSurface) }
                }
                RowDeFiltros(categoriasDisponibles, filtroActual, onFiltroSelected = { nuevoFiltro -> filtroActual = nuevoFiltro})
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(10.dp))) {
                    if (gastos.isEmpty()) {
                        Text("Aún no hay gastos en este grupo.", Modifier.padding(16.dp),
                            style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondary)
                    } else {
                        ColumnaGastosPorFiltro(filtroActual, gastos)
                    }
                }
            }
        }
    }

    if (mostrarOpciones) {
        val tieneCuentasPendientes = detalle.deudas.any {
            !it.saldada && (it.idMiembroDeudor == idMiembroActual || it.idMiembroAcreedor == idMiembroActual)
        }
        OpcionesGrupoDialog(
            grupo = grupo,
            motivoNoSalir = when {
                detalle.miembros.size <= 1 -> "Eres el único miembro. Si ya no lo usas, elimina el grupo."
                tieneCuentasPendientes -> "Liquida tus cuentas pendientes antes de salir del grupo."
                else -> null
            },
            onDismiss = { mostrarOpciones = false },
            onGuardar = { nombre, descripcion ->
                onEditarGrupo(nombre, descripcion)
                mostrarOpciones = false
            },
            onSalir = {
                mostrarOpciones = false
                onSalirGrupo()
            },
            onEliminar = {
                mostrarOpciones = false
                onEliminarGrupo()
            }
        )
    }

    val presupuestoGrupo = grupo.presupuestoGrupo
    if (editandoPresupuesto && presupuestoGrupo != null) {
        PresupuestoGrupoDialog(
            limiteActual = presupuestoGrupo,
            onDismiss = { editandoPresupuesto = false },
            onGuardar = { nuevoLimite ->
                onActualizarPresupuesto(nuevoLimite)
                editandoPresupuesto = false
            }
        )
    }

    if (agregandoIntegrante) {
        AgregarIntegranteDialog(
            nombresExistentes = detalle.miembros.map { it.nombreMostrar },
            onDismiss = { agregandoIntegrante = false },
            onAgregar = { nombre ->
                onAgregarIntegrante(nombre)
                agregandoIntegrante = false
            }
        )
    }
}

@Composable
private fun AgregarIntegranteDialog(
    nombresExistentes: List<String>,
    onDismiss: () -> Unit,
    onAgregar: (String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    val nombreLimpio = nombre.trim()
    val duplicado = nombresExistentes.any { it.equals(nombreLimpio, ignoreCase = true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar integrante") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Esta persona no necesita la app: solo cuenta para repartir los gastos.",
                    style = Typography.labelSmall
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { if (it.length <= 30) nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    isError = duplicado,
                    modifier = Modifier.fillMaxWidth()
                )
                if (duplicado) {
                    Text(
                        "Ya hay alguien con ese nombre en el grupo.",
                        style = Typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAgregar(nombreLimpio) },
                enabled = nombreLimpio.isNotBlank() && !duplicado
            ) { Text("Agregar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

private enum class AccionGrupo { SALIR, ELIMINAR }

@Composable
private fun OpcionesGrupoDialog(
    grupo: Grupo,
    motivoNoSalir: String?,
    onDismiss: () -> Unit,
    onGuardar: (nombre: String, descripcion: String) -> Unit,
    onSalir: () -> Unit,
    onEliminar: () -> Unit
) {
    var nombre by remember { mutableStateOf(grupo.nombre) }
    var descripcion by remember { mutableStateOf(grupo.descripcion) }
    var accionPorConfirmar by remember { mutableStateOf<AccionGrupo?>(null) }

    val accion = accionPorConfirmar
    if (accion != null) {
        AlertDialog(
            onDismissRequest = { accionPorConfirmar = null },
            title = { Text(if (accion == AccionGrupo.SALIR) "Salir del grupo" else "Eliminar grupo") },
            text = {
                Text(
                    if (accion == AccionGrupo.SALIR) "Ya no verás este grupo ni sus gastos."
                    else "Se borrarán el grupo, sus gastos y sus deudas para todos los miembros. Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    accionPorConfirmar = null
                    if (accion == AccionGrupo.SALIR) onSalir() else onEliminar()
                }) { Text("Confirmar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { accionPorConfirmar = null }) { Text("Cancelar") } }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Opciones del grupo") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (grupo.esOnline) {
                    grupo.inviteCode?.takeIf { it.isNotBlank() }?.let { GroupInviteCodeCard(code = it) }
                }
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { if (it.length <= 30) nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { accionPorConfirmar = AccionGrupo.SALIR }, enabled = motivoNoSalir == null) {
                    Text("Salir del grupo")
                }
                motivoNoSalir?.let { Text(it, style = Typography.labelSmall) }
                TextButton(onClick = { accionPorConfirmar = AccionGrupo.ELIMINAR }) {
                    Text("Eliminar grupo", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(nombre.trim(), descripcion.trim()) }, enabled = nombre.isNotBlank()) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun PresupuestoGrupoDialog(
    limiteActual: Double,
    onDismiss: () -> Unit,
    onGuardar: (Double) -> Unit
) {
    var montoTexto by remember { mutableStateOf(limiteActual.toLong().toString()) }
    val monto = montoTexto.toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Presupuesto del grupo") },
        text = {
            OutlinedTextField(
                value = montoTexto,
                onValueChange = { nuevo -> if (nuevo.all { it.isDigit() || it == '.' }) montoTexto = nuevo },
                label = { Text("Límite") },
                suffix = { Text("MXN") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { monto?.let(onGuardar) }, enabled = monto != null && monto > 0) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Preview(showBackground = true)
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun InfoGrupoScreenPreview(){
    InfoGrupoScreen(
        detalle = GrupoCompleto(
            grupo = grupo,
            miembros = emptyList(),
            gastos = emptyList(),
            deudas = emptyList(),
            liquidaciones = emptyList()
        ),
        gastos = gastosMock,
        idMiembroActual = 1,
        modifier = Modifier
    )
}



