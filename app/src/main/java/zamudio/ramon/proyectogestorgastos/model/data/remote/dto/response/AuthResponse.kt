package zamudio.ramon.proyectogestorgastos.model.data.remote.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(
    val token: String,
    val usuarioId: String,
    val nombre: String,
    val correo: String,
    val fotoUrl: String? = null,
    val nombrePila: String? = null,
    val apellidoPaterno: String? = null,
    val apellidoMaterno: String? = null
)
