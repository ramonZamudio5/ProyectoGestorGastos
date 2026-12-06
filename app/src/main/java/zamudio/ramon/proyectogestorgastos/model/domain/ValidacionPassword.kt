package zamudio.ramon.proyectogestorgastos.model.domain

enum class RequisitoPassword(
    val etiqueta: String,
    val descripcionFaltante: String,
    val cumpleCon: (String) -> Boolean
) {
    LONGITUD_MINIMA("Mín. 8 caracteres", "mínimo 8 caracteres", { it.length >= 8 }),
    NUMERO("Al menos 1 número", "al menos 1 número", { password -> password.any { it.isDigit() } }),
    MAYUSCULA("Una mayúscula", "una mayúscula", { password -> password.any { it.isUpperCase() } }),
    SIMBOLO("Símbolo especial", "un símbolo especial", { password -> password.any { !it.isLetterOrDigit() } })
}

/** Revisa los mismos requisitos que muestra PasswordRequirementsCard. */
fun erroresPassword(password: String): List<String> =
    RequisitoPassword.entries.filterNot { it.cumpleCon(password) }.map { it.descripcionFaltante }
