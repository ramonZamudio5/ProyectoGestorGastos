package zamudio.ramon.proyectogestorgastos.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.view.preview.gastosMock
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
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
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Historial",
                        style = Typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Revisa tus ingresos y gastos",
                        style = Typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        uiState.movimientosFiltrados.size.toString(),
                        style = Typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "movimientos",
                        style = Typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = uiState.textoBusqueda,
                onValueChange = onBusquedaChange,
                singleLine = true,
                label = { Text("Buscar movimiento") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.textoBusqueda.isNotEmpty()) {
                        IconButton(onClick = { onBusquedaChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.secondary,
                    unfocusedContainerColor = MaterialTheme.colorScheme.secondary,
                    focusedTextColor = MaterialTheme.colorScheme.onSecondary,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSecondary,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent
                ),
                shape = RoundedCornerShape(16.dp)
            )

            RowDeFiltros(
                uiState.categoriasDisponibles,
                uiState.filtro,
                mostrarFiltroIngresos = true,
                onFiltroSelected = onFiltroChange
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(20.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Actividad",
                        style = zamudio.ramon.proyectogestorgastos.ui.theme.Typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        uiState.filtro.lowercase().replaceFirstChar { it.titlecase() },
                        style = Typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (uiState.movimientosFiltrados.isEmpty()) {
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 28.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            obtenerMensajeHistorialVacio(uiState),
                            color = MaterialTheme.colorScheme.onTertiary
                        )
                    }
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


