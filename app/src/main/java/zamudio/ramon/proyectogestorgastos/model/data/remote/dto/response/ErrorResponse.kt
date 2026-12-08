package zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(
    val mensaje: String? = null
)
