package zamudio.ramon.proyectogestorgastos.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.gastosMock
import zamudio.ramon.proyectogestorgastos.model.data.grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.relation.GrupoCompleto
import zamudio.ramon.proyectogestorgastos.model.data.presupuesto
import zamudio.ramon.proyectogestorgastos.model.data.usuarios
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.view.components.BotonPrincipal
import zamudio.ramon.proyectogestorgastos.view.components.ColumnaGastosPorFiltro
import zamudio.ramon.proyectogestorgastos.view.components.GroupCardItemInfo
import zamudio.ramon.proyectogestorgastos.view.components.PosicionDeudaGrupo
import zamudio.ramon.proyectogestorgastos.view.components.RemindGroupMembers
import zamudio.ramon.proyectogestorgastos.view.components.RowDeFiltros
import zamudio.ramon.proyectogestorgastos.view.components.TarjetaCategoriaPresupuesto

@Composable
fun InfoGrupoScreen(
    detalle: GrupoCompleto,
    gastos: List<Gasto>,
    idUsuarioActual: Int?,
    modifier: Modifier,
    onAñadirGasto: () -> Unit = {},
    onLiquidarCuentas: () -> Unit = {}
){
    val grupo = detalle.grupo
    var filtroActual by remember { mutableStateOf("todo") }
    val miDeuda = detalle.deudas.filter { it.idUsuario == idUsuarioActual }.sumOf { it.monto }
    // Mi parte de cada gasto: se reparte entre los miembros actuales
    val miConsumo = if (detalle.miembros.isNotEmpty()) gastos.sumOf { it.cantidad } / detalle.miembros.size else 0.0
    LazyColumn(
        modifier = Modifier
            .fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item{
            GroupCardItemInfo(grupo, modifier)
        }
        item {
            PosicionDeudaGrupo(deudaPendiente = miDeuda, consumoReal = miConsumo)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonPrincipal("Añadir Gasto Grupal", onAñadirGasto, R.drawable.ic_recipt)
                BotonPrincipal("Liquidar Cuentas", onLiquidarCuentas, R.drawable.ic_check)
            }
        }
        // Solo si el grupo tiene presupuesto asignado
        detalle.presupuesto?.let { presupuestoGrupo ->
            item {
                TarjetaCategoriaPresupuesto(categoria = presupuestoGrupo, onClick = {})
            }
        }
        item{
            RemindGroupMembers(detalle.miembros, detalle.deudas, idUsuarioActual)
        }
        item {
            Row(Modifier.fillMaxWidth().padding(5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Gastos Recientes", style = Typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Row(Modifier.clickable(onClick = {})) {Text("Ver todos", style = Typography.labelMedium, color = MaterialTheme.colorScheme.onSurface) }
            }
            RowDeFiltros(gastos, filtroActual, onFiltroSelected = { nuevoFiltro -> filtroActual = nuevoFiltro})
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(10.dp))) {
                if (gastos.isEmpty()) {
                    Text("Aún no hay gastos en este grupo.", Modifier.padding(16.dp),
                        style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondary)
                } else {
                    ColumnaGastosPorFiltro(filtroActual, gastos)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun InfoGrupoScreenPreview(){
    InfoGrupoScreen(
        detalle = GrupoCompleto(grupo, presupuesto, usuarios, emptyList()),
        gastos = gastosMock,
        idUsuarioActual = 1,
        modifier = Modifier
    )
}



