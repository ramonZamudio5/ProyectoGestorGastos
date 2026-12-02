package zamudio.ramon.proyectogestorgastos.model.data

import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo

val presupuesto = CategoriaPresupuesto(
    id = 1,
    nombre = "vacaciones",
    descripcion = "ahorro para vacaciones",
    icono = R.drawable.ic_car,
    limite = 30000.0,
    gastado = 15000.0,
    colorHex = 0xFF7E57C2L,
    colorClaroHex = 0xFFEDE7F6L
)

val grupo: Grupo
    get() = Grupo(1, "Viajes", "ahorro para vacaciones", R.drawable.ic_car, 3, "Amigos", 15000.00, "Saul Apodaca", "ASDFG", 1)

val grupos = listOf(
    Grupo(1, "Viajes", "ahorro para vacaciones", R.drawable.ic_car, 3, "Amigos", 15000.00, "Saul", "ASDFG", 1),
    Grupo(2, "Comida", "uber eat y restaurantes", R.drawable.ic_car, 4, "Alimento", 17000.00, "SaulApodaca", "ASDFG", 1)
)
