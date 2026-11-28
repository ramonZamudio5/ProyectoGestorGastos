package zamudio.ramon.proyectogestorgastos.model.data.database.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "GrupoUsuarioCrossRef",
    primaryKeys = ["idGrupo", "idUsuario"],
    indices = [Index(value = ["idUsuario"])]
)
data class GrupoUsuario(
    val idGrupo: Int,
    val idUsuario: Int
)