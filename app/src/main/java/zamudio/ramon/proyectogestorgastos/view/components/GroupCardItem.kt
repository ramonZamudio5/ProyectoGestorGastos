package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.Icons
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupAccentBackground
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextPlaceholder
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextSecondary
import androidx.compose.ui.res.stringResource
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextStyles
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton

@Composable
fun GroupCardItemInfo(
    grupo: Grupo,
    modifier: Modifier = Modifier,
    miembros: List<MiembroGrupo> = emptyList(),
    usuarioUuidActual: String = "",
    ultimoGasto: String? = null,
    totalGastado: Double = 0.0
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GroupAccentBackground),
                    contentAlignment = Alignment.Center
                ) {
                    FotoIcono(
                        path = grupo.fotoPath,
                        respaldo = grupo.tipoGrupo.iconRes,
                        contentDescription = grupo.nombre,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            style = GroupTextStyles.LabelBold,
                            text = grupo.nombre,
                            color = MaterialTheme.colorScheme.onSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GroupAccentBackground
                        ) {
                            Text(
                                style = GroupTextStyles.CaptionBold,
                                text = grupo.tipoGrupo.title,
                                color = PurpleButton,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))

                    Text(

                        style = GroupTextStyles.LabelDefault,
                        text = stringResource(R.string.group_total, totalGastado.toString()),
                        color = GroupTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = GroupTextPlaceholder,
                    modifier = Modifier.size(15.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AvatarStack(miembros = miembros, usuarioUuidActual = usuarioUuidActual)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(style = GroupTextStyles.LabelDefault, text = stringResource(R.string.group_last_expense_label), color = GroupTextSecondary)
                    Text(
                        style = GroupTextStyles.LabelBold,
                        text = ultimoGasto ?: "Sin gastos",
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }

        }
    }
}

@Composable
fun GroupCardItem(
    grupo: Grupo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // Tu saldo en el grupo: positivo = te deben, negativo = debes
    saldo: Double = 0.0,
    miembros: List<MiembroGrupo> = emptyList(),
    usuarioUuidActual: String = "",
    ultimoGasto: String? = null,
    totalGastado: Double = 0.0
) {
    Card(
        modifier = modifier
            .fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GroupAccentBackground),
                    contentAlignment = Alignment.Center
                ) {
                    FotoIcono(
                        path = grupo.fotoPath,
                        respaldo = grupo.tipoGrupo.iconRes,
                        contentDescription = grupo.nombre,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            style = GroupTextStyles.LabelBold,
                            text = grupo.nombre,
                            color = MaterialTheme.colorScheme.onSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GroupAccentBackground
                        ) {
                            Text(
                                style = GroupTextStyles.CaptionBold,
                                text = grupo.tipoGrupo.title,
                                color = PurpleButton,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))

                    Text(

                        style = GroupTextStyles.LabelDefault,
                        text = stringResource(R.string.group_total, totalGastado.toString()),
                        color = GroupTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = GroupTextPlaceholder,
                    modifier = Modifier.size(15.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AvatarStack(miembros = miembros, usuarioUuidActual = usuarioUuidActual)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(style = GroupTextStyles.LabelDefault, text = stringResource(R.string.group_last_expense_label), color = GroupTextSecondary)
                    Text(
                        style = GroupTextStyles.LabelBold,
                        text = ultimoGasto ?: "Sin gastos",
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.tertiary)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GroupAccentBackground
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = PurpleButton,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            style = GroupTextStyles.LabelBold,
                            text = when {
                                saldo > 0.0 -> stringResource(R.string.group_amount_owed, "%,.2f".format(saldo))
                                saldo < 0.0 -> "Debes $${"%,.2f".format(-saldo)} MXN"
                                else -> "Al corriente"
                            },
                            color = PurpleButton
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun GroupCardItemPreview() {
    GroupCardItem(
        grupo = Grupo(creadorUsuarioUuid = "preview", nombre = "Viaje", descripcion = "Escapada", tipoGrupo = zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoGrupo.AMIGOS),
        onClick = {}
    )
}
