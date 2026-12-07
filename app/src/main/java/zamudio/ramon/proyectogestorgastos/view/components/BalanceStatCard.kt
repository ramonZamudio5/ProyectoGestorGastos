package zamudio.ramon.proyectogestorgastos.view.components

import android.annotation.SuppressLint
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextSecondary
import androidx.compose.ui.res.stringResource
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupTextStyles
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.ui.theme.RedlogOut

enum class BalanceType {
    TE_DEBEN,
    DEBES
}

@SuppressLint("DefaultLocale")
@Composable
fun BalanceStatCard(
    modifier: Modifier = Modifier,
    type: BalanceType,
    amount: Double = 0.0
) {
    val title = when (type) {
        BalanceType.TE_DEBEN -> stringResource(R.string.group_balance_owed_to_you)
        BalanceType.DEBES -> stringResource(R.string.group_balance_you_owe)
    }
    val accentColor = when (type) {
        BalanceType.TE_DEBEN -> PurpleButton
        BalanceType.DEBES -> RedlogOut
    }
    val iconRes = when (type) {
        BalanceType.TE_DEBEN -> Icons.Default.ArrowDownward
        BalanceType.DEBES -> Icons.Default.ArrowUpward
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.tertiary),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Burbuja circular suave con la flecha diagonal
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconRes,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Textos: Etiqueta y monto formateado
            Column{
                Text(
                    style = GroupTextStyles.CaptionMedium,
                    text = title,
                    color = GroupTextSecondary,
                    )
                Text(
                    style = GroupTextStyles.CardTitleBold,
                    text = String.format("%.2f", amount),
                    color = accentColor
                )
            }
        }
    }
}

@Preview
@Composable
fun BalanceStatCardPreviewTeDeben(){
    BalanceStatCard(modifier = Modifier, BalanceType.TE_DEBEN)
}

@Preview
@Composable
fun BalanceStatCardPreviewDebes(){
    BalanceStatCard(modifier = Modifier, BalanceType.DEBES)
}