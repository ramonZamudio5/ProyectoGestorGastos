package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupAvatarBlue
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import androidx.compose.ui.res.stringResource
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextStyles
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo
import zamudio.ramon.proyectogestorgastos.ui.theme.OffWhite

private const val MAX_VISIBLES = 3

@Composable
fun AvatarStack(
    modifier: Modifier = Modifier,
    miembros: List<MiembroGrupo> = emptyList(),
    usuarioUuidActual: String = ""
){
    val esActual: (MiembroGrupo) -> Boolean = { miembro ->
        (usuarioUuidActual.isNotBlank() && miembro.usuarioUuid == usuarioUuidActual) || miembro.esUsuarioActual
    }
    val otros = miembros.filterNot(esActual)
    val visibles = otros.take(MAX_VISIBLES)
    val restantes = otros.size - visibles.size
    val incluyeAlUsuario = miembros.any(esActual)
    var posicion = 0

    Row (
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        visibles.forEach { miembro ->
            FotoIcono(
                path = null,
                respaldo = R.drawable.ic_add_person,
                contentDescription = miembro.nombreMostrar,
                modifier = Modifier
                    .offset(x = (-8).dp * posicion)
                    .zIndex(posicion.toFloat())
                    .size(26.dp)
                    .border(1.5.dp, OffWhite, CircleShape)
                    .clip(CircleShape)
            )
            posicion++
        }

        if (restantes > 0) {
            BurbujaTexto("+$restantes", GroupAvatarBlue, posicion)
            posicion++
        }

        if (incluyeAlUsuario) {
            BurbujaTexto(stringResource(R.string.group_you), PurpleButton, posicion)
        }
    }
}

@Composable
private fun BurbujaTexto(texto: String, color: androidx.compose.ui.graphics.Color, posicion: Int) {
    Box(
        modifier = Modifier
            .offset(x = (-8).dp * posicion)
            .zIndex(posicion.toFloat())
            .size(26.dp)
            .border(1.5.dp, OffWhite, CircleShape)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            style = GroupTextStyles.AvatarBold,
            text = texto,
            color = OffWhite
        )
    }
}

@Preview (showBackground = true)
@Composable
fun AvatarStackPreview(){
    AvatarStack()
}
