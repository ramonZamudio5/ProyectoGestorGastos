package zamudio.ramon.proyectogestorgastos.navigation

import zamudio.ramon.proyectogestorgastos.view.screens.BloqueoHuellaScreen
import androidx.compose.runtime.saveable.rememberSaveable
import android.app.Activity
import zamudio.ramon.proyectogestorgastos.ui.theme.LocalTemaOscuro
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TarjetaPago
import zamudio.ramon.proyectogestorgastos.model.data.local.SessionDataStore
import zamudio.ramon.proyectogestorgastos.model.data.repository.AppRepository
import zamudio.ramon.proyectogestorgastos.model.data.sync.SyncWorkScheduler
import zamudio.ramon.proyectogestorgastos.model.data.database.AppDatabase
import zamudio.ramon.proyectogestorgastos.view.components.Header
import zamudio.ramon.proyectogestorgastos.view.components.NavBar
import zamudio.ramon.proyectogestorgastos.view.components.UnirseGrupoDialog
import zamudio.ramon.proyectogestorgastos.view.components.huellaFuerteDisponible
import zamudio.ramon.proyectogestorgastos.view.screens.AñadirGastoScreen
import zamudio.ramon.proyectogestorgastos.view.screens.CompleteGroupDataScreen
import zamudio.ramon.proyectogestorgastos.view.screens.CreateEditGroupScreen
import zamudio.ramon.proyectogestorgastos.view.screens.GraficosScreen
import zamudio.ramon.proyectogestorgastos.view.screens.GroupCreatedSuccessScreen
import zamudio.ramon.proyectogestorgastos.view.screens.HistorialScreen
import zamudio.ramon.proyectogestorgastos.view.screens.InfoGrupoScreen
import zamudio.ramon.proyectogestorgastos.view.screens.LoginScreen
import zamudio.ramon.proyectogestorgastos.view.screens.MetodosPagoScreen
import zamudio.ramon.proyectogestorgastos.view.screens.PerfilScreen
import zamudio.ramon.proyectogestorgastos.view.screens.RegisterPasswordScreen
import zamudio.ramon.proyectogestorgastos.view.screens.RegisterPerfilScreen
import zamudio.ramon.proyectogestorgastos.view.screens.RegisterScreen
import zamudio.ramon.proyectogestorgastos.view.screens.MyGroupScreen
import zamudio.ramon.proyectogestorgastos.view.screens.PresupuestoScreen
import zamudio.ramon.proyectogestorgastos.view.screens.PrincipalScreen
import zamudio.ramon.proyectogestorgastos.view.screens.RegistrarTarjetaScreen
import zamudio.ramon.proyectogestorgastos.view.screens.RegistroGastoScreen
import zamudio.ramon.proyectogestorgastos.view.screens.SettleGroupAccountsScreen
import zamudio.ramon.proyectogestorgastos.viewmodel.GastosViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.GruposViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.PresupuestosViewModel
import zamudio.ramon.proyectogestorgastos.viewmodel.PrincipalUiState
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
fun Myapp(database: AppDatabase, repositorio: AppRepository, sesion: SessionDataStore) {
    val navController = rememberNavController()
    val appContext = LocalContext.current.applicationContext
    val syncWorkScheduler = remember(appContext) { SyncWorkScheduler(appContext) }
    val biometricHardwareReady = huellaFuerteDisponible(appContext)
    val factory = remember(database, repositorio, sesion, syncWorkScheduler) {
        AppViewModelFactory(appContext, database, repositorio, sesion, syncWorkScheduler)
    }

    val gastosViewModel: GastosViewModel = viewModel(factory = factory)
    val presupuestosViewModel: PresupuestosViewModel = viewModel(factory = factory)
    val gruposViewModel: GruposViewModel = viewModel(factory = factory)
    val perfilViewModel: UsuariosViewModel = viewModel(factory = factory)

    val misGruposUiState by gruposViewModel.misGrupos.collectAsStateWithLifecycle()
    val grupoUiState by gruposViewModel.pantallaGrupo.collectAsStateWithLifecycle()
    val sesionActual by perfilViewModel.sesionActual.collectAsStateWithLifecycle()
    val usuarioUuidActual by perfilViewModel.usuarioUuidActual.collectAsStateWithLifecycle()
    val biometriaActiva by perfilViewModel.biometriaActiva.collectAsStateWithLifecycle()
    val mensajeSyncPerfil by perfilViewModel.mensajeSync.collectAsStateWithLifecycle()
    val mensajeSyncGastos by gastosViewModel.mensajeSync.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var tieneCuentaHuella by remember { mutableStateOf(false) }

    LaunchedEffect(sesionActual.usuarioUuid, biometriaActiva) {
        tieneCuentaHuella = perfilViewModel.obtenerCuentaHuella() != null
    }

    LaunchedEffect(usuarioUuidActual) {
        gastosViewModel.establecerUsuario(usuarioUuidActual)
        presupuestosViewModel.establecerUsuario(usuarioUuidActual)
        gruposViewModel.establecerUsuario(usuarioUuidActual)
        if (usuarioUuidActual.isBlank() && topLevelRoutes.any { navController.currentDestination?.hasRoute(it::class) == true }) {
            navController.navigate(Login) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    var bloqueada by rememberSaveable {
        mutableStateOf(perfilViewModel.sesionActual.value.estaAutenticado && perfilViewModel.biometriaActiva.value)
    }
    if (bloqueada) {
        BloqueoHuellaScreen(
            onDesbloquear = { bloqueada = false },
            onUsarPassword = {
                perfilViewModel.cerrarSesion()
                bloqueada = false
            }
        )
        return
    }

    LaunchedEffect(mensajeSyncPerfil, mensajeSyncGastos) {
        val mensaje = mensajeSyncGastos ?: mensajeSyncPerfil ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(mensaje)
        if (mensajeSyncGastos != null) gastosViewModel.limpiarMensajeSync()
        else perfilViewModel.limpiarMensajeSync()
    }

    val pantallaInicial: Any = remember { if (perfilViewModel.sesionActual.value.estaAutenticado) Inicio else Login }
    val borradorRegistro by perfilViewModel.borrador.collectAsStateWithLifecycle()
    val borradorGrupo by gruposViewModel.borrador.collectAsStateWithLifecycle()
    val tiposGrupo by gruposViewModel.tiposGrupo.collectAsStateWithLifecycle()
    val gastoEditando by gastosViewModel.gastoSeleccionado.collectAsStateWithLifecycle()
    val presupuestoUiState by presupuestosViewModel.pantallaPresupuesto.collectAsStateWithLifecycle()
    val gastosRegistrados by gastosViewModel.gastos.collectAsStateWithLifecycle()
    var tarjetaEditando by remember { mutableStateOf<TarjetaPago?>(null) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val shouldShow = topLevelRoutes.any { route ->
        currentDestination?.hasRoute(route::class) == true
    }

    val darkTheme = LocalTemaOscuro.current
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (shouldShow) {
                NavBar(navController)
            }
        },
        topBar = {
            if (shouldShow) {
                Header(navController, sesionActual.fotoUrl)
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
                    mostrarHuella = tieneCuentaHuella && biometriaActiva && biometricHardwareReady,
                    onPrepararHuella = perfilViewModel::prepararCifradoHuella,
                    onHuellaCorrecta = { cipher ->
                        perfilViewModel.iniciarSesionConHuella(cipher) { error ->
                            errorLogin = error
                            if (error == null) entrarALaApp()
                        }
                    }
                )
            }
            composable<Perfil> {
                PerfilScreen(
                    usuario = sesionActual,
                    onCerrarSesion = {
                        perfilViewModel.cerrarSesion()
                        navController.navigate(Login) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                    navigateToMetodosPago = navigateToMetodosPago,
                    onFotoElegida = { ruta, resultado -> perfilViewModel.cambiarFotoPerfil(ruta, resultado) },
                    onGuardarDatos = { nombre, paterno, materno, genero, fecha, resultado ->
                        perfilViewModel.actualizarDatosPersonales(nombre, paterno, materno, genero, fecha, resultado)
                    },
                    onCambiarPassword = perfilViewModel::cambiarPassword,
                    biometriaActiva = biometriaActiva,
                    onCambiarBiometria = perfilViewModel::cambiarBiometria,
                    onCambiarTemaOscuro = perfilViewModel::cambiarTemaOscuro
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
                val uiState by gastosViewModel.pantallaPrincipal.collectAsStateWithLifecycle()
                PrincipalScreen(
                    uiState = uiState,
                    presupuestoMensual = presupuestoUiState.configuracion.ingresoMensual,
                    onNavigateToRegistroGasto = navigateToRegistroMovimiento,
                    onNavigateToHistorial = navigateToHistorial
                )
            }
            composable<Presupuesto> {
                val uiState by presupuestosViewModel.pantallaPresupuesto.collectAsStateWithLifecycle()
                PresupuestoScreen(
                    uiState = uiState,
                    onGuardarConfiguracion = presupuestosViewModel::guardarConfiguracion,
                    onActualizarLimite = presupuestosViewModel::actualizarLimite
                )
            }
            composable<MetodosPago> {
                val tarjetas by perfilViewModel.tarjetas.collectAsStateWithLifecycle()
                MetodosPagoScreen(
                    tarjetas = tarjetas,
                    onRegistrarTarjeta = {
                        tarjetaEditando = null
                        navController.navigate(RegistrarTarjeta)
                    },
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
                val tarjetas by perfilViewModel.tarjetas.collectAsStateWithLifecycle()
                RegistroGastoScreen(
                    innerPadding = PaddingValues(),
                    tarjetasDisponibles = tarjetas,
                    gastoInicial = null,
                    presupuestoMensual = presupuestoUiState.configuracion.ingresoMensual,
                    gastosRegistrados = gastosRegistrados,
                    onAgregarTarjeta = {
                        tarjetaEditando = null
                        navController.navigate(RegistrarTarjeta)
                    },
                    onGuardar = { gasto, categoria ->
                        gastosViewModel.registrarMovimiento(gasto, categoria)
                        navController.popBackStack()
                    }
                )
            }
            composable<Historial> {
                val uiState by gastosViewModel.pantallaHistorial.collectAsStateWithLifecycle()
                HistorialScreen(
                    innerPadding = PaddingValues(),
                    uiState = uiState,
                    onBusquedaChange = gastosViewModel::actualizarBusquedaHistorial,
                    onFiltroChange = gastosViewModel::actualizarFiltroHistorial,
                    onNavigateToPerfil = navigateToPerfil,
                    onNavigateToGraficos = navigateToGraficos,
                    onEditarGasto = { gasto ->
                        gastosViewModel.seleccionarGasto(gasto)
                        navController.navigate(EditarMovimiento)
                    },
                    onEliminarGasto = gastosViewModel::eliminarGasto
                )
            }
            composable<EditarMovimiento> {
                val tarjetas by perfilViewModel.tarjetas.collectAsStateWithLifecycle()
                gastoEditando?.let { gasto ->
                    RegistroGastoScreen(
                        innerPadding = PaddingValues(),
                        tarjetasDisponibles = tarjetas,
                        gastoInicial = gasto,
                        presupuestoMensual = presupuestoUiState.configuracion.ingresoMensual,
                        gastosRegistrados = gastosRegistrados,
                        onAgregarTarjeta = {
                            tarjetaEditando = null
                            navController.navigate(RegistrarTarjeta)
                        },
                        onGuardar = { gastoEditado, _ ->
                            gastosViewModel.actualizarGasto(gastoEditado)
                            navController.popBackStack()
                        }
                    )
                }
            }
            composable<Graficos> {
                val uiState by gastosViewModel.pantallaGraficos.collectAsStateWithLifecycle()
                GraficosScreen(
                    innerPadding = PaddingValues(),
                    uiState = uiState,
                    onFiltroChange = gastosViewModel::actualizarFiltroGraficos,
                    onNavigateToPerfil = navigateToPerfil,
                    onNavigateToGraficos = navigateToGraficos
                )
            }
            composable<MyGroups> {
                var mostrarUnirse by remember { mutableStateOf(false) }
                var errorUnirse by remember { mutableStateOf<String?>(null) }
                MyGroupScreen(
                    uiState = misGruposUiState,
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
                            if (usuarioUuidActual.isBlank()) {
                                errorUnirse = "Inicia sesión para unirte a un grupo."
                            } else {
                                gruposViewModel.unirseConCodigo(
                                    codigo = codigo,
                                    nombreUsuario = sesionActual.nombre.ifBlank { "Usuario" },
                                    usuarioUuid = usuarioUuidActual,
                                    fotoUsuario = sesionActual.fotoUrl
                                ) { error ->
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
                grupoUiState.detalle?.let { detalle ->
                    InfoGrupoScreen(
                        detalle = detalle,
                        gastos = grupoUiState.gastos,
                        actualizando = gruposViewModel.actualizandoGrupo.collectAsStateWithLifecycle().value,
                        errorActualizacion = gruposViewModel.errorActualizacion.collectAsStateWithLifecycle().value,
                        onActualizar = gruposViewModel::actualizarDetalle,
                        idMiembroActual = grupoUiState.idMiembroActual,
                        usuarioUuidActual = grupoUiState.usuarioUuidActual,
                        deudaPendiente = grupoUiState.deudaPendiente,
                        consumoPorMiembro = grupoUiState.consumoPorMiembro,
                        totalGastado = grupoUiState.totalGastado,
                        ultimoGasto = grupoUiState.ultimoGasto,
                        categoriasDisponibles = grupoUiState.categoriasDisponibles,
                        modifier = Modifier,
                        onAñadirGasto = { navController.navigate(AñadirGasto) },
                        onLiquidarCuentas = { navController.navigate(SettleGroupAccounts) },
                        onEditarGrupo = { nombre, descripcion ->
                            gruposViewModel.actualizarGrupo(detalle.grupo.copy(nombre = nombre, descripcion = descripcion))
                        },
                        onSalirGrupo = {
                            grupoUiState.idMiembroActual?.let { gruposViewModel.eliminarMiembro(it) }
                            navController.popBackStack()
                        },
                        onEliminarGrupo = {
                            gruposViewModel.eliminarGrupo(detalle.grupo)
                            navController.popBackStack()
                        },
                        onActualizarPresupuesto = { nuevoLimite ->
                            gruposViewModel.actualizarPresupuesto(detalle.grupo.id, nuevoLimite)
                        },
                        onAgregarIntegrante = { nombre ->
                            gruposViewModel.agregarMiembroOffline(detalle.grupo.id, nombre)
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
                        gruposViewModel.guardarFotoBorrador(null)
                        navController.popBackStack()
                    }
                )
            }
            composable<CompleteGroupData> {
                CompleteGroupDataScreen(
                    nombreGrupo = borradorGrupo.nombre,
                    tipoGrupo = borradorGrupo.tipo,
                    nombreUsuarioActual = sesionActual.nombre,
                    fotoUsuarioActual = sesionActual.fotoUrl,
                    onCrearGrupo = { presupuesto, descripcion, esOnline, participantesOffline ->
                        if (usuarioUuidActual.isNotBlank()) {
                            gruposViewModel.crearGrupoDesdeBorrador(
                                presupuesto = presupuesto,
                                descripcion = descripcion,
                                creadorUuid = usuarioUuidActual,
                                creadorNombre = sesionActual.nombre.ifBlank { "Usuario" },
                                creadorFoto = sesionActual.fotoUrl,
                                esOnline = esOnline,
                                participantesOffline = participantesOffline
                            ) {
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
                grupoUiState.detalle?.let { grupoCreado ->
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
                grupoUiState.detalle?.let { detalle ->
                    AñadirGastoScreen(
                        nombreGrupo = detalle.grupo.nombre,
                        miembros = detalle.miembros,
                        idMiembroActual = grupoUiState.idMiembroActual,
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
                grupoUiState.detalle?.let { detalle ->
                    SettleGroupAccountsScreen(
                        innerPadding = PaddingValues(),
                        nombreGrupo = detalle.grupo.nombre,
                        miembros = detalle.miembros,
                        deudas = detalle.deudas,
                        idMiembroActual = grupoUiState.idMiembroActual,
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
