package zamudio.ramon.proyectogestorgastos.view.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoTarjeta
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.view.components.BotonPrincipal
import zamudio.ramon.proyectogestorgastos.view.components.BotonLink

private val bancosDisponibles = listOf(
    "BBVA México", "Nu México", "Santander", "Banorte", "HSBC", "Otro"
)

@Composable
fun RegistrarTarjetaScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    // Con una tarjeta aquí la pantalla sirve para editarla
    tarjetaInicial: TarjetaPago? = null,
    onGuardar: (TarjetaPago) -> Unit = {},
    onCancelar: () -> Unit = {},
    onNavigateToPerfil: () -> Unit = {},
    onNavigateToPrincipal: () -> Unit = {},
    onNavigateToPresupuesto: () -> Unit = {},
    onNavigateToRegistroGasto: () -> Unit = {}
) {
    var titular by remember(tarjetaInicial) { mutableStateOf(tarjetaInicial?.titular ?: "") }
    var banco by remember(tarjetaInicial) { mutableStateOf(tarjetaInicial?.banco ?: "") }
    var alias by remember(tarjetaInicial) { mutableStateOf(tarjetaInicial?.alias ?: "") }
    var ultimosDigitos by remember(tarjetaInicial) { mutableStateOf(tarjetaInicial?.ultimosCuatroDigitos ?: "") }
    var tipoTarjeta by remember(tarjetaInicial) { mutableStateOf(tarjetaInicial?.tipoTarjeta ?: TipoTarjeta.DEBITO) }

    Column(Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .padding(innerPadding)) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Text(if (tarjetaInicial != null) "Editar Tarjeta" else "Registrar Tarjeta", style = Typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(6.dp))
            CampoTarjeta("Nombre del Titular (opcional)", titular, { titular = it }, "Nombre como aparece en la tarjeta", R.drawable.ic_id_badge)
            SelectorBanco(banco = banco, onSeleccionar = { banco = it })
            CampoTarjeta("Alias o Nombre de la Tarjeta *", alias, { alias = it }, "Ej. Nómina Personal", R.drawable.ic_edit)
            CampoTarjeta(
                "Últimos 4 Dígitos *", ultimosDigitos,
                { nuevo -> if (nuevo.length <= 4 && nuevo.all(Char::isDigit)) ultimosDigitos = nuevo },
                "0000", null, KeyboardType.Number
            )
            Text("Tipo de Tarjeta *", style = Typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Row(Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.tertiary)
                .padding(4.dp)) {
                TipoTarjetaButton("Débito", tipoTarjeta == TipoTarjeta.DEBITO, Modifier.weight(1f)) { tipoTarjeta = TipoTarjeta.DEBITO }
                TipoTarjetaButton("Crédito", tipoTarjeta == TipoTarjeta.CREDITO, Modifier.weight(1f)) { tipoTarjeta = TipoTarjeta.CREDITO }
            }
            Spacer(Modifier.height(4.dp))
            BotonPrincipal("Guardar Tarjeta", {
                // Al editar se conservan el id y el dueño de la tarjeta
                val base = tarjetaInicial ?: TarjetaPago(usuarioUuid = "", banco = banco, alias = alias, tipoTarjeta = tipoTarjeta, titular = titular.trim(), ultimosCuatroDigitos = ultimosDigitos)
                onGuardar(base.copy(banco = banco, alias = alias, tipoTarjeta = tipoTarjeta, titular = titular.trim(), ultimosCuatroDigitos = ultimosDigitos))
            }, R.drawable.ic_arrow_right)
            BotonLink("Cancelar", onCancelar)
        }
    }
}

@Composable
private fun CampoTarjeta(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icono: Int?,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = Typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            placeholder = { Text(placeholder, style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            trailingIcon = {
                if (icono != null) Icon(painterResource(icono), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(13.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurpleButton,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.secondary,
                unfocusedContainerColor = MaterialTheme.colorScheme.secondary,
                focusedTextColor = MaterialTheme.colorScheme.onSecondary,
                unfocusedTextColor = MaterialTheme.colorScheme.onSecondary
            )
        )
    }
}

@Composable
private fun SelectorBanco(banco: String, onSeleccionar: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Banco Emisor *", style = Typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        Box {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.secondary)
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(banco.ifBlank { "Selecciona tu banco" }, Modifier.weight(1f), style = Typography.bodyMedium, color = if (banco.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSecondary)
                Icon(painterResource(R.drawable.ic_chevron_up), contentDescription = "Seleccionar banco", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                bancosDisponibles.forEach { opcion ->
                    DropdownMenuItem(text = { Text(opcion) }, onClick = { onSeleccionar(opcion); expanded = false })
                }
            }
        }
    }
}

@Composable
private fun TipoTarjetaButton(texto: String, seleccionado: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(9.dp),
        colors = ButtonDefaults.buttonColors(
        containerColor = if (seleccionado) MaterialTheme.colorScheme.secondary else Color.Transparent,
        contentColor = if (seleccionado) PurpleButton else MaterialTheme.colorScheme.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 6.dp)
    ) {
        Icon(painterResource(R.drawable.ic_presupuesto), contentDescription = null, tint = if (seleccionado) PurpleButton else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
        Text(texto, Modifier.padding(start = 6.dp), style = Typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}




