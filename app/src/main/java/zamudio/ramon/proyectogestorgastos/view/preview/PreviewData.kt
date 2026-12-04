package zamudio.ramon.proyectogestorgastos.view.preview

import java.time.LocalDate
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.*
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoPago

val usuarios = listOf(Usuario(id = 1, nombre = "Alex", imgRes = R.drawable.ic_add_person))
val grupo = Grupo(id = 1, nombre = "Viaje", descripcion = "Gastos compartidos", imagen = R.drawable.ic_grupos,
    numMiembros = 1, tipo = "Viaje", totalGasto = 0.0, nombreCreador = "Alex", inviteCode = "PREVIEW")
val grupos = listOf(grupo)
val presupuesto = LimitePresupuesto(id = 1, limite = 5000.0, esGrupal = true)
val tarjetasPagoMock = emptyList<TarjetaPago>()
val gastosMock = listOf(Gasto(nombre = "Comida", categoriaPresupuesto = CategoriaPresupuesto.ALIMENTOS, cantidad = 250.0,
    fecha = LocalDate.now(), imagen = R.drawable.ic_presupuesto, tipoPago = TipoPago.EFECTIVO,
    categoria = CategoriaPresupuesto.ALIMENTOS.name))
