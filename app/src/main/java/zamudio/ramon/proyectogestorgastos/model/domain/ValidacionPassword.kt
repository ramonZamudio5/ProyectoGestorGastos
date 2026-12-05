package zamudio.ramon.proyectogestorgastos.model.domain


/** Revisa los mismos requisitos que muestra PasswordRequirementsCard. */
fun erroresPassword(password: String): List<String> = buildList {
    if (password.length < 8) add("mínimo 8 caracteres")
    if (password.none { it.isDigit() }) add("al menos 1 número")
    if (password.none { it.isUpperCase() }) add("una mayúscula")
    if (password.all { it.isLetterOrDigit() }) add("un símbolo especial")
}
