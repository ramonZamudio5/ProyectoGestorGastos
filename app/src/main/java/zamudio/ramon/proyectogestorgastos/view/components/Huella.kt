package zamudio.ramon.proyectogestorgastos.view.components

import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.biometric.BiometricManager as AndroidXBiometricManager
import androidx.biometric.BiometricPrompt as AndroidXBiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import zamudio.ramon.proyectogestorgastos.model.data.local.BiometricCredentialCipher
import javax.crypto.Cipher

//Revisa si el telefono puede pedir la huella y si ya tiene una registrada.

@Suppress("DEPRECATION")
fun huellaDisponible(context: Context): Boolean = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ->
        context.getSystemService(BiometricManager::class.java)
            ?.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ->
        context.getSystemService(BiometricManager::class.java)?.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ->
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
    else -> false
}

fun huellaFuerteDisponible(context: Context): Boolean =
    AndroidXBiometricManager.from(context)
        .canAuthenticate(AndroidXBiometricManager.Authenticators.BIOMETRIC_STRONG) ==
        AndroidXBiometricManager.BIOMETRIC_SUCCESS

fun nuevaCifraBiometrica(): Cipher = BiometricCredentialCipher().nuevaCifraParaGuardar()

fun pedirHuellaCifrada(
    context: Context,
    cipher: Cipher,
    paraGuardar: Boolean,
    onExito: (Cipher) -> Unit,
    onError: (String) -> Unit
) {
    val activity = context.fragmentActivity()
    if (activity == null || !huellaFuerteDisponible(context)) {
        onError("No hay biometría fuerte disponible. Puedes iniciar sesión con tu contraseña.")
        return
    }

    val prompt = AndroidXBiometricPrompt(
        activity,
        ContextCompat.getMainExecutor(context),
        object : AndroidXBiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: AndroidXBiometricPrompt.AuthenticationResult) {
                val authenticatedCipher = result.cryptoObject?.cipher
                if (authenticatedCipher == null) {
                    onError("No se pudo completar la verificación. Inicia sesión con tu contraseña.")
                } else {
                    onExito(authenticatedCipher)
                }
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onError("No se pudo verificar la biometría. Puedes iniciar sesión con tu contraseña.")
            }
        }
    )
    val info = AndroidXBiometricPrompt.PromptInfo.Builder()
        .setTitle(if (paraGuardar) "Activar inicio biométrico" else "Iniciar sesión")
        .setSubtitle(if (paraGuardar) "Confirma para proteger tus credenciales" else "Confirma tu identidad")
        .setAllowedAuthenticators(AndroidXBiometricManager.Authenticators.BIOMETRIC_STRONG)
        .setNegativeButtonText("Cancelar")
        .build()

    runCatching {
        prompt.authenticate(info, AndroidXBiometricPrompt.CryptoObject(cipher))
    }.onFailure {
        onError("No se pudo abrir la verificación biométrica. Inicia sesión con tu contraseña.")
    }
}

private tailrec fun Context.fragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.fragmentActivity()
    else -> null
}

//Muestra el diálogo de huella del sistema
fun pedirHuella(context: Context, onExito: () -> Unit, onError: (String) -> Unit) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        onError("Tu teléfono no permite entrar con huella.")
        return
    }
    val executor = context.mainExecutor
    val prompt = BiometricPrompt.Builder(context)
        .setTitle("Entrar a GastoClaro")
        .setSubtitle("Usa tu huella para continuar")
        .setNegativeButton("Cancelar", executor) { _, _ -> onError("Cancelaste la verificación.") }
        .build()
    prompt.authenticate(CancellationSignal(), executor, object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            onExito()
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
            onError(errString?.toString() ?: "No se pudo verificar la huella.")
        }
    })
}
