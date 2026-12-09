package zamudio.ramon.proyectogestorgastos.model.data.mappers

import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoTarjeta
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.TarjetaDto

fun TarjetaPago.toDto() = TarjetaDto(
    id = uuid,
    banco = banco,
    alias = alias,
    titular = titular.ifBlank { null },
    ultimosCuatroDigitos = ultimosCuatroDigitos,
    eliminado = eliminado,
    actualizadoEn = updatedAt
)

fun TarjetaDto.toEntity(usuarioUuid: String, local: TarjetaPago? = null): TarjetaPago {
    val base = local ?: TarjetaPago(
        uuid = id,
        usuarioUuid = usuarioUuid,
        banco = banco,
        alias = alias,
        tipoTarjeta = TipoTarjeta.entries.first(),
        titular = titular.orEmpty(),
        ultimosCuatroDigitos = ultimosCuatroDigitos
    )
    return base.copy(
        banco = banco,
        alias = alias,
        titular = titular.orEmpty(),
        ultimosCuatroDigitos = ultimosCuatroDigitos,
        eliminado = eliminado,
        sincronizado = true,
        updatedAt = actualizadoEn ?: System.currentTimeMillis()
    )
}
