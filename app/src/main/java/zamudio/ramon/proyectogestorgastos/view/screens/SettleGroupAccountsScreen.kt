package zamudio.ramon.proyectogestorgastos.view.screens

import zamudio.ramon.proyectogestorgastos.model.data.local.ImagenesLocales
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextSecondary
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.MetodoPagoGrupo
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.view.components.BotonPrincipal
import zamudio.ramon.proyectogestorgastos.view.components.GroupChip
import zamudio.ramon.proyectogestorgastos.view.components.MemberDropdownSelector
import zamudio.ramon.proyectogestorgastos.view.components.PaymentMethodSelector
import zamudio.ramon.proyectogestorgastos.view.components.ReceiptAttachmentButton
import zamudio.ramon.proyectogestorgastos.view.components.TransferAmountInput
import java.math.BigDecimal
import java.util.Locale

@Composable
fun SettleGroupAccountsScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    modifier: Modifier = Modifier,
    nombreGrupo: String = "",
    miembros: List<MiembroGrupo> = emptyList(),
    deudas: List<DeudaGrupo> = emptyList(),
    idMiembroActual: Int? = null,
    onConfirmarLiquidacion: (idQuienSalda: Int, idQuienRecibe: Int, monto: Double, metodo: MetodoPagoGrupo, comprobantePath: String?) -> Unit = { _, _, _, _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var comprobantePath by remember { mutableStateOf<String?>(null) }
    val selectorComprobante = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            ImagenesLocales.borrar(comprobantePath) // si ya había uno, se reemplaza
            comprobantePath = ImagenesLocales.guardarDesdeUri(context, uri)
        }
    }
    // Por defecto salda el usuario con sesión (si es miembro) y recibe el primer otro miembro
    var idQuienSalda by remember(miembros, idMiembroActual) {
        mutableStateOf(miembros.firstOrNull { it.id == idMiembroActual }?.id ?: miembros.firstOrNull()?.id)
    }
    // Por defecto recibe la persona a la que quien salda le debe más
    var idQuienRecibe by remember(miembros, idMiembroActual) {
        mutableStateOf(
            deudas.filter { it.idMiembroDeudor == idQuienSalda && !it.saldada }
                .groupBy { it.idMiembroAcreedor }
                .maxByOrNull { (_, lista) -> lista.sumOf { it.monto } }?.key
                ?: miembros.firstOrNull { it.id != idQuienSalda }?.id
        )
    }
    val quienSalda = miembros.firstOrNull { it.id == idQuienSalda }
    val quienRecibe = miembros.firstOrNull { it.id == idQuienRecibe }
    // Lo que quien salda le debe a quien recibe dentro de este grupo
    val deudaTotal = deudas.filter { it.idMiembroDeudor == idQuienSalda && it.idMiembroAcreedor == idQuienRecibe && !it.saldada }.sumOf { it.monto }
    var montoTexto by remember(deudaTotal) {
        mutableStateOf(String.format(Locale.ROOT, "%.2f", deudaTotal))
    }
    var metodoSeleccionado by remember { mutableStateOf(MetodoPagoGrupo.SPEI) }
    val montoNormalizado = montoTexto.trim().replace(',', '.')
    val monto = if (montoNormalizado.matches(Regex("[0-9]+(?:\\.[0-9]{1,2})?"))) {
        montoNormalizado.toBigDecimalOrNull()
    } else {
        null
    }
    val errorMonto = when {
        miembros.size < 2 -> "El grupo necesita al menos 2 miembros para liquidar."
        quienSalda == null || quienRecibe == null -> "Selecciona quién saldó y quién recibió."
        quienSalda.id == quienRecibe.id -> "Quien salda y quien recibe deben ser personas distintas."
        deudaTotal <= 0.0 -> "${quienSalda.nombreMostrar} no le debe nada a ${quienRecibe.nombreMostrar} en este grupo."
        montoTexto.isBlank() -> "Ingresa el monto transferido."
        monto == null -> "Ingresa un monto válido con hasta 2 decimales, sin separadores de miles."
        monto <= BigDecimal.ZERO -> "El monto debe ser mayor que cero."
        !deudaTotal.isFinite() || deudaTotal <= 0.0 -> "No hay una deuda válida para liquidar."
        monto > BigDecimal.valueOf(deudaTotal) -> "El monto no puede superar la deuda total."
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Chip del Grupo
        GroupChip(nombreGrupo = nombreGrupo)

        // Tarjeta Principal
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Título con punto morado
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(PurpleButton)
                    )
                    Text(
                        text = "Registrar Liquidación",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }

                // Componentes modulares
                // El selector trabaja con textos; se agrega el número si hay nombres repetidos
                val etiquetas = miembros.map { miembro ->
                    if (miembros.count { it.nombreMostrar == miembro.nombreMostrar } > 1) "${miembro.nombreMostrar} (#${miembro.id})" else miembro.nombreMostrar
                }
                fun etiquetaDe(id: Int?) = miembros.indexOfFirst { it.id == id }.let { if (it >= 0) etiquetas[it] else "" }
                fun idDe(etiqueta: String) = etiquetas.indexOf(etiqueta).let { if (it >= 0) miembros[it].id else null }

                MemberDropdownSelector(
                    label = "¿Quién saldó o transfirió?",
                    members = etiquetas,
                    selectedMember = etiquetaDe(idQuienSalda),
                    onMemberSelected = { idQuienSalda = idDe(it) }
                )

                MemberDropdownSelector(
                    label = "¿Quién recibió?",
                    members = etiquetas,
                    selectedMember = etiquetaDe(idQuienRecibe),
                    onMemberSelected = { idQuienRecibe = idDe(it) }
                )

                TransferAmountInput(
                    montoTexto = montoTexto,
                    onMontoChange = { montoTexto = it },
                    deudaTotal = deudaTotal,
                    errorMessage = errorMonto,
                    onLiquidarTotalClick = {
                        montoTexto = String.format(Locale.ROOT, "%.2f", deudaTotal)
                    }
                )

                PaymentMethodSelector(
                    metodoSeleccionado = metodoSeleccionado,
                    onMetodoSelected = { metodoSeleccionado = it }
                )

                ReceiptAttachmentButton(
                    adjuntado = comprobantePath != null,
                    onClick = {
                        selectorComprobante.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )

                // Botón de acción principal
                BotonPrincipal("Confirmar y Actualizar Balance", {
                    if (errorMonto == null && monto != null && quienSalda != null && quienRecibe != null) {
                        onConfirmarLiquidacion(quienSalda.id, quienRecibe.id, monto.toDouble(), metodoSeleccionado, comprobantePath)
                    }
                }, R.drawable.ic_check)

                Text(
                    text = "Al confirmar, las deudas de este grupo se reducirán automáticamente para todos los miembros.",
                    fontSize = 11.sp,
                    color = GroupTextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview
@Composable
fun SettleGroupAccountsScreenPreview(){
    SettleGroupAccountsScreen(
        nombreGrupo = "Cancún 2025",
        miembros = listOf(
            MiembroGrupo(id = 1, idGrupo = 1, nombreMostrar = "Alex", esUsuarioActual = true),
            MiembroGrupo(id = 2, idGrupo = 1, nombreMostrar = "Sam")
        ),
        deudas = listOf(DeudaGrupo(idGasto = 1, idGrupo = 1, idMiembroDeudor = 1, idMiembroAcreedor = 2, monto = 1000.0)),
        idMiembroActual = 1
    )
}

