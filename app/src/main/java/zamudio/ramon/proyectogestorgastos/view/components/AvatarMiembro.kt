package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import zamudio.ramon.proyectogestorgastos.ui.theme.OffWhite
import zamudio.ramon.proyectogestorgastos.ui.theme.PaletaAvatares
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import java.io.File

@Composable
fun AvatarMiembro(
    nombre: String,
    modifier: Modifier = Modifier,
    fotoPath: String? = null,
    tamano: Dp = 40.dp,
    forma: Shape = CircleShape
) {
    val archivo = fotoPath?.takeIf { it.isNotBlank() }?.let(::File)

    if (archivo != null && archivo.exists()) {
        AsyncImage(
            model = archivo,
            contentDescription = nombre,
            contentScale = ContentScale.Crop,
            modifier = modifier.size(tamano).clip(forma)
        )
    } else {
        Box(
            modifier = modifier
                .size(tamano)
                .clip(forma)
                .background(colorDeNombre(nombre)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = inicialesDe(nombre),
                color = OffWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = Typography.labelLarge.copy(fontSize = (tamano.value * 0.38f).sp)
            )
        }
    }
}

fun inicialesDe(nombre: String): String {
    val palabras = nombre.trim()
        .split(" ", "\t")
        .filter { it.isNotBlank() }

    return when {
        palabras.isEmpty() -> "?"
        palabras.size == 1 -> palabras.first().take(2).uppercase()
        else -> "${palabras.first().first()}${palabras.last().first()}".uppercase()
    }
}

fun colorDeNombre(nombre: String) =
    PaletaAvatares[Math.floorMod(nombre.trim().lowercase().hashCode(), PaletaAvatares.size)]

@Preview(showBackground = true)
@Composable
fun AvatarMiembroPreview() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AvatarMiembro(nombre = "Adolfo Ortega")
        AvatarMiembro(nombre = "Tía Rosa")
        AvatarMiembro(nombre = "Tío Juan")
        AvatarMiembro(nombre = "Primo Luis")
        AvatarMiembro(nombre = "Camila")
    }
}
