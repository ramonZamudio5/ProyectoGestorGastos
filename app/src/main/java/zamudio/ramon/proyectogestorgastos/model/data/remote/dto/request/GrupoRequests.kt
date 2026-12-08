package zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request

import kotlinx.serialization.Serializable
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.MetodoPagoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.DeudaDto
import zamudio.ramon.proyectogestorgastos.model.data.remote.dto.GastoDto

@Serializable
data class CrearGrupoRequest(
    val id: String,
    val nombre: String,
    val descripcion: String? = null,
    val tipo: TipoGrupo,
    val presupuestoGrupo: Double? = null,
    val fotoUrl: String? = null
)

@Serializable
data class UnirseGrupoRequest(
    val codigo: String
)

@Serializable
data class ActualizarGrupoRequest(
    val nombre: String,
    val descripcion: String? = null,
    val tipo: TipoGrupo,
    val presupuestoGrupo: Double? = null,
    val fotoUrl: String? = null
)

@Serializable
data class AgregarMiembroRequest(
    val id: String,
    val nombreMostrar: String
)

@Serializable
data class RegistrarLiquidacionRequest(
    val id: String,
    val miembroDeudorId: String,
    val miembroAcreedorId: String,
    val monto: Double,
    val metodoPago: MetodoPagoGrupo,
    val fecha: String,
    val comprobanteUrl: String? = null
)

@Serializable
data class GastoGrupoRequest(
    val gasto: GastoDto,
    val deudas: List<DeudaDto>
)
