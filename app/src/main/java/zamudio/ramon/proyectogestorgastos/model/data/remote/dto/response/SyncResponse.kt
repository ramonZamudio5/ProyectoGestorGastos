package zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response

import kotlinx.serialization.Serializable
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.ConfiguracionDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.GastoDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.LimiteDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.TarjetaDto

@Serializable
data class SyncResponse(
    val gastos: List<GastoDto> = emptyList(),
    val tarjetas: List<TarjetaDto> = emptyList(),
    val limites: List<LimiteDto> = emptyList(),
    val configuracion: ConfiguracionDto? = null,
    val servidorEn: Long = 0L
)
