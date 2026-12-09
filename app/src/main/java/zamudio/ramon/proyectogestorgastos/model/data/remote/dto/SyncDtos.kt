package zamudio.ramon.proyectogestorgastos.model.data.remote.dto

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoPago

@Serializable
data class GastoDto(
    val id: String,
    val nombre: String,
    val categoriaPresupuesto: CategoriaPresupuesto,
    val cantidad: Double,
    val fecha: String,
    val tipoPago: TipoPago,
    val tarjetaPagoId: String? = null,
    val esIngreso: Boolean = false,
    val grupoId: String? = null,
    val miembroPagadorId: String? = null,
    val lugarNombre: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val comprobanteUrl: String? = null,
    val eliminado: Boolean = false,
    val actualizadoEn: Long? = null
)

@Serializable
data class DeudaDto(
    val id: String,
    val gastoId: String,
    val miembroDeudorId: String,
    val miembroAcreedorId: String,
    val monto: Double,
    val saldada: Boolean = false,
    val eliminado: Boolean = false,
    val actualizadoEn: Long? = null
)

@Serializable
data class LiquidacionDto(
    val id: String,
    val miembroDeudorId: String,
    val miembroAcreedorId: String,
    val monto: Double,
    val metodoPago: String,
    val fecha: String,
    val comprobanteUrl: String? = null,
    val eliminado: Boolean = false,
    val actualizadoEn: Long? = null
)

@Serializable
data class TarjetaDto(
    val id: String,
    val banco: String,
    val alias: String,
    val titular: String? = null,
    val ultimosCuatroDigitos: String,
    val eliminado: Boolean = false,
    val actualizadoEn: Long? = null
)

@Serializable
data class LimiteDto(
    val id: String,
    val categoria: CategoriaPresupuesto,
    val limite: Double,
    val eliminado: Boolean = false,
    val actualizadoEn: Long? = null
)

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class ConfiguracionDto(
    val ingresoMensual: Double,
    val gastosFijos: Double,
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    val alertaActiva: Boolean = true,
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    val porcentajeAlerta: Int = 80,
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    val modoCantidadFija: Boolean = true,
    val actualizadoEn: Long? = null
)
