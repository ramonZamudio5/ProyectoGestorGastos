package zamudio.ramon.proyectogestorgastos.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.view.preview.gastosMock
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.viewmodel.HistorialUiState
import zamudio.ramon.proyectogestorgastos.view.components.ColumnaGastosPorFiltro
import zamudio.ramon.proyectogestorgastos.view.components.RowDeFiltros

@Composable
fun HistorialScreen(
    innerPadding: PaddingValues,
    uiState: HistorialUiState,
    onBusquedaChange: (String) -> Unit,
    onFiltroChange: (String) -> Unit,
    onNavigateToPerfil: () -> Unit,
    onNavigateToGraficos: () -> Unit,
    onEditarGasto: (Gasto) -> Unit = {},
    onEliminarGasto: (Gasto) -> Unit = {}
) {
    Column(Modifier.background(MaterialTheme.colorScheme.background).fillMaxHeight().padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            , verticalArrangement = Arrangement.SpaceBetween) {
            OutlinedTextField(value = uiState.textoBusqueda, onValueChange = onBusquedaChange, singleLine = true,
                label = {
                    Text("Buscar movimiento, tienda o concepto...")
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.secondary,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSecondary, focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedContainerColor = MaterialTheme.colorScheme.secondary, disabledContainerColor = MaterialTheme.colorScheme.secondary,
                errorContainerColor = MaterialTheme.colorScheme.secondary, focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent, disabledBorderColor = Color.Transparent,
                errorBorderColor = Color.Transparent), shape = RoundedCornerShape(10.dp))
            Spacer(Modifier.size(10.dp))
            RowDeFiltros(uiState.categoriasDisponibles, uiState.filtro, mostrarFiltroIngresos = true, onFiltroSelected = onFiltroChange)
            Spacer(Modifier.size(10.dp))
            Column(modifier = Modifier.background(color= MaterialTheme.colorScheme.secondary, shape= RoundedCornerShape(10.dp)).padding(10.dp)) {
                if (uiState.movimientosFiltrados.isEmpty()) {
                    Text(
                        obtenerMensajeHistorialVacio(uiState),
                        Modifier.padding(6.dp), color = MaterialTheme.colorScheme.onSecondary
                    )
                } else {
                    ColumnaGastosPorFiltro(uiState.filtro, uiState.movimientosFiltrados, onEditarGasto, onEliminarGasto)
                }
            }
        }
    }
}

private fun obtenerMensajeHistorialVacio(uiState: HistorialUiState): String = when {
    uiState.movimientos.isEmpty() -> "Aún no registras movimientos."
    uiState.textoBusqueda.isNotBlank() -> "No hay movimientos que coincidan con \"${uiState.textoBusqueda}\"."
    uiState.filtro.equals("dia", ignoreCase = true) -> "No tienes movimientos registrados hoy."
    uiState.filtro.equals("mes", ignoreCase = true) -> "No tienes movimientos registrados este mes."
    uiState.filtro.equals("ingresos", ignoreCase = true) -> "Aún no registras ingresos."
    else -> "No tienes gastos en esta categoría."
}

@Preview(showBackground = true)
@Composable
fun PreviewHistorialScreen(){
    HistorialScreen(
        innerPadding = PaddingValues(),
        uiState = HistorialUiState(movimientos = gastosMock, movimientosFiltrados = gastosMock),
        onBusquedaChange = {},
        onFiltroChange = {},
        onNavigateToPerfil = {},
        onNavigateToGraficos = {}
    )
}


