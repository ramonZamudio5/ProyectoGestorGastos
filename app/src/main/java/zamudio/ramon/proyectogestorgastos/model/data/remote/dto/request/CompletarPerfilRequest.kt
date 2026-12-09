package zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class CompletarPerfilRequest(
    val nombre: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String?,
    val fechaNacimiento: String,
    val genero: String
)
