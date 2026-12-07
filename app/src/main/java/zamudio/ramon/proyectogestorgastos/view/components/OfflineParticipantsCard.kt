package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupBorder
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextSecondary
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextStyles
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton

private const val MAX_PARTICIPANTES = 20

@Composable
fun OfflineParticipantsCard(
    nombreUsuarioActual: String,
    participantes: List<String>,
    onParticipantesChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var nuevoNombre by remember { mutableStateOf("") }
    var errorDuplicado by remember { mutableStateOf(false) }

    val nombreLimpio = nuevoNombre.trim()
    val yaExiste = nombreLimpio.isNotEmpty() && (
        participantes.any { it.equals(nombreLimpio, ignoreCase = true) } ||
            nombreLimpio.equals(nombreUsuarioActual.trim(), ignoreCase = true)
        )
    val puedeAgregar = nombreLimpio.isNotEmpty() &&
        !yaExiste &&
        participantes.size < MAX_PARTICIPANTES

    fun agregar() {
        if (yaExiste) {
            errorDuplicado = true
            return
        }
        if (!puedeAgregar) return
        onParticipantesChange(participantes + nombreLimpio)
        nuevoNombre = ""
        errorDuplicado = false
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    style = GroupTextStyles.CardTitleBold,
                    text = stringResource(R.string.group_participants_label),
                    color = MaterialTheme.colorScheme.onSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    style = GroupTextStyles.LabelDefault,
                    text = stringResource(R.string.group_participants_description),
                    color = GroupTextSecondary
                )
            }

            FilaParticipante(
                nombre = nombreUsuarioActual,
                etiqueta = stringResource(R.string.group_participants_you),
                onQuitar = null
            )

            participantes.forEach { nombre ->
                FilaParticipante(
                    nombre = nombre,
                    etiqueta = null,
                    onQuitar = { onParticipantesChange(participantes - nombre) }
                )
            }

            if (participantes.isEmpty()) {
                Text(
                    style = GroupTextStyles.CaptionDefault,
                    text = stringResource(R.string.group_participants_empty),
                    color = GroupTextSecondary
                )
            } else {
                Text(
                    style = GroupTextStyles.CaptionBold,
                    text = stringResource(
                        R.string.group_participants_count,
                        participantes.size + 1
                    ),
                    color = PurpleButton
                )
            }

            OutlinedTextField(
                value = nuevoNombre,
                onValueChange = {
                    nuevoNombre = it
                    errorDuplicado = false
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                placeholder = {
                    Text(
                        text = stringResource(R.string.group_participant_hint),
                        style = GroupTextStyles.LabelDefault,
                        color = GroupTextSecondary
                    )
                },
                isError = errorDuplicado,
                supportingText = if (errorDuplicado) {
                    {
                        Text(
                            text = stringResource(R.string.group_participant_duplicate),
                            style = GroupTextStyles.CaptionDefault,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { agregar() })
            )

            BotonPrincipal(
                stringResource(R.string.group_participant_add),
                { agregar() },
                R.drawable.ic_person_add,
                habilitado = puedeAgregar
            )
        }
    }
}

@Composable
private fun FilaParticipante(
    nombre: String,
    etiqueta: String?,
    onQuitar: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, GroupBorder, RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PurpleButton.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_avatar_default),
                contentDescription = null,
                tint = PurpleButton,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            style = GroupTextStyles.SupportingBold,
            text = nombre,
            color = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.weight(1f)
        )
        if (etiqueta != null) {
            Text(
                style = GroupTextStyles.CaptionBold,
                text = etiqueta,
                color = PurpleButton
            )
        }
        if (onQuitar != null) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.group_participant_remove),
                tint = GroupTextSecondary,
                modifier = Modifier
                    .size(18.dp)
                    .clickable(onClick = onQuitar)
            )
        }
    }
}

@Preview
@Composable
fun OfflineParticipantsCardPreview() {
    OfflineParticipantsCard(
        nombreUsuarioActual = "Alex",
        participantes = listOf("Tía Rosa", "Tío Juan"),
        onParticipantesChange = {}
    )
}
