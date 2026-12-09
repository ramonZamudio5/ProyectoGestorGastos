package zamudio.ramon.proyectogestorgastos.model.data.mappers

import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.GastoDto
import java.time.LocalDate

fun Gasto.toDto(tarjetaPagoUuid: String?) = GastoDto(
    id = uuid,
    nombre = nombre,
    categoriaPresupuesto = categoriaPresupuesto,
    cantidad = cantidad,
    fecha = fecha.toString(),
    tipoPago = tipoPago,
    tarjetaPagoId = tarjetaPagoUuid,
    esIngreso = esIngreso,
    grupoId = null,
    miembroPagadorId = null,
    lugarNombre = lugarNombre,
    latitud = latitud,
    longitud = longitud,
    comprobanteUrl = comprobanteUrl,
    eliminado = eliminado,
    actualizadoEn = updatedAt
)

fun GastoDto.toEntity(
    usuarioUuid: String,
    local: Gasto? = null,
    idTarjetaPago: Int? = null,
    comprobantePath: String? = null
): Gasto {
    val base = local ?: Gasto(
        uuid = id,
        usuarioUuid = usuarioUuid,
        nombre = nombre,
        categoriaPresupuesto = categoriaPresupuesto,
        cantidad = cantidad,
        fecha = LocalDate.parse(fecha),
        tipoPago = tipoPago
    )
    return base.copy(
        nombre = nombre,
        categoriaPresupuesto = categoriaPresupuesto,
        cantidad = cantidad,
        fecha = LocalDate.parse(fecha),
        tipoPago = tipoPago,
        idTarjetaPago = idTarjetaPago,
        comprobantePath = comprobantePath,
        esIngreso = esIngreso,
        lugarNombre = lugarNombre,
        latitud = latitud,
        longitud = longitud,
        comprobanteUrl = comprobanteUrl,
        eliminado = eliminado,
        sincronizado = true,
        updatedAt = actualizadoEn ?: System.currentTimeMillis()
    )
}
