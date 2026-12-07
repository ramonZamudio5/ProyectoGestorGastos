package zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class ActualizarPerfilRequest(
    val nombre: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String? = null,
    val fechaNacimiento: String,
    val genero: String,
    val fotoUrl: String? = null
)

@Serializable
data class CambiarPasswordRequest(
    val actual: String,
    val nueva: String
)
