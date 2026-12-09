package zamudio.ramon.proyectogestorgastos.model.data.mappers

import zamudio.ramon.proyectogestorgastos.model.data.database.entity.LimitePresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.LimiteDto

fun LimitePresupuesto.toDto() = LimiteDto(
    id = uuid,
    categoria = categoria,
    limite = limite,
    eliminado = eliminado,
    actualizadoEn = updatedAt
)

fun LimiteDto.toEntity(usuarioUuid: String, local: LimitePresupuesto? = null): LimitePresupuesto {
    val base = local ?: LimitePresupuesto(
        uuid = id,
        usuarioUuid = usuarioUuid,
        categoria = categoria,
        limite = limite
    )
    return base.copy(
        categoria = categoria,
        limite = limite,
        eliminado = eliminado,
        sincronizado = true,
        updatedAt = actualizadoEn ?: System.currentTimeMillis()
    )
}
