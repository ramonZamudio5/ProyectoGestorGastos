package zamudio.ramon.proyectogestorgastos.view.preview

import java.time.LocalDate
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.LimitePresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Usuario
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.enums.TipoPago

val usuarios = listOf(Usuario(id = 1, nombre = "Alex", imgRes = R.drawable.ic_add_person))

val grupo = Grupo(
    id = 1,
    creadorUsuarioUuid = "preview-user",
    nombre = "Viaje",
    descripcion = "Gastos compartidos",
    tipoGrupo = TipoGrupo.AMIGOS,
    inviteCode = "VIAJE"
)

val grupos = listOf(grupo)

val presupuesto = LimitePresupuesto(
    id = 1,
    usuarioUuid = "preview-user",
    categoria = CategoriaPresupuesto.ALIMENTOS,
    limite = 5000.0
)

val tarjetasPagoMock = emptyList<TarjetaPago>()

val gastosMock = listOf(
    Gasto(
        usuarioUuid = "preview-user",
        nombre = "Comida",
        categoriaPresupuesto = CategoriaPresupuesto.ALIMENTOS,
        cantidad = 250.0,
        fecha = LocalDate.now(),
        tipoPago = TipoPago.EFECTIVO
    )
)
