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
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.UsuarioDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.LimitePresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.LimitePresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.DeudaGrupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.GrupoUsuario
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Usuario

import androidx.room.TypeConverters
import zamudio.ramon.proyectogestorgastos.model.data.database.dao.ConfiguracionPresupuestoDao
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.ConfiguracionPresupuesto
import zamudio.ramon.proyectogestorgastos.model.data.mappers.Mappers
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRACION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Usuarios ADD COLUMN fotoPath TEXT")
        db.execSQL("ALTER TABLE Grupos ADD COLUMN fotoPath TEXT")
        db.execSQL("ALTER TABLE Gastos ADD COLUMN comprobantePath TEXT")
    }
}

// Versión 7 guarda la categoría de cada gasto
val MIGRACION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Gastos ADD COLUMN categoria TEXT")
    }
}

// Versión 8 agrega la tabla de liquidaciones de los grupos
val MIGRACION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `Liquidaciones` (" +
                "`idLiquidacion` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`idGrupo` INTEGER NOT NULL, " +
                "`idDeudor` INTEGER NOT NULL, " +
                "`idAcreedor` INTEGER NOT NULL, " +
                "`monto` REAL NOT NULL, " +
                "`metodo` TEXT NOT NULL, " +
                "`fecha` INTEGER NOT NULL, " +
                "`comprobantePath` TEXT, " +
                "FOREIGN KEY(`idGrupo`) REFERENCES `Grupos`(`idGrupo`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                "FOREIGN KEY(`idDeudor`) REFERENCES `Usuarios`(`idUsuario`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                "FOREIGN KEY(`idAcreedor`) REFERENCES `Usuarios`(`idUsuario`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Liquidaciones_idGrupo` ON `Liquidaciones` (`idGrupo`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Liquidaciones_idDeudor` ON `Liquidaciones` (`idDeudor`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Liquidaciones_idAcreedor` ON `Liquidaciones` (`idAcreedor`)")
    }
}

@Database(
    entities = [
        LimitePresupuesto::class,
        Usuario::class,
        TarjetaPago::class,
        Gasto::class,
        Grupo::class,
        GrupoUsuario::class,
        DeudaGrupo::class,
        ConfiguracionPresupuesto::class,
        Liquidacion::class
    ],
    version = 10,
    exportSchema = false
)
@TypeConverters(Mappers::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun configuracionPresupuestoDao(): ConfiguracionPresupuestoDao
    abstract fun limitePresupuestoDao(): LimitePresupuestoDao

    abstract fun usuarioDao(): UsuarioDao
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
                    .addMigrations(MIGRACION_5_6, MIGRACION_6_7, MIGRACION_7_8, MIGRACION_8_9, MIGRACION_9_10)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

val MIGRACION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Grupos ADD COLUMN tipoGrupo TEXT NOT NULL DEFAULT 'OTRO'")
        db.execSQL(
            "UPDATE Grupos SET tipoGrupo = CASE " +
                "WHEN tipo LIKE '%Amigos%' OR tipo LIKE '%Viajes%' THEN 'AMIGOS' " +
                "WHEN tipo LIKE '%Pareja%' THEN 'PAREJA' " +
                "WHEN tipo LIKE '%Hogar%' OR tipo LIKE '%Familia%' THEN 'HOGAR' " +
                "WHEN tipo LIKE '%Roomies%' OR tipo LIKE '%piso%' THEN 'ROOMIES' " +
                "WHEN tipo LIKE '%Proyecto%' OR tipo LIKE '%Trabajo%' THEN 'PROYECTO' " +
                "ELSE 'OTRO' END"
        )
    }
}

val MIGRACION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TEMP TABLE _LimitesGrupo AS SELECT G.idGrupo, C.idCategoria, C.limite FROM Grupos G INNER JOIN Categorias C ON C.idCategoria = G.idPresupuesto")
        db.execSQL("CREATE TEMP TABLE _LimitesUsuario AS SELECT idUsuario, CASE lower(nombre) WHEN 'alimentos' THEN 'ALIMENTOS' WHEN 'servicios' THEN 'SERVICIOS' WHEN 'hogar y servicios' THEN 'SERVICIOS' WHEN 'transporte' THEN 'TRANSPORTE' WHEN 'ocio' THEN 'OCIO' WHEN 'ocio y salidas' THEN 'OCIO' WHEN 'salud' THEN 'SALUD' ELSE 'OTROS' END AS categoriaKey, MIN(idCategoria) AS idCategoria, MAX(limite) AS limite FROM Categorias WHERE esGrupal = 0 AND idUsuario IS NOT NULL GROUP BY idUsuario, categoriaKey")
        db.execSQL("DROP TABLE Categorias")
        db.execSQL("CREATE TABLE IF NOT EXISTS Categorias (idCategoria INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, idUsuario INTEGER, categoriaKey TEXT, limite REAL NOT NULL, esGrupal INTEGER NOT NULL, FOREIGN KEY(idUsuario) REFERENCES Usuarios(idUsuario) ON UPDATE NO ACTION ON DELETE CASCADE)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_Categorias_idUsuario ON Categorias (idUsuario)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_Categorias_idUsuario_categoriaKey ON Categorias (idUsuario, categoriaKey)")
        db.execSQL("INSERT INTO Categorias (idCategoria, idUsuario, categoriaKey, limite, esGrupal) SELECT idCategoria, idUsuario, categoriaKey, limite, 0 FROM _LimitesUsuario")
        db.execSQL("INSERT INTO Categorias (idCategoria, idUsuario, categoriaKey, limite, esGrupal) SELECT idCategoria, NULL, NULL, limite, 1 FROM _LimitesGrupo")
        db.execSQL("UPDATE Grupos SET idPresupuesto = (SELECT idCategoria FROM _LimitesGrupo WHERE _LimitesGrupo.idGrupo = Grupos.idGrupo) WHERE idGrupo IN (SELECT idGrupo FROM _LimitesGrupo)")
        db.execSQL("DROP TABLE _LimitesGrupo")
        db.execSQL("DROP TABLE _LimitesUsuario")
    }
}
