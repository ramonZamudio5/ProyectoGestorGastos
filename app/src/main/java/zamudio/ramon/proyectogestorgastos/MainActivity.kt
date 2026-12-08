package zamudio.ramon.proyectogestorgastos

import zamudio.ramon.proyectogestorgastos.model.data.SesionGuardada
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.model.data.database.AppDatabase
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.navigation.Myapp
import zamudio.ramon.proyectogestorgastos.ui.theme.ProyectoGestorGastosTheme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = AppRepository(
            categoriaDao = database.categoriaPresupuestoDao(),
            usuarioDao = database.usuarioDao(),
            tarjetaPagoDao = database.tarjetaPagoDao(),
            gastoDao = database.gastoDao(),
            grupoDao = database.grupoDao(),
            deudaGrupoDao = database.deudaGrupoDao(),
            tipoGrupoDao = database.tipoGrupoDao(),
            configuracionDao = database.configuracionPresupuestoDao(),
            liquidacionDao = database.liquidacionDao()
        )

        val sesion = SesionGuardada(applicationContext)

        // Tipos de grupo, categorías del presupuesto y configuración por defecto
        lifecycleScope.launch {
            repository.sembrarDatosIniciales()
        }

        setContent {
            ProyectoGestorGastosTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Myapp(repositorio = repository, sesion = sesion)
                }
            }
        }
    }
}