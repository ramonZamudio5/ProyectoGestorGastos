package zamudio.ramon.proyectogestorgastos.view.screens

import zamudio.ramon.proyectogestorgastos.model.domain.CategoriaPresupuestoUsuario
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.view.preview.gastosMock
import zamudio.ramon.proyectogestorgastos.model.domain.filtrarGastos
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.view.components.BannerPromedioDiario
import zamudio.ramon.proyectogestorgastos.view.components.ColumnaGastosVSEstimado
import zamudio.ramon.proyectogestorgastos.view.components.GraficaGastos
import zamudio.ramon.proyectogestorgastos.view.components.RowDeFiltros

@Composable
fun GraficosScreen(innerPadding: PaddingValues, gastos:List<Gasto>, onNavigateToPerfil:()-> Unit, onNavigateToGraficos: ()-> Unit,
                   categorias: List<CategoriaPresupuestoUsuario> = emptyList()){
    var filtroActual by remember { mutableStateOf("todo") }
    // Las gráficas se calculan solo con los gastos del filtro elegido
    val gastosFiltrados = filtrarGastos(gastos, filtroActual)
    Column(Modifier.background(MaterialTheme.colorScheme.background).fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            RowDeFiltros(gastos, filtroActual, onFiltroSelected = { nuevoFiltro -> filtroActual = nuevoFiltro})
            Spacer(Modifier.size(10.dp))
            GraficaGastos(gastosFiltrados, categorias.sumOf { it.limite })
            Spacer(Modifier.size(10.dp))
            BannerPromedioDiario(gastosFiltrados)
            Spacer(Modifier.size(10.dp))
            ColumnaGastosVSEstimado(gastosFiltrados, categorias)
        }
    }
}

@Preview
@Composable
fun PreviewGraficosScreen(){
    GraficosScreen(PaddingValues(), gastosMock, {}, {}, CategoriaPresupuesto.entries.map { CategoriaPresupuestoUsuario(it, it.limitePredeterminado, 0.0) })
}


