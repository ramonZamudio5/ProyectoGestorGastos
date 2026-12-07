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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupBorder
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextSecondary
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextStyles
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton

@Composable
fun GroupModeSelectorCard(
    esOnline: Boolean,
    onModoSeleccionado: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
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
                    text = stringResource(R.string.group_mode_label),
                    color = MaterialTheme.colorScheme.onSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    style = GroupTextStyles.LabelDefault,
                    text = stringResource(R.string.group_mode_description),
                    color = GroupTextSecondary
                )
            }

            OpcionModo(
                iconRes = R.drawable.ic_grupos,
                titulo = stringResource(R.string.group_mode_online_title),
                subtitulo = stringResource(R.string.group_mode_online_subtitle),
                seleccionada = esOnline,
                onClick = { onModoSeleccionado(true) }
            )
            OpcionModo(
                iconRes = R.drawable.ic_person_add,
                titulo = stringResource(R.string.group_mode_offline_title),
                subtitulo = stringResource(R.string.group_mode_offline_subtitle),
                seleccionada = !esOnline,
                onClick = { onModoSeleccionado(false) }
            )
        }
    }
}

@Composable
private fun OpcionModo(
    iconRes: Int,
    titulo: String,
    subtitulo: String,
    seleccionada: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (seleccionada) 2.dp else 1.dp,
                color = if (seleccionada) PurpleButton else GroupBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PurpleButton.copy(alpha = if (seleccionada) 0.20f else 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = PurpleButton,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                style = GroupTextStyles.BodyBold,
                text = titulo,
                color = MaterialTheme.colorScheme.onSecondary
            )
            Text(
                style = GroupTextStyles.CaptionDefault,
                text = subtitulo,
                color = GroupTextSecondary
            )
        }
        if (seleccionada) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = stringResource(R.string.group_selected),
                tint = PurpleButton,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Preview
@Composable
fun GroupModeSelectorCardPreview() {
    GroupModeSelectorCard(esOnline = false, onModoSeleccionado = {})
}
