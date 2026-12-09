package zamudio.ramon.proyectogestorgastos.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.view.preview.gastosMock
import zamudio.ramon.proyectogestorgastos.viewmodel.GraficosUiState
import zamudio.ramon.proyectogestorgastos.view.components.BannerPromedioDiario
import zamudio.ramon.proyectogestorgastos.view.components.ColumnaGastosVSEstimado
import zamudio.ramon.proyectogestorgastos.view.components.GraficaGastos
import zamudio.ramon.proyectogestorgastos.view.components.RowDeFiltros

@Composable
fun GraficosScreen(
    innerPadding: PaddingValues,
    uiState: GraficosUiState,
    onFiltroChange: (String) -> Unit,
    onNavigateToPerfil: () -> Unit,
    onNavigateToGraficos: () -> Unit
) {
    Column(Modifier.background(MaterialTheme.colorScheme.background).fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            RowDeFiltros(uiState.categoriasDisponibles, uiState.filtro, onFiltroSelected = onFiltroChange)
            Spacer(Modifier.size(10.dp))
            GraficaGastos(uiState)
            Spacer(Modifier.size(10.dp))
            BannerPromedioDiario(uiState.promedioDiario)
            Spacer(Modifier.size(10.dp))
            ColumnaGastosVSEstimado(uiState.categoriasVsPresupuesto)
        }
    }
}

@Preview
@Composable
fun PreviewGraficosScreen(){
    GraficosScreen(
        innerPadding = PaddingValues(),
        uiState = GraficosUiState(gastosFiltrados = gastosMock),
        onFiltroChange = {},
        onNavigateToPerfil = {},
        onNavigateToGraficos = {},
    )
}


