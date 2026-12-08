package zamudio.ramon.proyectogestorgastos.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextStyles
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.tiposDisponibles
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.view.components.BarraProgreso
import zamudio.ramon.proyectogestorgastos.view.components.BotonPrincipal
import zamudio.ramon.proyectogestorgastos.view.components.GroupBudgetInputCard
import zamudio.ramon.proyectogestorgastos.view.components.GroupDescriptionCard
import zamudio.ramon.proyectogestorgastos.view.components.GroupSummaryHeaderCard
import java.math.BigDecimal

@Composable
fun CompleteGroupDataScreen(
    nombreGrupo: String = "",
    tipoGrupo: TipoGrupo? = null,
    onCrearGrupo: (presupuesto: Double?, descripcion: String) -> Unit = { _, _ -> },
    onEditGroupClick: () -> Unit = {}
) {
    var budget by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val normalizedBudget = budget.trim().replace(',', '.')
    val budgetAmount = if (normalizedBudget.matches(Regex("[0-9]+(?:\\.[0-9]{1,2})?"))) {
        normalizedBudget.toBigDecimalOrNull()
    } else {
        null
    }
    val budgetError = when {
        budget.isBlank() -> null
        budgetAmount == null -> stringResource(R.string.group_budget_invalid_format)
        budgetAmount <= BigDecimal.ZERO -> stringResource(R.string.group_budget_must_be_positive)
        else -> null
    }

LazyColumn(
        modifier = Modifier
            .fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp)
    ) {
        // 1. Barra de progreso (Paso 2 de 2)
        item {
            BarraProgreso(2, 2)
        }

        // 2. Encabezado de la pantalla
        item {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    style = GroupTextStyles.TitleBold,
                    text = stringResource(R.string.group_complete_title),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    style = GroupTextStyles.SupportingDefaultLine18,
                    text = stringResource(R.string.group_complete_description),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 3. Resumen compacto del grupo (con botón para editar el paso 1)
        item {
            GroupSummaryHeaderCard(
                typeGroup = tipoGrupo ?: tiposDisponibles.first(),
                groupName = nombreGrupo,
                onEditClick = onEditGroupClick
            )
        }

        // 4. Presupuesto estimado en pesos mexicanos (fijo MXN)
        item {
            GroupBudgetInputCard(
                budget = budget,
                onBudgetChange = { budget = it },
                errorMessage = budgetError
            )
        }

        // 5. Nota o descripción
        item {
            GroupDescriptionCard(
                description = description,
                onDescriptionChange = { description = it }
            )
        }

        // 6. Botón de acción principal
        item {
            BotonPrincipal("Finalizar y Crear Grupo", {
                // El presupuesto es opcional: vacío = sin presupuesto
                if (budgetError == null) onCrearGrupo(budgetAmount?.toDouble(), description)
            },
                R.drawable.ic_check)
        }

    }
}


@Preview
@Composable
fun CompleteGroupDataScreenPreview(){
    CompleteGroupDataScreen()
}


