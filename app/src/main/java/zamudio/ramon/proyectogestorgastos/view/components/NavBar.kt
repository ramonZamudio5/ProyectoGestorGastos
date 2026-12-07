package zamudio.ramon.proyectogestorgastos.view.components

import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import zamudio.ramon.proyectogestorgastos.navigation.Graficos
import zamudio.ramon.proyectogestorgastos.navigation.Inicio
import zamudio.ramon.proyectogestorgastos.navigation.MyGroups
import zamudio.ramon.proyectogestorgastos.navigation.Presupuesto
import zamudio.ramon.proyectogestorgastos.navigation.RegistrarMovimiento
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextStyles
import zamudio.ramon.proyectogestorgastos.ui.theme.colorIndicadorNav

@Composable
fun NavBar(navControl: NavController) {
    val entradaActual by navControl.currentBackStackEntryAsState()
    val destino = entradaActual?.destination

    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.secondary
    ) {
        ItemNav(
            seleccionado = destino?.hasRoute(Inicio::class) == true,
            iconoActivo = Icons.Filled.GridView,
            iconoInactivo = Icons.Outlined.GridView,
            etiqueta = "Inicio",
            onClick = { navControl.navigate(Inicio) }
        )
        ItemNav(
            seleccionado = destino?.hasRoute(Presupuesto::class) == true,
            iconoActivo = Icons.Filled.AccountBalanceWallet,
            iconoInactivo = Icons.Outlined.AccountBalanceWallet,
            etiqueta = "Presupuesto",
            onClick = { navControl.navigate(Presupuesto) }
        )
        ItemNav(
            seleccionado = destino?.hasRoute(RegistrarMovimiento::class) == true,
            iconoActivo = Icons.Filled.AddCircle,
            iconoInactivo = Icons.Outlined.AddCircle,
            etiqueta = "Agregar",
            onClick = { navControl.navigate(RegistrarMovimiento) }
        )
        ItemNav(
            seleccionado = destino?.hasRoute(MyGroups::class) == true,
            iconoActivo = Icons.Filled.Groups,
            iconoInactivo = Icons.Outlined.Groups,
            etiqueta = "Grupos",
            onClick = { navControl.navigate(MyGroups) }
        )
        ItemNav(
            seleccionado = destino?.hasRoute(Graficos::class) == true,
            iconoActivo = Icons.Filled.PieChart,
            iconoInactivo = Icons.Outlined.PieChart,
            etiqueta = "Gráficas",
            onClick = { navControl.navigate(Graficos) }
        )
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.ItemNav(
    seleccionado: Boolean,
    iconoActivo: ImageVector,
    iconoInactivo: ImageVector,
    etiqueta: String,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = seleccionado,
        onClick = onClick,
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            indicatorColor = colorIndicadorNav()
        ),
        icon = {
            Icon(
                imageVector = if (seleccionado) iconoActivo else iconoInactivo,
                contentDescription = etiqueta,
                modifier = Modifier.size(24.dp)
            )
        },
        label = {
            Text(
                text = etiqueta,
                style = GroupTextStyles.CaptionDefault,
                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal
            )
        },
        alwaysShowLabel = true
    )
}
