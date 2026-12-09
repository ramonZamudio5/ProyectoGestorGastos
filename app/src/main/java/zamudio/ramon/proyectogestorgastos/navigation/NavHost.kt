package zamudio.ramon.proyectogestorgastos.navigation

import zamudio.ramon.proyectogestorgastos.view.screens.BloqueoHuellaScreen
import androidx.compose.runtime.saveable.rememberSaveable
import zamudio.ramon.proyectogestorgastos.model.data.categoriasGasto
import zamudio.ramon.proyectogestorgastos.model.data.SesionGuardada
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
import zamudio.ramon.proyectogestorgastos.view.screens.GraficosScreen
import zamudio.ramon.proyectogestorgastos.view.screens.HistorialScreen
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import zamudio.ramon.proyectogestorgastos.model.data.database.AppDatabase
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Gasto
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.view.components.Header
import zamudio.ramon.proyectogestorgastos.view.components.NavBar
import zamudio.ramon.proyectogestorgastos.view.components.UnirseGrupoDialog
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
    EditarMovimiento,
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
fun Myapp(repositorio: AppRepository, sesion: SesionGuardada) {
    val navController = rememberNavController()
    // Se usa el repositorio que crea MainActivity (una sola base de datos)
    val factory = remember { AppViewModelFactory(repositorio, sesion) }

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
    val usuarioActual by perfilViewModel.usuarioActual.collectAsStateWithLifecycle()
    val idUsuarioActual by perfilViewModel.idUsuarioActual.collectAsStateWithLifecycle()
    val biometriaActiva by perfilViewModel.biometriaActiva.collectAsStateWithLifecycle()
    val idUsuarioHuella by perfilViewModel.idUsuarioHuella.collectAsStateWithLifecycle()
    // Al iniciar o cerrar sesión, los datos personales cambian al nuevo usuario
    LaunchedEffect(idUsuarioActual) {
        gastosViewModel.establecerUsuario(idUsuarioActual)
        presupuestosViewModel.establecerUsuario(idUsuarioActual)
        // Si la sesión guardada ya no es válida, se regresa al login
        if (idUsuarioActual == null && topLevelRoutes.any { navController.currentDestination?.hasRoute(it::class) == true }) {
            navController.navigate(Login) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
    // Con la huella activa, al abrir la app con sesión se pide la huella antes de mostrar los datos
    var bloqueada by rememberSaveable {
        mutableStateOf(perfilViewModel.idUsuarioActual.value != null && perfilViewModel.biometriaActiva.value)
    }
    if (bloqueada) {
        BloqueoHuellaScreen(
            onDesbloquear = { bloqueada = false },
            onUsarPassword = {
                // Se cierra la sesión para que entre con su correo y contraseña
                perfilViewModel.cerrarSesion()
                bloqueada = false
            }
        )
        return
    }
    // Con sesión guardada se abre directo en Inicio
    val pantallaInicial: Any = remember { if (perfilViewModel.idUsuarioActual.value != null) Inicio else Login }
    val borradorRegistro by perfilViewModel.borrador.collectAsStateWithLifecycle()
    val borradorGrupo by gruposViewModel.borrador.collectAsStateWithLifecycle()
    val tiposGrupo by gruposViewModel.tiposGrupo.collectAsStateWithLifecycle()
    val gastosGrupoActual by gruposViewModel.gastosGrupoActual.collectAsStateWithLifecycle()
    val gastoEditando by gastosViewModel.gastoSeleccionado.collectAsStateWithLifecycle()
    // Tarjeta que se abre en RegistrarTarjeta para editarla (null = tarjeta nueva)
    var tarjetaEditando by remember { mutableStateOf<TarjetaPago?>(null) }
    val categoriasPresupuesto by presupuestosViewModel.categorias.collectAsStateWithLifecycle()
    val configuracionPresupuesto by presupuestosViewModel.configuracion.collectAsStateWithLifecycle()
    // Al registrar un gasto se ofrecen las categorías del presupuesto del usuario
    val nombresCategoriasGasto = categoriasPresupuesto.map { it.nombre }.ifEmpty { categoriasGasto }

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
                Header(navController, usuarioActual?.fotoPath)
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
        // Tras iniciar sesión o registrarse se quitan Login/Registro del historial
        val entrarALaApp = {
            navController.navigate(Inicio) {
                popUpTo<Login> { inclusive = true }
            }
        }

        NavHost(
            navController = navController,
            startDestination = pantallaInicial,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Login> {
                var errorLogin by remember { mutableStateOf<String?>(null) }
                LoginScreen(
                    innerPadding = PaddingValues(),
                    navigateToRegister = navigateToRegister,
                    onIniciarSesion = { correo, password ->
                        perfilViewModel.iniciarSesion(correo, password) { error ->
                            errorLogin = error
                            if (error == null) {
                                entrarALaApp()
                            } else if (perfilViewModel.perfilPendiente.value) {
                                navigateToRegisterPerfil()
                            }
                        }
                    },
                    error = errorLogin,
                    mostrarHuella = idUsuarioHuella != null,
                    onHuellaCorrecta = {
                        perfilViewModel.iniciarSesionConHuella { error ->
                            errorLogin = error
                            if (error == null) entrarALaApp()
                        }
                    }
                )
            }
            composable<Perfil> {
                PerfilScreen(
                    usuario = usuarioActual,
                    onCerrarSesion = {
                        perfilViewModel.cerrarSesion()
                        // Se limpia todo el historial para que "atrás" no regrese a la app
                        navController.navigate(Login) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                    navigateToMetodosPago = navigateToMetodosPago,
                    onFotoElegida = perfilViewModel::cambiarFotoPerfil,
                    onGuardarDatos = perfilViewModel::actualizarDatosPersonales,
                    onCambiarPassword = perfilViewModel::cambiarPassword,
                    biometriaActiva = biometriaActiva,
                    onCambiarBiometria = perfilViewModel::cambiarBiometria
                )
            }
            composable<Register> {
                RegisterScreen(
                    innerPadding = PaddingValues(),
                    navigateToLogin = { navController.popBackStack() },
                    onContinuar = { nombre, primerApellido, segundoApellido ->
                        perfilViewModel.guardarDatosPersonales(nombre, primerApellido, segundoApellido)
                        navigateToRegisterPerfil()
                    },
                    nombreInicial = borradorRegistro.nombre,
                    primerApellidoInicial = borradorRegistro.primerApellido,
                    segundoApellidoInicial = borradorRegistro.segundoApellido
                )
            }
            composable<RegisterPerfil> {
                var errorContacto by remember { mutableStateOf<String?>(null) }
                RegisterPerfilScreen(
                    innerPadding = PaddingValues(),
                    navigateToRegister = { navController.popBackStack() },
                    onContinuar = { correo, fecha, genero ->
                        perfilViewModel.guardarDatosContacto(correo, fecha, genero) { error ->
                            errorContacto = error
                            if (error == null) navigateToRegisterPassword()
                        }
                    },
                    correoInicial = borradorRegistro.correo,
                    fechaInicial = borradorRegistro.fechaNacimiento,
                    generoInicial = borradorRegistro.genero,
                    errorExterno = errorContacto
                )
            }
            composable<RegisterPassword> {
                var errorRegistro by remember { mutableStateOf<String?>(null) }
                RegisterPasswordScreen(
                    innerPadding = PaddingValues(),
                    navigateToRegisterPerfil = { navController.popBackStack() },
                    onCrearCuenta = { password ->
                        if (perfilViewModel.perfilPendiente.value) {
                            perfilViewModel.completarPerfilPendiente { error ->
                                errorRegistro = error
                                if (error == null) entrarALaApp()
                            }
                        } else {
                            perfilViewModel.registrarUsuario(password) { error ->
                                errorRegistro = error
                                if (error == null) {
                                    navController.navigate(Login) {
                                        popUpTo(navController.graph.id) { inclusive = true }
                                    }
                                }
                            }
                        }
                    },
                    errorExterno = errorRegistro
                )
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
                    innerPadding = PaddingValues(),
                    categorias = categoriasPresupuesto,
                    configuracion = configuracionPresupuesto,
                    onGuardarConfiguracion = presupuestosViewModel::guardarConfiguracion,
                    onActualizarLimite = presupuestosViewModel::actualizarLimite,
                    onCrearCategoria = presupuestosViewModel::crearCategoria,
                    onEliminarCategoria = presupuestosViewModel::eliminarCategoria
                )
            }
            composable<MetodosPago> {
                MetodosPagoScreen(
                    onRegistrarTarjeta = {
                        tarjetaEditando = null
                        navController.navigate(RegistrarTarjeta)
                    },
                    tarjetas = tarjetasPago,
                    onEditarTarjeta = { tarjeta ->
                        tarjetaEditando = tarjeta
                        navController.navigate(RegistrarTarjeta)
                    },
                    onEliminarTarjeta = perfilViewModel::eliminarTarjeta
                )
            }
            composable<RegistrarTarjeta> {
                RegistrarTarjetaScreen(
                    innerPadding = PaddingValues(),
                    tarjetaInicial = tarjetaEditando,
                    onGuardar = { tarjeta ->
                        if (tarjetaEditando != null) perfilViewModel.actualizarTarjeta(tarjeta)
                        else perfilViewModel.guardarTarjeta(tarjeta)
                        tarjetaEditando = null
                        navController.popBackStack()
                    },
                    onCancelar = {
                        tarjetaEditando = null
                        navController.popBackStack()
                    },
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
                    categoriasDeGasto = nombresCategoriasGasto,
                    onGuardar = { gasto, categoria ->
                        gastosViewModel.registrarMovimiento(gasto, categoria)
                        navController.popBackStack()
                    }
                )
            }
            composable<Historial> {
                HistorialScreen(
                    innerPadding, gastos, navigateToPerfil, navigateToGraficos,
                    onEditarGasto = { gasto ->
                        gastosViewModel.seleccionarGasto(gasto)
                        navController.navigate(EditarMovimiento)
                    },
                    onEliminarGasto = gastosViewModel::eliminarGasto
                )
            }
            composable<EditarMovimiento> {
                gastoEditando?.let { gasto ->
                    RegistroGastoScreen(
                        innerPadding = PaddingValues(),
                        tarjetasDisponibles = tarjetasPago,
                        categoriasDeGasto = nombresCategoriasGasto,
                        gastoInicial = gasto,
                        onGuardar = { gastoEditado, _ ->
                            gastosViewModel.actualizarGasto(gastoEditado)
                            navController.popBackStack()
                        }
                    )
                }
            }
            composable<Graficos> {
                GraficosScreen(innerPadding, gastos, navigateToPerfil, navigateToGraficos, categoriasPresupuesto)
            }
            composable<MyGroups> {
                var mostrarUnirse by remember { mutableStateOf(false) }
                var errorUnirse by remember { mutableStateOf<String?>(null) }
                // Solo los grupos de los que el usuario con sesión es miembro
                val misGrupos = gruposCompletos.filter { grupo ->
                    grupo.miembros.any { it.id == usuarioActual?.id }
                }
                val deudasDeMisGrupos = misGrupos.flatMap { it.deudas }
                MyGroupScreen(
                    grupos = misGrupos.map { it.grupo },
                    totalTeDeben = deudasDeMisGrupos.filter { it.idAcreedor == usuarioActual?.id }.sumOf { it.monto },
                    totalDebes = deudasDeMisGrupos.filter { it.idUsuario == usuarioActual?.id }.sumOf { it.monto },
                    // Por grupo: lo que me deben menos lo que debo
                    saldosPorGrupo = misGrupos.associate { g ->
                        g.grupo.id to (g.deudas.filter { it.idAcreedor == usuarioActual?.id }.sumOf { it.monto } -
                            g.deudas.filter { it.idUsuario == usuarioActual?.id }.sumOf { it.monto })
                    },
                    miembrosPorGrupo = misGrupos.associate { g -> g.grupo.id to g.miembros },
                    ultimoGastoPorGrupo = misGrupos.mapNotNull { g ->
                        g.gastos.maxWithOrNull(compareBy<Gasto>({ it.fecha }, { it.id }))?.let { g.grupo.id to it.nombre }
                    }.toMap(),
                    idUsuarioActual = usuarioActual?.id,
                    onCreateGroupClick = {
                        navController.navigate(CreateEditGroup)
                    },
                    onJoinGroupClick = {
                        errorUnirse = null
                        mostrarUnirse = true
                    },
                    onNavigateToDetail = { idGrupoSeleccionado ->
                        gruposViewModel.seleccionarGrupo(idGrupoSeleccionado)
                        navController.navigate(InfoGrupo)
                    }
                )
                if (mostrarUnirse) {
                    UnirseGrupoDialog(
                        error = errorUnirse,
                        onUnirse = { codigo ->
                            val idUsuario = usuarioActual?.id
                            if (idUsuario == null) {
                                errorUnirse = "Inicia sesión para unirte a un grupo."
                            } else {
                                gruposViewModel.unirseConCodigo(codigo, idUsuario) { error ->
                                    errorUnirse = error
                                    if (error == null) {
                                        mostrarUnirse = false
                                        navController.navigate(InfoGrupo)
                                    }
                                }
                            }
                        },
                        onDismiss = { mostrarUnirse = false }
                    )
                }
            }
            composable<InfoGrupo> {
                grupoDetalleActual?.let { detalle ->
                    InfoGrupoScreen(
                        detalle = detalle,
                        gastos = gastosGrupoActual,
                        idUsuarioActual = usuarioActual?.id,
                        modifier = Modifier,
                        onAñadirGasto = { navController.navigate(AñadirGasto) },
                        onLiquidarCuentas = { navController.navigate(SettleGroupAccounts) },
                        onEditarGrupo = { nombre, descripcion ->
                            gruposViewModel.actualizarGrupo(detalle.grupo.copy(nombre = nombre, descripcion = descripcion))
                        },
                        onSalirGrupo = {
                            usuarioActual?.id?.let { gruposViewModel.eliminarMiembro(detalle.grupo.id, it) }
                            navController.popBackStack()
                        },
                        onEliminarGrupo = {
                            gruposViewModel.eliminarGrupo(detalle.grupo)
                            navController.popBackStack()
                        },
                        onActualizarPresupuesto = { nuevoLimite ->
                            detalle.presupuesto?.let { presupuestosViewModel.actualizarLimite(it, nuevoLimite) }
                        }
                    )
                }
            }
            composable<CreateEditGroup> {
                CreateEditGroupScreen(
                    tipos = tiposGrupo,
                    nombreInicial = borradorGrupo.nombre,
                    tipoInicial = borradorGrupo.tipo,
                    fotoInicial = borradorGrupo.fotoPath,
                    onFotoElegida = gruposViewModel::guardarFotoBorrador,
                    onNavigateNext = { nombre, tipo ->
                        gruposViewModel.guardarNombreYTipo(nombre, tipo)
                        navController.navigate(CompleteGroupData)
                    },
                    onCancel = {
                        gruposViewModel.guardarFotoBorrador(null)// esto borra la foto si se cancela
                        navController.popBackStack()
                    }
                )
            }
            composable<CompleteGroupData> {
                CompleteGroupDataScreen(
                    nombreGrupo = borradorGrupo.nombre,
                    tipoGrupo = borradorGrupo.tipo,
                    onCrearGrupo = { presupuesto, descripcion ->
                        val creador = usuarioActual
                        if (creador != null) {
                            gruposViewModel.crearGrupoDesdeBorrador(presupuesto, descripcion, creador) {
                                navController.navigate(GroupCreatedSuccess) {
                                    popUpTo<CreateEditGroup> {
                                        inclusive = true
                                    }
                                }
                            }
                        }
                    },
                    onEditGroupClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable<GroupCreatedSuccess> {
                // crearGrupoDesdeBorrador deja seleccionado el grupo recién creado
                grupoDetalleActual?.let { grupoCreado ->
                    GroupCreatedSuccessScreen(
                        group = grupoCreado.grupo,
                        miembros = grupoCreado.miembros,
                        onClose = {
                            navController.popBackStack()
                        },
                        onNavigateToDashboard = {
                            navController.navigate(InfoGrupo) {
                                popUpTo<GroupCreatedSuccess> { inclusive = true }
                            }
                        }
                    )
                }
            }
            composable<AñadirGasto> {
                grupoDetalleActual?.let { detalle ->
                    AñadirGastoScreen(
                        nombreGrupo = detalle.grupo.nombre,
                        miembros = detalle.miembros,
                        categoriasPresupuesto = categoriasPresupuesto,
                        idUsuarioActual = usuarioActual?.id,
                        onAñadirGasto = { gasto, idPagador ->
                            gruposViewModel.registrarGastoDeGrupo(
                                gasto = gasto,
                                idGrupo = detalle.grupo.id,
                                idPagador = idPagador,
                                idsMiembros = detalle.miembros.map { it.id }
                            )
                            navController.popBackStack()
                        },
                        onCancelar = { navController.popBackStack() }
                    )
                }
            }
            composable<SettleGroupAccounts> {
                grupoDetalleActual?.let { detalle ->
                    SettleGroupAccountsScreen(
                        innerPadding = PaddingValues(),
                        nombreGrupo = detalle.grupo.nombre,
                        miembros = detalle.miembros,
                        deudas = detalle.deudas,
                        idUsuarioActual = usuarioActual?.id,
                        onConfirmarLiquidacion = { idQuienSalda, idQuienRecibe, monto, metodo, comprobantePath ->
                            gruposViewModel.liquidarDeuda(detalle.grupo.id, idQuienSalda, idQuienRecibe, monto, metodo, comprobantePath)
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}