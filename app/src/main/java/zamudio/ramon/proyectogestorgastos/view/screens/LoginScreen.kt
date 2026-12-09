package zamudio.ramon.proyectogestorgastos.view.screens

import zamudio.ramon.proyectogestorgastos.view.components.pedirHuellaCifrada
import zamudio.ramon.proyectogestorgastos.view.components.BotonSecundario
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.ui.theme.GroupFieldBackground
import zamudio.ramon.proyectogestorgastos.ui.theme.OffBlack
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import javax.crypto.Cipher
import zamudio.ramon.proyectogestorgastos.view.components.BotonPrincipal

@Composable
fun LoginScreen(
    innerPadding: PaddingValues,
    navigateToRegister: () -> Unit,
    onIniciarSesion: (correo: String, password: String) -> Unit,
    error: String? = null,
    // Solo se muestra si algún usuario activó la huella en este teléfono
    mostrarHuella: Boolean = false,
    onPrepararHuella: ((Cipher?) -> Unit) -> Unit = { it(null) },
    onHuellaCorrecta: (Cipher) -> Unit = {}
) {
    val context = LocalContext.current
    var errorHuella by remember { mutableStateOf<String?>(null) }
    var user by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val textFieldColors = TextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.tertiary,
        unfocusedContainerColor = MaterialTheme.colorScheme.tertiary,
        focusedTextColor = MaterialTheme.colorScheme.onTertiary,
        unfocusedTextColor = MaterialTheme.colorScheme.onTertiary,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        focusedPlaceholderColor = Color(0xFFA1A1AA),
        unfocusedPlaceholderColor = Color(0xFFA1A1AA)
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(innerPadding)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("¡Bienvenido!", style = Typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text(
            "Administra tus finanzas y gastos de forma clara, segura y sin complicaciones.",
            style = Typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(32.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.secondary)
        ) {
            Column(Modifier.padding(24.dp)) {
                Text("Correo Electrónico", style = Typography.labelLarge, color = MaterialTheme.colorScheme.onSecondary)
                Spacer(Modifier.height(8.dp))
                TextField(
                    value = user,
                    onValueChange = { user = it },
                    placeholder = { Text("ejemplo@gastoclaro.com") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
                    singleLine = true,
                    colors = textFieldColors
                )

                Spacer(Modifier.height(20.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Contraseña", style = Typography.labelLarge, color = MaterialTheme.colorScheme.onSecondary)
                    Text(text = "¿Olvidaste tu contraseña?", Modifier.clickable { }, style = Typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                TextField(
                    value = password,
                    onValueChange = { password = it },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                painter = painterResource(id = if (passwordVisible) R.drawable.ic_ojo_abierto else R.drawable.ic_ojo_cerrado),
                                contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                                tint = Color(0xFF667085)
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
                    colors = textFieldColors,
                    singleLine = true
                )
            }

            HorizontalDivider(color = PurpleButton.copy(alpha = 0.3f), thickness = 1.dp)

            Column(Modifier.padding(24.dp)) {
                (errorHuella ?: error)?.let {
                    Text(it, style = Typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                }
                BotonPrincipal("Iniciar Sesión", {
                    errorHuella = null
                    onIniciarSesion(user, password)
                })
                if (mostrarHuella) {
                    Spacer(Modifier.height(8.dp))
                    BotonSecundario("Iniciar sesión con huella", {
                        errorHuella = null
                        onPrepararHuella { cipher ->
                            if (cipher == null) {
                                errorHuella = "No se pudo preparar el inicio biométrico. Inicia sesión con tu contraseña."
                            } else {
                                pedirHuellaCifrada(
                                    context = context,
                                    cipher = cipher,
                                    paraGuardar = false,
                                    onExito = onHuellaCorrecta,
                                    onError = { errorHuella = it }
                                )
                            }
                        }
                    }, R.drawable.ic_fingerprint)
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "¿Aún no tienes una cuenta en GastoClaro?",
                style = Typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.clickable { navigateToRegister() }, verticalAlignment = Alignment.CenterVertically) {
                Text("Regístrate", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.width(4.dp))
                Icon(
                    painter = painterResource(id = R.drawable.ic_person_add),
                    contentDescription = "Icono Registrar",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Preview()
@Composable
fun PreviewLogin(){
    LoginScreen(PaddingValues(15.dp), {}, { _, _ -> })
}