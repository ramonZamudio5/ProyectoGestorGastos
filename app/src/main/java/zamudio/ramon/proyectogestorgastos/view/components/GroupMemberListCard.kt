package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupAccentBackground
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupBorder
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupFieldBackground
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupMemberAccent
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupMemberText
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextPrimary
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextSecondary
import androidx.compose.ui.res.stringResource
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextStyles
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton

@Composable
fun GroupMemberListCard(
    members: List<MiembroGrupo>,
    inviteCode: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Cabecera: Título y conteo
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    style = GroupTextStyles.CardTitleBold,
                    text = stringResource(R.string.group_members_title),
                    color = MaterialTheme.colorScheme.onSecondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(GroupAccentBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        style = GroupTextStyles.LabelBold,
                        text = members.size.toString(),
                        color = PurpleButton
                    )
                }
            }
            // Filas dinámicas de miembros
            members.forEach { miembro ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GroupFieldBackground)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FotoIcono(
                        path = null,
                        respaldo = R.drawable.ic_add_person,
                        contentDescription = miembro.nombreMostrar,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        style = GroupTextStyles.ActionBold,
                        text = miembro.nombreMostrar,
                        color = GroupTextPrimary
                    )
                }
            }

            // Fila inferior: Esperando nuevos miembros
            if (inviteCode.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GroupFieldBackground)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GroupBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add_person),
                            contentDescription = null,
                            tint = GroupMemberAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
    
                    Spacer(modifier = Modifier.width(12.dp))
    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            style = GroupTextStyles.SupportingBold,
                            text = stringResource(R.string.group_waiting_members),
                            color = GroupMemberText
                        )
                        Text(
                            style = GroupTextStyles.LabelDefault,
                            text = stringResource(R.string.group_join_code, inviteCode),
                            color = GroupTextSecondary
                        )
                    }
    
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GroupBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_hourglass_empty),
                            contentDescription = null,
                            tint = GroupMemberAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}



@Preview
@Composable
fun GroupMemberListCardPreview() {
    GroupMemberListCard(listOf(MiembroGrupo(id = 1, idGrupo = 1, nombreMostrar = "Alex")), "ASDFG")
}
