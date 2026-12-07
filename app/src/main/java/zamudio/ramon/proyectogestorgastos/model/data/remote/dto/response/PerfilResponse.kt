package zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class PerfilResponse(
    val id: String,
    val nombre: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String? = null,
    val correo: String,
    val fechaNacimiento: String,
    val genero: String,
    val fotoUrl: String? = null
)
