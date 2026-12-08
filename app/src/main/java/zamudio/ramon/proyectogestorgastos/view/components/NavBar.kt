package zamudio.ramon.proyectogestorgastos.view.components

import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.navigation.Graficos
import zamudio.ramon.proyectogestorgastos.navigation.Inicio
import zamudio.ramon.proyectogestorgastos.navigation.MyGroups
import zamudio.ramon.proyectogestorgastos.navigation.Presupuesto
import zamudio.ramon.proyectogestorgastos.navigation.RegistrarMovimiento

@Composable
fun NavBar(navControl: NavController) {
    val entradaActual by navControl.currentBackStackEntryAsState()
    val destino = entradaActual?.destination

    NavigationBar(
        Modifier
            .fillMaxWidth(), containerColor = MaterialTheme.colorScheme.secondary
    ) {

        NavigationBarItem(onClick = { navControl.navigate(Inicio) }, selected = destino?.hasRoute(Inicio::class) == true, colors = navItemColors(), icon = {
            Icon(painterResource(R.drawable.ic_inicio), contentDescription = "Inicio")
        })
        NavigationBarItem(onClick = { navControl.navigate(Presupuesto) }, selected = destino?.hasRoute(Presupuesto::class) == true, colors = navItemColors(), icon = {
            Icon(painterResource(R.drawable.ic_presupuesto), contentDescription = "Presupuesto")
        })
        NavigationBarItem(
            onClick = { navControl.navigate(RegistrarMovimiento) },
            selected = destino?.hasRoute(RegistrarMovimiento::class) == true,
            colors = navItemColors(),
            icon = {
                Icon(painterResource(R.drawable.ic_anadir), contentDescription = "Agregar gasto")
            })
        NavigationBarItem(onClick = { navControl.navigate(MyGroups) }, selected = destino?.hasRoute(MyGroups::class) == true, colors = navItemColors(), icon = {
            Icon(painterResource(R.drawable.ic_grupos), contentDescription = "Grupos")
        })
        NavigationBarItem(onClick = { navControl.navigate(Graficos) }, selected = destino?.hasRoute(Graficos::class) == true, colors = navItemColors(), icon = {
            Icon(painter = painterResource(R.drawable.ic_graficas), contentDescription = "grafica")
        })
    }
}

@Composable
private fun navItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.primary,
    unselectedIconColor = MaterialTheme.colorScheme.onSecondary,
    selectedTextColor = MaterialTheme.colorScheme.onSecondary,
    unselectedTextColor = MaterialTheme.colorScheme.onSecondary,
    indicatorColor = MaterialTheme.colorScheme.secondary
)
