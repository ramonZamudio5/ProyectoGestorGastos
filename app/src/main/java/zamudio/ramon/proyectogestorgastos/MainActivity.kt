package zamudio.ramon.proyectogestorgastos

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import zamudio.ramon.proyectogestorgastos.model.data.database.AppDatabase
import zamudio.ramon.proyectogestorgastos.model.data.local.SessionDataStore
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.navigation.Myapp
import zamudio.ramon.proyectogestorgastos.ui.theme.ProyectoGestorGastosTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = AppRepository(
            limitePresupuestoDao = database.limitePresupuestoDao(),
            tarjetaPagoDao = database.tarjetaPagoDao(),
            gastoDao = database.gastoDao(),
            grupoDao = database.grupoDao(),
            deudaGrupoDao = database.deudaGrupoDao(),
            configuracionDao = database.configuracionPresupuestoDao(),
            liquidacionDao = database.liquidacionDao()
        )

        val sesion = SessionDataStore(applicationContext)

        setContent {
            val temaOscuroElegido by sesion.temaOscuroElegidoFlow.collectAsState(initial = null)
            ProyectoGestorGastosTheme(darkTheme = temaOscuroElegido ?: isSystemInDarkTheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Myapp(database = database, repositorio = repository, sesion = sesion)
                }
            }
        }
    }
}
