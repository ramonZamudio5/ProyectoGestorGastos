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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.model.data.gastosMock
import zamudio.ramon.proyectogestorgastos.model.data.buscarGastos
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.view.components.ColumnaGastosPorFiltro
import zamudio.ramon.proyectogestorgastos.view.components.RowDeFiltros

@Composable
fun HistorialScreen(innerPadding: PaddingValues, movimientos: List<Gasto>, onNavigateToPerfil:()-> Unit, onNavigateToGraficos: ()-> Unit,
                    onEditarGasto: (Gasto) -> Unit = {}, onEliminarGasto: (Gasto) -> Unit = {}){
    var filtroActual by remember { mutableStateOf("todo") }
    var busqueda by remember { mutableStateOf("") }
    var movimientoPendienteEliminar by remember { mutableStateOf<Gasto?>(null) }
    val movimientosEncontrados = buscarGastos(movimientos, busqueda)
    Column(Modifier.background(MaterialTheme.colorScheme.background).fillMaxHeight().padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            , verticalArrangement = Arrangement.SpaceBetween) {
            OutlinedTextField(value = busqueda, onValueChange = { busqueda = it }, singleLine = true,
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
            RowDeFiltros(movimientos, filtroActual, onFiltroSelected = { nuevoFiltro -> filtroActual = nuevoFiltro})
            Spacer(Modifier.size(10.dp))
            Column(modifier = Modifier.background(color= MaterialTheme.colorScheme.secondary, shape= RoundedCornerShape(10.dp)).padding(10.dp)) {
                if (movimientosEncontrados.isEmpty()) {
                    Text(
                        if (movimientos.isEmpty()) "Aún no registras movimientos." else "No hay movimientos que coincidan con \"$busqueda\".",
                        Modifier.padding(6.dp), color = MaterialTheme.colorScheme.onSecondary
                    )
                } else {
                    ColumnaGastosPorFiltro(
                        filtroActual,
                        movimientosEncontrados,
                        onEditarGasto,
                        onSolicitarEliminar = { movimiento -> movimientoPendienteEliminar = movimiento }
                    )
                }
            }
        }
    }

    movimientoPendienteEliminar?.let { movimiento ->
        AlertDialog(
            onDismissRequest = { movimientoPendienteEliminar = null },
            title = { Text("Eliminar movimiento") },
            text = { Text("¿Seguro que quieres eliminar \"${movimiento.nombre}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    movimientoPendienteEliminar = null
                    onEliminarGasto(movimiento)
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { movimientoPendienteEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewHistorialScreen(){
    HistorialScreen(PaddingValues(), gastosMock, {},{})
}


