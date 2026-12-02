package zamudio.ramon.proyectogestorgastos.model.data.database.relation

import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Usuario
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.GrupoUsuario

data class GrupoCompleto(
    @Embedded val grupo: Grupo,

    @Relation(
        parentColumn = "idPresupuesto",
        entityColumn = "idCategoria"
    )
    val presupuesto: CategoriaPresupuesto?,

    @Relation(
        parentColumn = "idGrupo",
        entityColumn = "idUsuario",
        associateBy = Junction(GrupoUsuario::class)
    )
    val miembros: List<Usuario>,

    @Relation(
        parentColumn = "idGrupo",
        entityColumn = "idGrupo"
    )
    val deudas: List<DeudaGrupo>,

    @Relation(
        parentColumn = "idGrupo",
        entityColumn = "idGrupo"
    )
    val gastos: List<Gasto>
)