package zamudio.ramon.proyectogestorgastos.navigation

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import zamudio.ramon.proyectogestorgastos.model.data.gastosMock
import zamudio.ramon.proyectogestorgastos.view.screens.GraficosScreen
import zamudio.ramon.proyectogestorgastos.view.screens.HistorialScreen
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import zamudio.ramon.proyectogestorgastos.model.data.database.AppDatabase
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.grupo
import zamudio.ramon.proyectogestorgastos.model.data.tarjetasPagoMock
import zamudio.ramon.proyectogestorgastos.model.data.usuarios
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.view.components.Header
import zamudio.ramon.proyectogestorgastos.view.components.NavBar
import zamudio.ramon.proyectogestorgastos.view.screens.AñadirGastoScreen
import zamudio.ramon.proyectogestorgastos.view.screens.CompleteGroupDataScreen
import zamudio.ramon.proyectogestorgastos.view.screens.CreateEditGroupScreen
import zamudio.ramon.proyectogestorgastos.view.screens.GroupCreatedSuccessScreen
import zamudio.ramon.proyectogestorgastos.view.screens.InfoGrupoScreen
import zamudio.ramon.proyectogestorgastos.view.screens.LoginScreen
import zamudio.ramon.proyectogestorgastos.view.screens.PerfilScreen
import zamudio.ramon.proyectogestorgastos.view.screens.PrincipalScreen
import zamudio.ramon.proyectogestorgastos.view.screens.RegisterPasswordScreen
import zamudio.ramon.proyectogestorgastos.view.screens.RegisterPerfilScreen
import zamudio.ramon.proyectogestorgastos.view.screens.RegisterScreen
import zamudio.ramon.proyectogestorgastos.view.screens.PresupuestoScreen
import zamudio.ramon.proyectogestorgastos.view.screens.MetodosPagoScreen
import zamudio.ramon.proyectogestorgastos.view.screens.MyGroupScreen
import zamudio.ramon.proyectogestorgastos.view.screens.RegistrarTarjetaScreen
import zamudio.ramon.proyectogestorgastos.view.screens.RegistroGastoScreen
import zamudio.ramon.proyectogestorgastos.view.screens.SettleGroupAccountsScreen
import zamudio.ramon.proyectogestorgastos.viewmodel.GastosViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.GruposViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.PresupuestosViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.UsuariosViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.factory.AppViewModelFactory

val topLevelRoutes = setOf(
    Inicio,
    Presupuesto,
    RegistrarMovimiento,
    Graficos,
    Perfil,
    Historial,
    MetodosPago,
    RegistrarTarjeta,
    MyGroups,
    CreateEditGroup,
    CompleteGroupData,
    GroupCreatedSuccess,
    AñadirGasto,
    SettleGroupAccounts,
    InfoGrupo
)

@Composable
fun Myapp(repositorio: AppRepository) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val repository = remember {
        val db = AppDatabase.getInstance(context)
        AppRepository(
            categoriaDao = db.categoriaPresupuestoDao(),
            usuarioDao = db.usuarioDao(),
            tarjetaPagoDao = db.tarjetaPagoDao(),
            gastoDao = db.gastoDao(),
            grupoDao = db.grupoDao(),
            deudaGrupoDao = db.deudaGrupoDao(),
            tipoGrupoDao = db.tipoGrupoDao()
        )
    }
    val factory = remember { AppViewModelFactory(repository) }

    val gastosViewModel: GastosViewModel = viewModel(factory = factory)
    val presupuestosViewModel: PresupuestosViewModel = viewModel(factory = factory)
    val gruposViewModel: GruposViewModel = viewModel(factory = factory)
    val perfilViewModel: UsuariosViewModel = viewModel(factory = factory)

    val gastos by gastosViewModel.gastos.collectAsStateWithLifecycle()
    val totalIngresos by gastosViewModel.totalIngresos.collectAsStateWithLifecycle()
    val tarjetasPago by perfilViewModel.tarjetas.collectAsStateWithLifecycle()
    val usuarios by perfilViewModel.usuarios.collectAsStateWithLifecycle()
    val gruposCompletos by gruposViewModel.gruposCompletos.collectAsStateWithLifecycle()
    val grupoDetalleActual by gruposViewModel.grupoDetalleActual.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val shouldShow = topLevelRoutes.any { route ->
        currentDestination?.hasRoute(route::class) == true
    }

    val darkTheme = isSystemInDarkTheme()
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = shouldShow || !darkTheme
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (shouldShow) {
                NavBar(navController)
            }
        },
        topBar = {
            if (shouldShow) {
                Header(navController)
            }
        }
    ) { innerPadding ->

        val navigateToPerfil = { navController.navigate(route = Perfil) }
        val navigateToLogin = { navController.navigate(route = Login) }
        val navigateToRegister = { navController.navigate(route = Register) }
        val navigateToRegisterPerfil = { navController.navigate(route = RegisterPerfil) }
        val navigateToRegisterPassword = { navController.navigate(route = RegisterPassword) }
        val navigateToHistorial = { navController.navigate(route = Historial) }
        val navigateToPrincipal = { navController.navigate(route = Inicio) }
        val navigateToMetodosPago = { navController.navigate(route = MetodosPago) }
        val navigateToRegistroMovimiento = { navController.navigate(route = RegistrarMovimiento) }
        val navigateToPresupuesto = { navController.navigate(route = Presupuesto) }
        val navigateToGraficos = { navController.navigate(route = Graficos) }

        NavHost(
            navController = navController,
            startDestination = Login,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Login> {
                LoginScreen(PaddingValues(), navigateToRegister, navigateToPrincipal)
            }
            composable<Perfil> {
                PerfilScreen(
                    onNavigateToLogin = navigateToLogin,
                    navigateToMetodosPago = navigateToMetodosPago
                )
            }
            composable<Register> {
                RegisterScreen(PaddingValues(), navigateToLogin, navigateToRegisterPerfil)
            }
            composable<RegisterPerfil> {
                RegisterPerfilScreen(PaddingValues(), navigateToRegister, navigateToRegisterPassword)
            }
            composable<RegisterPassword> {
                RegisterPasswordScreen(PaddingValues(), navigateToRegisterPerfil, navigateToPrincipal)
            }
            composable<Inicio> {
                PrincipalScreen(
                    gastos = gastos,
                    totalIngresos = totalIngresos,
                    onNavigateToRegistroGasto = navigateToRegistroMovimiento,
                    onNavigateToHistorial = navigateToHistorial
                )
            }
            composable<Presupuesto> {
                PresupuestoScreen(
                    innerPadding = PaddingValues()
                )
            }
            composable<MetodosPago> {
                MetodosPagoScreen(
                    onRegistrarTarjeta = { navController.navigate(RegistrarTarjeta) },
                    tarjetas = tarjetasPago
                )
            }
            composable<RegistrarTarjeta> {
                RegistrarTarjetaScreen(
                    innerPadding = PaddingValues(),
                    onGuardar = { nuevaTarjeta ->
                        perfilViewModel.guardarTarjeta(nuevaTarjeta)
                        navController.popBackStack()
                    },
                    onCancelar = { navController.popBackStack() },
                    onNavigateToPerfil = navigateToPerfil,
                    onNavigateToPrincipal = navigateToPrincipal,
                    onNavigateToPresupuesto = navigateToPresupuesto,
                    onNavigateToRegistroGasto = navigateToRegistroMovimiento
                )
            }
            composable<RegistrarMovimiento> {
                RegistroGastoScreen(
                    innerPadding = PaddingValues(),
                    onNavigateToPerfil = navigateToPerfil,
                    onNavigateToPrincipal = navigateToPrincipal,
                    onNavigateToPresupuesto = navigateToPresupuesto,
                    tarjetasDisponibles = tarjetasPago,
                    onGuardar = { gasto ->
                        gastosViewModel.registrarGasto(gasto)
                        navController.popBackStack()
                    }
                )
            }
            composable<Historial> {
                HistorialScreen(innerPadding, gastos, navigateToPerfil, navigateToGraficos)
            }
            composable<Graficos> {
                GraficosScreen(innerPadding, gastos, navigateToPerfil, navigateToGraficos)
            }
            composable<MyGroups> {
                MyGroupScreen(
                    grupos = gruposCompletos.map { it.grupo },
                    onCreateGroupClick = {
                        navController.navigate(CreateEditGroup)
                    },
                    onNavigateToDetail = { idGrupoSeleccionado ->
                        gruposViewModel.seleccionarGrupo(idGrupoSeleccionado)
                        navController.navigate(InfoGrupo)
                    }
                )
            }
            composable<InfoGrupo> {
                grupoDetalleActual?.let { detalle ->
                    InfoGrupoScreen(
                        grupo = detalle.grupo,
                        modifier = Modifier,
                        onAñadirGasto = { navController.navigate(AñadirGasto) },
                        onLiquidarCuentas = { navController.navigate(SettleGroupAccounts) }
                    )
                }
            }
            composable<CreateEditGroup> {
                CreateEditGroupScreen(
                    onNavigateNext = {
                        navController.navigate(CompleteGroupData)
                    },
                    onCancel = {
                        navController.popBackStack()
                    }
                )
            }
            composable<CompleteGroupData> {
                CompleteGroupDataScreen(
                    onNavigateNext = {
                        navController.navigate(GroupCreatedSuccess) {
                            popUpTo<CreateEditGroup> {
                                inclusive = true
                            }
                        }
                    },
                    onEditGroupClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable<GroupCreatedSuccess> {
                val ultimoGrupoCreado = gruposCompletos.lastOrNull()
                if (ultimoGrupoCreado != null) {
                    GroupCreatedSuccessScreen(
                        group = ultimoGrupoCreado.grupo,
                        miembros = ultimoGrupoCreado.miembros,
                        onClose = {
                            navController.popBackStack()
                        }
                    )
                }
            }
            composable<AñadirGasto> {
                AñadirGastoScreen(usuarios,
                    onAñadirGasto = { navController.popBackStack() },
                    onCancelar = { navController.popBackStack() }
                )
            }
            composable<SettleGroupAccounts> {
                SettleGroupAccountsScreen(
                    innerPadding = PaddingValues(),
                    onConfirmarLiquidacion = { _, _, _, _ -> navController.popBackStack() }
                )
            }
        }
    }
}