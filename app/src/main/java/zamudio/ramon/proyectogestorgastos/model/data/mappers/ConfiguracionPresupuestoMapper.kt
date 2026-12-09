package zamudio.ramon.proyectogestorgastos.model.data.mappers

import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.ConfiguracionDto

fun ConfiguracionPresupuesto.toDto() = ConfiguracionDto(
    ingresoMensual = ingresoMensual,
    gastosFijos = gastosFijos,
    alertaActiva = alertaActiva,
    porcentajeAlerta = if (porcentajeAlerta < 1) 80 else porcentajeAlerta.coerceIn(1, 100),
    modoCantidadFija = modoCantidadFija,
    actualizadoEn = updatedAt
)

fun ConfiguracionDto.toEntity(usuarioUuid: String) = ConfiguracionPresupuesto(
    usuarioUuid = usuarioUuid,
    ingresoMensual = ingresoMensual,
    gastosFijos = gastosFijos,
    alertaActiva = alertaActiva,
    porcentajeAlerta = porcentajeAlerta,
    modoCantidadFija = modoCantidadFija,
    sincronizado = true,
    updatedAt = actualizadoEn ?: System.currentTimeMillis()
)
