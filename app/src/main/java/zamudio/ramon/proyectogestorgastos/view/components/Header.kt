package zamudio.ramon.proyectogestorgastos.view.components

import zamudio.ramon.proyectogestorgastos.navigation.SettleGroupAccounts
import zamudio.ramon.proyectogestorgastos.navigation.RegistrarTarjeta
import zamudio.ramon.proyectogestorgastos.navigation.RegistrarMovimiento
import zamudio.ramon.proyectogestorgastos.navigation.Presupuesto
import zamudio.ramon.proyectogestorgastos.navigation.MyGroups
import zamudio.ramon.proyectogestorgastos.navigation.MetodosPago
import zamudio.ramon.proyectogestorgastos.navigation.Inicio
import zamudio.ramon.proyectogestorgastos.navigation.InfoGrupo
import zamudio.ramon.proyectogestorgastos.navigation.Historial
import zamudio.ramon.proyectogestorgastos.navigation.GroupCreatedSuccess
import zamudio.ramon.proyectogestorgastos.navigation.Graficos
import zamudio.ramon.proyectogestorgastos.navigation.EditarMovimiento
import zamudio.ramon.proyectogestorgastos.navigation.CreateEditGroup
import zamudio.ramon.proyectogestorgastos.navigation.CompleteGroupData
import zamudio.ramon.proyectogestorgastos.navigation.AñadirGasto
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination
import androidx.compose.runtime.getValue
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.navigation.Perfil
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Header(navControl: NavController, fotoPath: String? = null){
    val entradaActual by navControl.currentBackStackEntryAsState()
    val subtitulo = tituloDePantalla(entradaActual?.destination)
    TopAppBar(modifier = Modifier, colors = topAppBarColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            titleContentColor = MaterialTheme.colorScheme.onSecondary,
            navigationIconContentColor = MaterialTheme.colorScheme.onSecondary,
            actionIconContentColor = MaterialTheme.colorScheme.onSecondary
        ),
        navigationIcon = {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .padding(start = 12.dp, end = 8.dp)
                    .size(35.dp)
            )
        },
        title = {
            Column {
                Text(
                    text = "GastoClaro",
                    style = Typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitulo,
                    style = Typography.bodyMedium
                )
            }
        },
        actions = {
            IconButton(onClick = {}) {
                Icon(
                    painter = painterResource(R.drawable.ic_notificaciones),
                    contentDescription = "Notificaciones",
                    tint = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.size(25.dp)
                )
            }
            FotoIcono(
                path = fotoPath,
                respaldo = R.drawable.ic_avatar_default,
                contentDescription = "Foto de perfil",
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(40.dp)
                    // Aro morado con un espacio entre el aro y la foto
                    .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .padding(3.dp)
                    .clip(CircleShape)
                    .clickable { navControl.navigate(Perfil) }
            )
        }
    )
}

private fun tituloDePantalla(destino: NavDestination?): String {
    if (destino == null) return ""
    return when {
    destino.hasRoute(Inicio::class) -> "Inicio"
    destino.hasRoute(Presupuesto::class) -> "Presupuesto"
    destino.hasRoute(RegistrarMovimiento::class) -> "Registrar movimiento"
    destino.hasRoute(EditarMovimiento::class) -> "Editar movimiento"
    destino.hasRoute(Graficos::class) -> "Gráficos"
    destino.hasRoute(Perfil::class) -> "Perfil"
    destino.hasRoute(Historial::class) -> "Historial"
    destino.hasRoute(MetodosPago::class) -> "Métodos de pago"
    destino.hasRoute(RegistrarTarjeta::class) -> "Tarjeta"
    destino.hasRoute(MyGroups::class) -> "Mis grupos"
    destino.hasRoute(CreateEditGroup::class) || destino.hasRoute(CompleteGroupData::class) -> "Crear grupo"
    destino.hasRoute(GroupCreatedSuccess::class) -> "Grupo creado"
    destino.hasRoute(InfoGrupo::class) -> "Grupo"
    destino.hasRoute(AñadirGasto::class) -> "Gasto grupal"
    destino.hasRoute(SettleGroupAccounts::class) -> "Liquidar cuentas"
    else -> ""
    }
}

@Preview
@Composable
fun PreviewHeader(){
}
