package zamudio.ramon.proyectogestorgastos.model.data.database.entity

enum class TipoPago(val etiqueta: String) {
    EFECTIVO("Efectivo"),
    DÉBITO("Tarjeta de débito"),
    CRÉDITO("Tarjeta de crédito");

    companion object {
        fun desdeEtiqueta(etiqueta: String): TipoPago? =
            entries.firstOrNull { it.etiqueta == etiqueta }
    }
}
