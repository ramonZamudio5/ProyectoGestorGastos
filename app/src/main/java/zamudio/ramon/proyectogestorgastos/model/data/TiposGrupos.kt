package zamudio.ramon.proyectogestorgastos.model.data

import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TipoGrupo

val tiposDisponibles = listOf(
    TipoGrupo(
        "amigos",
        "Amigos / Viajes",
        "Vacaciones y escapadas",
        R.drawable.ic_flight,
        0xFF7E57C2L
    ),
    TipoGrupo(
        "pareja",
        "Pareja / Cuentas compartidas",
        "Metas y gastos mutuos",
        R.drawable.ic_heart,
        0xFFBA68C8L
    ),
    TipoGrupo(
        "hogar",
        "Hogar / Familia",
        "Servicios, despensa y renta",
        R.drawable.ic_home,
        0xFFFFB300L
    ),
    TipoGrupo(
        "roomies",
        "Roomies / Compañeros de piso",
        "Alquiler y servicios comunes",
        R.drawable.ic_meeting_room,
        0xFF5C6BC0L
    ),
    TipoGrupo(
        "proyecto",
        "Proyecto / Trabajo",
        "Eventos y viáticos de equipo",
        R.drawable.ic_work,
        0xFF42A5F5L
    ),
    TipoGrupo(
        "otro",
        "Otro / Personalizado",
        "Reglas y categorías libres",
        R.drawable.ic_tune,
        0xFF78909CL
    )
)
