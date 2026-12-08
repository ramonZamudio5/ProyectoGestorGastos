package zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums

enum class TipoPago(val etiqueta: String) {
    EFECTIVO("Efectivo"),
    TARJETA("Tarjeta");

    companion object {
        fun desdeEtiqueta(etiqueta: String): TipoPago? =
            entries.firstOrNull { it.etiqueta == etiqueta }
    }
}