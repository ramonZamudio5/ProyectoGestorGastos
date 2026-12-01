package zamudio.ramon.proyectogestorgastos.model.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.CategoriaPresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.DeudaGrupoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.GastoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.GrupoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.TarjetaPagoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.TipoGrupoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.UsuarioDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.CategoriaPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.GrupoUsuario
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Usuario

import androidx.room.TypeConverters
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.ConfiguracionPresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.mappers.Mappers

@Database(
    entities = [
        CategoriaPresupuesto::class,
        Usuario::class,
        TarjetaPago::class,
        Gasto::class,
        Grupo::class,
        GrupoUsuario::class,
        DeudaGrupo::class,
        TipoGrupo::class,
        ConfiguracionPresupuesto::class
    ],
    version = 5,
    exportSchema = false
)
@TypeConverters(Mappers::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun configuracionPresupuestoDao(): ConfiguracionPresupuestoDao

    abstract fun categoriaPresupuestoDao(): CategoriaPresupuestoDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun tarjetaPagoDao(): TarjetaPagoDao
    abstract fun gastoDao(): GastoDao
    abstract fun grupoDao(): GrupoDao
    abstract fun deudaGrupoDao(): DeudaGrupoDao
    abstract fun tipoGrupoDao(): TipoGrupoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "finanzas_app.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}