package zamudio.ramon.proyectogestorgastos.model.data

import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Usuario
import kotlin.math.roundToLong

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

fun repartirDeuda(grupo: Grupo): List<DeudaGrupo> {
    if (grupo.numMiembros <= 0) return emptyList()

    val totalCentavos = (grupo.totalGasto * 100).roundToLong().coerceAtLeast(0)
    val centavosBase = totalCentavos / grupo.numMiembros
    val centavosRestantes = (totalCentavos % grupo.numMiembros).toInt()

    return usuarios.take(grupo.numMiembros).mapIndexed { index, usuario ->
        val centavos = centavosBase + if (index < centavosRestantes) 1 else 0
        DeudaGrupo(idGrupo = grupo.id, idUsuario = usuario.id, monto = centavos / 100.0)
    }
}

fun pagarDeuda(pago: Double, usuarioActual: Usuario, grupo: Grupo): List<DeudaGrupo> {
    val deudas = repartirDeuda(grupo)
    val pagoCentavos = (pago * 100).roundToLong().coerceAtLeast(0)
    val deudaUsuario = deudas.firstOrNull { it.idUsuario == usuarioActual.id } ?: return deudas
    val deudaCentavos = (deudaUsuario.monto * 100).roundToLong().coerceAtLeast(0)
    val nuevoSaldo = (deudaCentavos - pagoCentavos.coerceAtMost(deudaCentavos)) / 100.0

    return deudas.map { deuda ->
        if (deuda.idUsuario == usuarioActual.id) deuda.copy(monto = nuevoSaldo) else deuda
    }
}

fun getMiembros(): List<String> {
    return listOf("Saul Apodaca", "Camila Zubia", "Ramon Zamudio", "Adel Mendez")
}
