package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.ui.theme.LightOrange
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.model.domain.CategoriaPresupuestoUsuario

@Composable
fun TarjetaCategoriaPresupuesto(
    categoria: CategoriaPresupuestoUsuario,
    modoCantidadFija: Boolean = true,
    presupuestoMensual: Double = 0.0,
    onClick: () -> Unit
) {
    val porcentaje = if (categoria.limite <= 0) 0 else (categoria.gastado / categoria.limite * 100).toInt()
    val porcentajeDelPresupuesto =
        if (presupuestoMensual <= 0.0) 0.0 else categoria.limite / presupuestoMensual * 100.0
    val mostrarPorcentaje = !modoCantidadFija && presupuestoMensual > 0.0
    val estado = when {
        porcentaje >= 95 -> "Alerta crítica"
        porcentaje >= 80 -> "Cerca del límite"
        else -> null
    }
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(categoria.icono),
                contentDescription = categoria.nombre,
                modifier = Modifier.background(categoria.colorClaro, RoundedCornerShape(9.dp)).padding(7.dp).height(24.dp)
            )
            Column(Modifier.weight(1f).padding(start = 9.dp)) {
                Text(categoria.nombre, style = Typography.titleSmall, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSecondary)
                Text(categoria.descripcion, style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("\$${categoria.gastado.formatoDinero()}", style = Typography.labelLarge,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
                Text(
                    if (mostrarPorcentaje) "de ${"%.0f".format(porcentajeDelPresupuesto)}% del presupuesto"
                    else "de \$${categoria.limite.formatoDinero()}",
                    style = Typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(7.dp).background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(8.dp))) {
            Box(Modifier.fillMaxWidth(categoria.progreso).height(7.dp).background(categoria.color, RoundedCornerShape(8.dp)))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "$porcentaje% consumido",
                modifier = Modifier.background(categoria.colorClaro, RoundedCornerShape(20.dp)).padding(horizontal = 7.dp, vertical = 2.dp),
                style = Typography.labelSmall,
                color = categoria.color
            )
            estado?.let {
                Text("  $it", style = Typography.labelSmall, color = if (porcentaje >= 95) MaterialTheme.colorScheme.error else LightOrange)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("Restan \$${(categoria.limite - categoria.gastado).coerceAtLeast(0.0).formatoDinero()}",
                    style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSecondary)
            }
        }
    }
}
