package zamudio.ramon.proyectogestorgastos.model.data.remote.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class RegistroRequest(
    val nombre: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String?,
    val correo: String,
    val password: String,
    val fechaNacimiento: String,
    val genero: String
)
