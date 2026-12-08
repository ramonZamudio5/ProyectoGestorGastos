package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.R

@Composable
fun EstadisticasPresupuesto(
    presupuestoMensual: Double,
    asignadoCategorias: Double,
    sinAsignar: Double,
    onEditarPresupuestoMensual: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(18.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_graficas), contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSecondary)
            Text("PLANEACIÓN DEL MES", Modifier.padding(start = 6.dp), style = Typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondary, fontWeight = FontWeight.Bold)
        }
        Text(
            "Decide cuánto quieres gastar este mes y cómo repartirlo entre tus categorías.",
            style = Typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(14.dp)).padding(12.dp)) {
            Text("PRESUPUESTO DEL MES", style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.Bottom) {
                Text("\$${presupuestoMensual.formatoDinero()}", style = Typography.headlineLarge, color = PurpleButton, fontWeight = FontWeight.ExtraBold)
                Text(" MXN", style = Typography.labelSmall, color = PurpleButton, modifier = Modifier.padding(bottom = 5.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EstadisticaCelda("Asignado a categorías", asignadoCategorias, MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
            EstadisticaCelda("Sin asignar", sinAsignar, MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
        }
        BotonPrincipal("Editar Presupuesto Mensual", onEditarPresupuestoMensual, R.drawable.ic_anadir)
    }
}

@Composable
private fun EstadisticaCelda(
    titulo: String,
    cantidad: Double,
    color: Color,
    modifier: Modifier
) {
    Column(modifier.background(color, RoundedCornerShape(12.dp)).padding(10.dp)) {
        Text(titulo, style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.size(2.dp))
        Text("\$${cantidad.formatoDinero()}", style = Typography.titleMedium,
            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiary
        )
        Text("MXN", style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

fun Double.formatoDinero(): String = "%1$,.2f".format(this)
