package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextStyles
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.ui.theme.SecondaryBackgroundColor

@Composable
fun RemindGroupMembers(
    miembros: List<MiembroGrupo>,
    deudas: List<DeudaGrupo>,
    idMiembroActual: Int? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            miembros.forEach { miembro ->
                // Suma de las deudas pendientes de este miembro en el grupo
                val montoPorPersona = deudas.filter { it.idMiembroDeudor == miembro.id && !it.saldada }.sumOf { it.monto }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.tertiary)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FotoIcono(
                        path = null,
                        respaldo = R.drawable.ic_add_person,
                        contentDescription = miembro.nombreMostrar,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            style = GroupTextStyles.ActionBold,
                            text = if (miembro.id == idMiembroActual) "${miembro.nombreMostrar} (Tú)" else miembro.nombreMostrar,
                            color = MaterialTheme.colorScheme.onTertiary
                        )
                        Text(
                            style = GroupTextStyles.ActionBold,
                            text = if (montoPorPersona > 0) "Debe: $${"%.2f".format(montoPorPersona)}" else "Al corriente",
                            color = MaterialTheme.colorScheme.onTertiary
                        )
                    }
                    // Solo se puede recordar a otros miembros que deben algo
                    if (montoPorPersona > 0 && miembro.id != idMiembroActual) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(
                            onClick = {
                                Toast.makeText(context, "Recordatorio para ${miembro.nombreMostrar}", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SecondaryBackgroundColor,
                                contentColor = PurpleButton
                            )
                        ) {
                            Text("Recordar")
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun RemindGroupMembersPreview() {
    RemindGroupMembers(
        miembros = listOf(
            MiembroGrupo(id = 1, idGrupo = 1, nombreMostrar = "Alex", esUsuarioActual = true),
            MiembroGrupo(id = 2, idGrupo = 1, nombreMostrar = "Sam")
        ),
        deudas = listOf(DeudaGrupo(idGasto = 1, idGrupo = 1, idMiembroDeudor = 2, idMiembroAcreedor = 1, monto = 500.0)),
        idMiembroActual = 1
    )
}
