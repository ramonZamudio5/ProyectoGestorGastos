package zamudio.ramon.proyectogestorgastos.model.data.database

import zamudio.ramon.proyectogestorgastos.model.data.database.dao.LiquidacionDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Liquidacion
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.DeudaGrupoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.GastoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.GrupoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.TarjetaPagoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.LimitePresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.LimitePresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago

import androidx.room.TypeConverters
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.ConfiguracionPresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.mappers.Mappers
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.MiembroGrupo

@Database(
    entities = [
        ConfiguracionPresupuesto::class,
        LimitePresupuesto::class,
        TarjetaPago::class,
        Gasto::class,
        Grupo::class,
        MiembroGrupo::class,
        DeudaGrupo::class,
        Liquidacion::class
    ],
    version = 11,
    exportSchema = false
)
@TypeConverters(Mappers::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun configuracionPresupuestoDao(): ConfiguracionPresupuestoDao
    abstract fun limitePresupuestoDao(): LimitePresupuestoDao
    abstract fun tarjetaPagoDao(): TarjetaPagoDao
    abstract fun gastoDao(): GastoDao
    abstract fun grupoDao(): GrupoDao
    abstract fun deudaGrupoDao(): DeudaGrupoDao
    abstract fun liquidacionDao(): LiquidacionDao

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
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}