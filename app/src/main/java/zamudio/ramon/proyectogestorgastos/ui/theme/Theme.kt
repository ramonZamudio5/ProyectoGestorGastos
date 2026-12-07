package zamudio.ramon.proyectogestorgastos.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import zamudio.ramon.proyectogestorgastos.R

val LocalTemaOscuro = staticCompositionLocalOf { false }

@Composable
fun estiloCalendarioSegunTema(): Int =
    if (LocalTemaOscuro.current) R.style.datepicker_oscuro else R.style.datepicker

@Composable
fun colorMontoIngreso(): Color =
    if (LocalTemaOscuro.current) GroupAvatarGreen else GroupSuccessAccent

@Composable
fun colorFondoAlerta(): Color =
    if (LocalTemaOscuro.current) AlertBackgroundDark else AlertBackground

@Composable
fun colorTextoAlertaFuerte(): Color =
    if (LocalTemaOscuro.current) AlertTextStrongDark else AlertTextStrong

@Composable
fun colorTextoAlertaSuave(): Color =
    if (LocalTemaOscuro.current) AlertTextSoftDark else AlertTextSoft

@Composable
fun colorFondoIconoSuave(): Color =
    if (LocalTemaOscuro.current) IconSoftBackgroundDark else IconSoftBackground

@Composable
fun colorFondoIconoAzul(): Color =
    if (LocalTemaOscuro.current) IconSoftBlueBackgroundDark else IconSoftBlueBackground

@Composable
fun colorIndicadorNav(): Color =
    if (LocalTemaOscuro.current) NavIndicatorDark else NavIndicator

// para usar los colores se debe llamar MaterialTheme.colorScheme.background o el color que quieren

private val DarkColorScheme = darkColorScheme(
    background = ScreenDarkBackground,
    primary = PurpleButton,
    onPrimary = OffWhite,
    secondary = SecondaryDark,
    onSecondary = OffWhite,
    onBackground = PurpleButton,
    surface = ScreenDarkBackground,
    onSurface = OffWhite,
    surfaceVariant = TextFieldsDark,
    onSurfaceVariant = TextSecondaryDark,
    tertiary = TextFieldsDark,
    onTertiary = OffWhite

)

private val LightColorScheme = lightColorScheme(
    //fonde de la pantalla
    background = ScreenBackground,
    //color morado para los botones principales o cosas asi
    primary = PurpleButton,
    // el color que va dentro de los botones
    onPrimary = OffWhite,
    // color de las card o columns donde muestran los datos
    secondary = OffWhite,
    // el color de los elementos dentro de las cards tipo la info que imprimimos
    onSecondary = OffBlack,
    // color de los titulos grandes de cada pantalla, solo los titulos pq esos ocupan cambiar de un color distinto al texto
    onBackground = OffBlack,
    surface = ScreenBackground,
    //color para el texto de las pantallas que no esta dentro de las cards tipo en el login el texto debajo del titulo
    onSurface = OffBlack,
    surfaceVariant = GrayForm,
    onSurfaceVariant = GrayText,

    tertiary = BackGroundPurple,
    onTertiary = OffBlack




    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun ProyectoGestorGastosTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalTemaOscuro provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}