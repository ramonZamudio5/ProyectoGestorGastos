package zamudio.ramon.proyectogestorgastos.view.screens

import zamudio.ramon.proyectogestorgastos.view.components.pedirHuella
import zamudio.ramon.proyectogestorgastos.view.components.pedirHuellaCifrada
import zamudio.ramon.proyectogestorgastos.view.components.huellaFuerteDisponible
import zamudio.ramon.proyectogestorgastos.view.components.nuevaCifraBiometrica
import java.time.LocalDate
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.TextButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.text.KeyboardOptions
import android.widget.Toast
import android.app.DatePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.local.SesionUsuario
import java.time.format.DateTimeFormatter
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.local.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.ui.theme.BackgroundRed
import zamudio.ramon.proyectogestorgastos.ui.theme.DarkGray
import zamudio.ramon.proyectogestorgastos.ui.theme.GrayForm
import zamudio.ramon.proyectogestorgastos.ui.theme.GrayText
import zamudio.ramon.proyectogestorgastos.ui.theme.PurpleButton
import zamudio.ramon.proyectogestorgastos.ui.theme.colorFondoIconoSuave
import zamudio.ramon.proyectogestorgastos.ui.theme.colorFondoIconoAzul
import zamudio.ramon.proyectogestorgastos.ui.theme.RedlogOut
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography
import zamudio.ramon.proyectogestorgastos.ui.theme.LocalTemaOscuro
import zamudio.ramon.proyectogestorgastos.ui.theme.estiloCalendarioSegunTema
import zamudio.ramon.proyectogestorgastos.view.components.FotoIcono
import javax.crypto.Cipher

@Composable
fun PerfilScreen(
    usuario: SesionUsuario,
    onCerrarSesion: () -> Unit,
    navigateToMetodosPago: () -> Unit = {},
    onFotoElegida: (String?, (String?) -> Unit) -> Unit = { _, resultado -> resultado(null) },
    onGuardarDatos: (nombre: String, apellidoPaterno: String, apellidoMaterno: String, genero: String, fechaNacimiento: LocalDate?, onResultado: (String?) -> Unit) -> Unit = { _, _, _, _, _, resultado -> resultado(null) },
    onCambiarPassword: (actual: String, nueva: String, onResultado: (String?) -> Unit) -> Unit = { _, _, _ -> },
    biometriaActiva: Boolean = false,
    onCambiarBiometria: (Boolean, Cipher?, (String?) -> Unit) -> Unit = { _, _, resultado -> resultado(null) },
    onCambiarTemaOscuro: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var mostrarOpcionesFoto by remember { mutableStateOf(false) }
    var editandoDatos by remember { mutableStateOf(false) }
    var cambiandoPassword by remember { mutableStateOf(false) }

    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()){ uri ->
        if(uri != null) scope.launch {
            val ruta = ImagenesLocales.guardarDesdeUri(context, uri)
            if (ruta == null) Toast.makeText(context, "No se pudo procesar la imagen", Toast.LENGTH_SHORT).show()
            else onFotoElegida(ruta) { error ->
                Toast.makeText(context, error ?: "Foto actualizada", Toast.LENGTH_SHORT).show()
            }
        }
    }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if(bitmap != null ) scope.launch {
            val ruta = ImagenesLocales.guardarDesdeBitmap(context, bitmap)
            if (ruta == null) Toast.makeText(context, "No se pudo procesar la imagen", Toast.LENGTH_SHORT).show()
            else onFotoElegida(ruta) { error ->
                Toast.makeText(context, error ?: "Foto actualizada", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
        .padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.secondary)
                .padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.BottomEnd) {
                   FotoIcono(
                       path = usuario.fotoUrl,
                       respaldo = R.drawable.ic_avatar_default,
                       contentDescription = "foto de perfil",
                       modifier = Modifier.size(100.dp)
                           .border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                           .padding(5.dp)
                           .clip(CircleShape)
                   )
                    Box{
                        IconButton(
                            onClick = {mostrarOpcionesFoto = true},
                            Modifier.size(36.dp).background(MaterialTheme.colorScheme.primary ,CircleShape)
                        ) {
                            Icon(painterResource(R.drawable.ic_camara), contentDescription = "Cambiar foto",
                                tint = Color.White, modifier = Modifier.size(18.dp)
                                )
                        }
                        DropdownMenu(expanded = mostrarOpcionesFoto, onDismissRequest = { mostrarOpcionesFoto = false }) {
                            DropdownMenuItem(text = { Text("Tomar foto") }, onClick = {
                                mostrarOpcionesFoto = false
                                camara.launch(null)
                            })
                            DropdownMenuItem(text = { Text("Elegir de galería") }, onClick = {
                                mostrarOpcionesFoto = false
                                galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            })
                            if (usuario.fotoUrl != null) {
                                DropdownMenuItem(text = { Text("Quitar foto") }, onClick = {
                                    mostrarOpcionesFoto = false
                                    onFotoElegida(null) { error ->
                                        Toast.makeText(context, error ?: "Foto eliminada", Toast.LENGTH_SHORT).show()
                                    }
                                })
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(usuario.nombre.ifBlank { "Sin sesión" }, style = Typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(16.dp))

            TarjetaDatosPersonales(usuario, onEditar = { editandoDatos = true })
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.secondary)
                    .clickable(onClick = navigateToMetodosPago).padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(R.drawable.ic_presupuesto), contentDescription = null, tint = PurpleButton)
                Spacer(Modifier.width(12.dp))
                Text("Métodos de pago", Modifier.weight(1f), style = Typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSecondary)
                Icon(painterResource(R.drawable.ic_arrow_right), contentDescription = "Abrir métodos de pago", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(16.dp))
            TarjetaSeguridad(
                biometriaActiva = biometriaActiva,
                onCambiarBiometria = onCambiarBiometria,
                onCambiarPassword = { cambiandoPassword = true }
            )
            Spacer(Modifier.height(16.dp))
            TarjetaApariencia(
                temaOscuroActivo = LocalTemaOscuro.current,
                onCambiarTemaOscuro = onCambiarTemaOscuro
            )
            Spacer(modifier = Modifier.height(24.dp))
            BotonCerrarSesion(onCerrarSesion)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (editandoDatos && usuario.estaAutenticado) {
        EditarDatosDialog(
            usuario = usuario,
            onDismiss = { editandoDatos = false },
            onGuardar = { nombre, apellidoPaterno, apellidoMaterno, genero, fecha ->
                onGuardarDatos(nombre, apellidoPaterno, apellidoMaterno, genero, fecha) { error ->
                    if (error == null) editandoDatos = false
                    else Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (cambiandoPassword) {
        CambiarPasswordDialog(
            onDismiss = { cambiandoPassword = false },
            onCambiar = onCambiarPassword,
            onCambiada = {
                cambiandoPassword = false
                Toast.makeText(context, "Contraseña actualizada", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun EditarDatosDialog(
    usuario: SesionUsuario,
    onDismiss: () -> Unit,
    onGuardar: (nombre: String, apellidoPaterno: String, apellidoMaterno: String, genero: String, fechaNacimiento: LocalDate?) -> Unit
) {
    val context = LocalContext.current
    val estiloCalendario = estiloCalendarioSegunTema()
    // Mismas opciones que en el registro
    val opcionesGenero = listOf("Femenino", "Masculino", "No binario", "Prefiero no decirlo")
    var nombre by remember { mutableStateOf(usuario.nombrePila.ifBlank { usuario.nombre }) }
    var apellidoPaterno by remember { mutableStateOf(usuario.apellidoPaterno) }
    var apellidoMaterno by remember { mutableStateOf(usuario.apellidoMaterno) }
    var genero by remember { mutableStateOf(usuario.genero) }
    var fecha by remember { mutableStateOf(usuario.fechaNacimiento) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar datos personales") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre(s)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = apellidoPaterno,
                    onValueChange = { apellidoPaterno = it },
                    label = { Text("Apellido paterno") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = apellidoMaterno,
                    onValueChange = { apellidoMaterno = it },
                    label = { Text("Apellido materno (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Género", style = Typography.bodyMedium)
                opcionesGenero.forEach { opcion ->
                    Row(Modifier.fillMaxWidth().clickable { genero = opcion }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = genero == opcion, onClick = { genero = opcion })
                        Text(opcion, style = Typography.bodyMedium)
                    }
                }
                TextButton(onClick = {
                    val base = fecha ?: LocalDate.now().minusYears(18)
                    DatePickerDialog(
                        context,
                        estiloCalendario,
                        { _, year, month, day -> fecha = LocalDate.of(year, month + 1, day) },
                        base.year, base.monthValue - 1, base.dayOfMonth
                    ).apply { datePicker.maxDate = System.currentTimeMillis() }.show()
                }) {
                    Text("Fecha de nacimiento " + (fecha?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: "sin definir"))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(nombre.trim(), apellidoPaterno.trim(), apellidoMaterno.trim(), genero, fecha) }, enabled = nombre.isNotBlank() && apellidoPaterno.isNotBlank()) {
                Text("Guardar", color = PurpleButton)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun CambiarPasswordDialog(
    onDismiss: () -> Unit,
    onCambiar: (actual: String, nueva: String, onResultado: (String?) -> Unit) -> Unit,
    onCambiada: () -> Unit
) {
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cambiar contraseña") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoPassword("Contraseña actual", actual) { actual = it }
                CampoPassword("Nueva contraseña", nueva) { nueva = it }
                CampoPassword("Confirmar nueva contraseña", confirmar) { confirmar = it }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = Typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (nueva != confirmar) {
                        error = "Las contraseñas nuevas no coinciden."
                    } else {
                        onCambiar(actual, nueva) { resultado ->
                            if (resultado == null) onCambiada() else error = resultado
                        }
                    }
                },
                enabled = actual.isNotBlank() && nueva.isNotBlank()
            ) { Text("Guardar", color = PurpleButton) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun CampoPassword(etiqueta: String, valor: String, onCambio: (String) -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun TarjetaDatosPersonales(usuario: SesionUsuario, onEditar: () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.secondary).padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(colorFondoIconoSuave()),contentAlignment = Alignment.Center) {
                Icon(painter = painterResource(R.drawable.ic_id_badge), contentDescription = "Icono Datos Personales", tint = PurpleButton)
            }
            Spacer(Modifier.width(12.dp))
            Text("Datos Personales",style = Typography.bodyLarge, color = MaterialTheme.colorScheme.onSecondary
            )
            Spacer(Modifier.weight(1f))
            Row(Modifier.clickable(enabled = usuario.estaAutenticado, onClick = onEditar), verticalAlignment = Alignment.CenterVertically) {
                Icon(painter = painterResource(R.drawable.ic_edit), contentDescription = "Icono Datos Personales", tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(4.dp))
                Text("Editar", color = MaterialTheme.colorScheme.primary,style = Typography.bodyMedium)
            }
        }

        CampoDatoPersonal("Nombre completo", usuario.nombre.ifBlank { "—" })
        CampoDatoPersonal("Género", usuario.genero.ifBlank { "—" })
        CampoDatoPersonal("Fecha de nacimiento", usuario.fechaNacimiento?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: "—")
        CampoDatoPersonal("Correo electrónico", usuario.correo.ifBlank { "—" },
            true,"El correo electrónico no puede ser modificado por seguridad.")
    }
}

@Composable
fun CampoDatoPersonal(titulo: String, valor: String, esProtegido: Boolean = false, textoAyuda: String? = null) {
    Column(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(titulo,style = Typography.bodyLarge, color = MaterialTheme.colorScheme.onSecondary)
            if (esProtegido) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(4.dp))
                    Text("Protegido", style = Typography.bodySmall, color = MaterialTheme.colorScheme.onSecondary)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 16.dp, vertical = 14.dp),horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text(valor, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (textoAyuda != null) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(6.dp))
                Text(textoAyuda, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun TarjetaSeguridad(
    biometriaActiva: Boolean = false,
    onCambiarBiometria: (Boolean, Cipher?, (String?) -> Unit) -> Unit = { _, _, resultado -> resultado(null) },
    onCambiarPassword: () -> Unit = {}
) {
    val context = LocalContext.current

    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.secondary).padding(24.dp)) {
        Row(Modifier.fillMaxWidth().padding(bottom = 24.dp),verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(colorFondoIconoSuave()), contentAlignment = Alignment.Center) {
                Icon(painter = painterResource(id = R.drawable.ic_shield), contentDescription = "Icono Seguridad",
                    tint = PurpleButton, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text("Seguridad y Acceso", style = Typography.titleLarge, color = MaterialTheme.colorScheme.onSecondary)
        }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.tertiary).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(colorFondoIconoAzul()),contentAlignment = Alignment.Center) {
                Icon(painter = painterResource(id = R.drawable.ic_fingerprint), contentDescription = "Huella", modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Inicio con Biometría (Huella / Face ID)", style = Typography.bodySmall,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
                Text("Permite acceder a la app usando tu sensor biométrico sin escribir la contraseña.",
                    style = Typography.bodySmall, color = MaterialTheme.colorScheme.onSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Switch(checked = biometriaActiva, onCheckedChange = { activar ->
                    when {
                        !activar -> onCambiarBiometria(false, null) {}
                        !huellaFuerteDisponible(context) -> Toast.makeText(context,
                            "Registra una huella en los ajustes del teléfono para usar esta opción.", Toast.LENGTH_LONG).show()
                        else -> {
                            val cipher = runCatching { nuevaCifraBiometrica() }.getOrNull()
                            if (cipher == null) {
                                Toast.makeText(context, "No se pudo preparar el acceso biométrico.", Toast.LENGTH_SHORT).show()
                            } else {
                                pedirHuellaCifrada(
                                    context = context,
                                    cipher = cipher,
                                    paraGuardar = true,
                                    onExito = { authenticatedCipher ->
                                        onCambiarBiometria(true, authenticatedCipher) { error ->
                                            if (error != null) Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    onError = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                                )
                            }
                        }
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.tertiary)
            .clickable(onClick = onCambiarPassword).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(colorFondoIconoSuave()),
                contentAlignment = Alignment.Center) {
                Icon(painter = painterResource(id = R.drawable.ic_key), contentDescription = "Llave",
                    tint = PurpleButton, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Cambio de contraseña de acceso", fontWeight = FontWeight.Bold,
                    style = Typography.bodySmall, color = MaterialTheme.colorScheme.onSecondary)
                Text("Toca para cambiarla", style = Typography.bodySmall, color = MaterialTheme.colorScheme.onSecondary)
            }
        }
    }
}

@Composable
fun TarjetaApariencia(
    temaOscuroActivo: Boolean,
    onCambiarTemaOscuro: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.secondary).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.tertiary), contentAlignment = Alignment.Center) {
            Icon(painter = painterResource(id = R.drawable.ic_tune), contentDescription = null,
                tint = PurpleButton, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Modo oscuro", style = Typography.bodyLarge, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondary)
            Text("Cambia los colores de la aplicación a tonos oscuros.", style = Typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = temaOscuroActivo,
            onCheckedChange = onCambiarTemaOscuro,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
fun BotonCerrarSesion(onNavigateToLogin: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BackgroundRed)
        .clickable {onNavigateToLogin()}.padding(vertical = 16.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(painter = painterResource(id = R.drawable.ic_logout), contentDescription = "Cerrar Sesión",
            tint = RedlogOut, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Text("Cerrar Sesión", style = Typography.labelLarge, color = DarkGray)
    }
}

@Preview
@Composable
fun PreviewPerfil(){
    PerfilScreen(SesionUsuario(usuarioUuid = "u1", nombre = "Alex", correo = "alex@test.com"), {}, {})
}


