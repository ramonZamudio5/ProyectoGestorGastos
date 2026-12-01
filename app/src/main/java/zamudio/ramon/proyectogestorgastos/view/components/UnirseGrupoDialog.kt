package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography

@Composable
fun UnirseGrupoDialog(
    error: String?,
    onUnirse: (codigo: String) -> Unit,
    onDismiss: () -> Unit
) {
    var codigo by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Unirse a un grupo") },
        text = {
            Column {
                Text("Escribe el código de invitación que te compartieron.", style = Typography.bodySmall)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = codigo,
                    onValueChange = { codigo = it.uppercase().take(6) },
                    placeholder = { Text("ej. K7P2QX") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, style = Typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onUnirse(codigo) }) { Text("Unirme", color = PurpleButton) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
