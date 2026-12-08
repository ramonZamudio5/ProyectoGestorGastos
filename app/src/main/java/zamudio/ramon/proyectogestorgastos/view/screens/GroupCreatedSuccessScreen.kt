package zamudio.ramon.proyectogestorgastos.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo
import zamudio.ramon.proyectogestorgastos.view.components.BotonPrincipal
import zamudio.ramon.proyectogestorgastos.view.components.GroupCreatedTopBar
import zamudio.ramon.proyectogestorgastos.view.components.GroupCreatedHeaderCard
import zamudio.ramon.proyectogestorgastos.view.components.GroupInviteCodeCard
import zamudio.ramon.proyectogestorgastos.view.components.GroupMemberListCard

@Composable
fun GroupCreatedSuccessScreen(
    group: Grupo,
    miembros: List<MiembroGrupo>,
    onClose: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {}
) {
    val nombreCreador = miembros.firstOrNull { it.usuarioUuid == group.creadorUsuarioUuid }?.nombreMostrar ?: "Creador"
    val codigoInvitacion = group.inviteCode.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp)
    ) {
        // 1. Barra superior: ¡Grupo Creado! con botón cerrar (X)
        item {
            GroupCreatedTopBar(onClose = onClose)
        }
        // 2. Tarjeta con resumen del grupo creado
        item {
            GroupCreatedHeaderCard(
                groupName = group.nombre,
                categoryTag = group.descripcion,
                creatorName = nombreCreador
            )
        }

        // 3. Tarjeta con el código de invitación único
        if (codigoInvitacion.isNotBlank()) {
            item {
                GroupInviteCodeCard(
                    code = codigoInvitacion
                )
            }
        }

        // 4. Lista de miembros actuales y estado de espera
        item {
            GroupMemberListCard(
                members = miembros,
                inviteCode = codigoInvitacion
            )
        }
        // 5. Botón principal: Ir al panel del grupo
        item {
            BotonPrincipal("Ir al Panel del Grupo", onNavigateToDashboard, R.drawable.ic_arrow_right)
        }
    }
}


@Preview
@Composable
fun GroupCreatedSuccessScreenPreview() {
    GroupCreatedSuccessScreen(
        group = Grupo(id = 1, creadorUsuarioUuid = "u1", nombre = "Viaje", descripcion = "Escapada"),
        miembros = listOf(zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo(id = 1, idGrupo = 1, nombreMostrar = "Alex"))
    )
}


