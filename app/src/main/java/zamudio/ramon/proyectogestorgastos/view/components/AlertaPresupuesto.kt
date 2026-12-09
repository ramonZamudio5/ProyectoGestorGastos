package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.foundation.background
import androidx.compose.material3.Icon
import zamudio.ramon.proyectogestorgastos.ui.theme.LocalTemaOscuro
import zamudio.ramon.proyectogestorgastos.ui.theme.Purple80
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.ui.theme.OffWhite
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.ui.theme.colorFondoAlerta
import zamudio.ramon.proyectogestorgastos.ui.theme.colorTextoAlertaFuerte
import zamudio.ramon.proyectogestorgastos.ui.theme.colorTextoAlertaSuave
import zamudio.ramon.proyectogestorgastos.R

@Composable
fun AlertaPresupuesto(
    activa: Boolean,
    porcentaje: Int,
    onActivaChange: (Boolean) -> Unit,
    onPorcentajeChange: (Int) -> Unit
) {
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(16.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_notificaciones),
                contentDescription = null,
                tint = colorTextoAlertaFuerte(),
                modifier = Modifier.background(colorFondoAlerta(), RoundedCornerShape(9.dp)).padding(7.dp)
            )
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text("Alertas de Presupuesto", style = Typography.titleSmall,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
                Text("Previene sobregiros antes de fin de mes", style = Typography.labelSmall, color = MaterialTheme.colorScheme.onSecondary)
            }
            Switch(
                checked = activa,
                onCheckedChange = onActivaChange,
                colors = SwitchDefaults.colors(checkedThumbColor = OffWhite, checkedTrackColor = PurpleButton)
            )
        }
        if (activa) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Avisarme cuando supere el:", style = Typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondary)
                Text("$porcentaje%", Modifier.weight(1f), style = Typography.titleSmall, color = if (LocalTemaOscuro.current) Purple80 else PurpleButton, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.End)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(70, 80, 90).forEach { value ->
                    Button(
                        onClick = { onPorcentajeChange(value) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (value == porcentaje) PurpleButton else MaterialTheme.colorScheme.tertiary,
                            contentColor = if (value == porcentaje) OffWhite else MaterialTheme.colorScheme.onTertiary
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 6.dp)
                    ) { Text("$value%", style = Typography.labelSmall) }
                }
            }
            Row(
                Modifier.fillMaxWidth().background(colorFondoAlerta(), RoundedCornerShape(12.dp)).padding(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text("●", color = colorTextoAlertaFuerte(), modifier = Modifier.padding(end = 6.dp))
                Column {
                    Text("ALERTA ACTIVA", style = Typography.labelSmall, color = colorTextoAlertaFuerte(), fontWeight = FontWeight.Bold)
                    Text("Recibirás notificación push y por correo al llegar al $porcentaje% de cualquier categoría asignada.", style = Typography.labelSmall, color = colorTextoAlertaSuave())
                }
            }
        }
    }
}
