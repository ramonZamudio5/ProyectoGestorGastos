package zamudio.ramon.proyectogestorgastos.model.data

import java.security.MessageDigest

/**
 * Convierte la contraseña en un hash SHA-256 para no guardarla en texto plano.
 * Se usa el correo como "sal" para que dos usuarios con la misma contraseña
 * no tengan el mismo hash.
 */
fun hashPassword(password: String, correo: String): String {
    val entrada = "${correo.trim().lowercase()}:$password"
    val bytes = MessageDigest.getInstance("SHA-256").digest(entrada.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
}

/** Revisa los mismos requisitos que muestra PasswordRequirementsCard. */
fun erroresPassword(password: String): List<String> = buildList {
    if (password.length < 8) add("mínimo 8 caracteres")
    if (password.none { it.isDigit() }) add("al menos 1 número")
    if (password.none { it.isUpperCase() }) add("una mayúscula")
    if (password.all { it.isLetterOrDigit() }) add("un símbolo especial")
}
