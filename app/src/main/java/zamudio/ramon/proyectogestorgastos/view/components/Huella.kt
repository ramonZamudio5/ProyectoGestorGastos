package zamudio.ramon.proyectogestorgastos.view.components

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal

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
