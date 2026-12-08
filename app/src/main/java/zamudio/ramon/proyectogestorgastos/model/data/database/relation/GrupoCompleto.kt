package zamudio.ramon.proyectogestorgastos.model.data.database.relation

import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import androidx.room.Embedded
import androidx.room.Relation
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Liquidacion
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo

data class GrupoCompleto(
    @Embedded
    val grupo: Grupo,

    //relacion 1 a n a miembrosgrupo
    @Relation(
        parentColumn = "idGrupo",
        entityColumn = "idGrupo"
    )
    val miembros: List<MiembroGrupo>,

    @Relation(
        parentColumn = "idGrupo",
        entityColumn = "idGrupo"
    )
    val gastos: List<Gasto>,

    @Relation(
        parentColumn = "idGrupo",
        entityColumn = "idGrupo"
    )
    val deudas: List<DeudaGrupo>,

    // para mostrar el historial de pagos
    @Relation(
        parentColumn = "idGrupo",
        entityColumn = "idGrupo"
    )
    val liquidaciones: List<Liquidacion>
)