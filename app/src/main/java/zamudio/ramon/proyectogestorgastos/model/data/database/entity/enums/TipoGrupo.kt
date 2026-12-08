package zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums

import androidx.compose.ui.graphics.Color
import zamudio.ramon.proyectogestorgastos.R

enum class TipoGrupo(val title: String,
                     val subtitle: String,
                     val iconRes: Int,
                     val color: Color
){
    AMIGOS("Amigos / Viajes",
        "Vacaciones y escapadas",
        R.drawable.ic_flight,
        Color(0xFF7E57C2L)
    ),

    PAREJA("Pareja / Cuentas compartidas",
    "Metas y gastos mutuos",
    R.drawable.ic_heart,
        Color(0xFFBA68C8L)
    ),

    HOGAR("Hogar / Familia",
        "Servicios, despensa y renta",
        R.drawable.ic_home,
        Color(0xFFFFB300L)
    ),

    ROOMIES("Roomies / Compañeros de piso",
        "Alquiler y servicios comunes",
        R.drawable.ic_meeting_room,
        Color(0xFF5C6BC0L)
    ),

    PROYECTO("Proyecto / Trabajo",
        "Eventos y viáticos de equipo",
        R.drawable.ic_work,
        Color(0xFF42A5F5L)
    ),

    OTRO(
    "Otro / Personalizado",
    "Reglas y categorías libres",
    R.drawable.ic_tune,
        Color(0xFF78909CL)
    );

    val id: String get() = name.lowercase()
    val colorHex: Long get() = color.value.toLong()
}