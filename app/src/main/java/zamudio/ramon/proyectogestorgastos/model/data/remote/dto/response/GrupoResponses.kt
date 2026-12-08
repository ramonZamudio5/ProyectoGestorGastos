package zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response

import kotlinx.serialization.Serializable
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.DeudaDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.GastoDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.LiquidacionDto

@Serializable
data class GrupoResponse(
    val id: String,
    val usuarioCreadorId: String,
    val nombre: String,
    val descripcion: String? = null,
    val tipo: TipoGrupo,
    val codigoInvitacion: String? = null,
    val presupuestoGrupo: Double? = null,
    val fotoUrl: String? = null,
    val eliminado: Boolean = false,
    val actualizadoEn: Long? = null
)

@Serializable
data class MiembroResponse(
    val id: String,
    val usuarioId: String? = null,
    val nombreMostrar: String,
    val eliminado: Boolean = false
)

@Serializable
data class GrupoDetalleResponse(
    val grupo: GrupoResponse,
    val miembros: List<MiembroResponse> = emptyList(),
    val gastos: List<GastoDto> = emptyList(),
    val deudas: List<DeudaDto> = emptyList(),
    val liquidaciones: List<LiquidacionDto> = emptyList()
)
