package zamudio.ramon.proyectogestorgastos.model.data.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago

//evitamos hacer consultas separadas y con este traemos lo traemos de golpe
data class GastoDetalle(
    @Embedded
    val gasto: Gasto,

    @Relation(
        parentColumn = "idTarjetaPago",
        entityColumn = "idTarjeta"
    )
    val tarjeta: TarjetaPago?,

    @Relation(
        parentColumn = "idGrupo",
        entityColumn = "idGrupo"
    )
    val grupo: Grupo?,

    @Relation(
        parentColumn = "idMiembroPagador",
        entityColumn = "idMiembro"
    )
    val pagador: MiembroGrupo?
)