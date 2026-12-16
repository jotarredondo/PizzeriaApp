package cl.duoc.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.ui.screens.ListadoPedidosScreen
import cl.duoc.pizzeriaapp.ui.components.IndicadorProgreso
import cl.duoc.pizzeriaapp.ui.components.MenuPizzeria
import cl.duoc.pizzeriaapp.ui.screens.InicioScreen
import cl.duoc.pizzeriaapp.ui.screens.ProductoScreen
import cl.duoc.pizzeriaapp.ui.screens.RegistroScreen
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import cl.duoc.pizzeriaapp.ui.screens.LoginScreen
import cl.duoc.pizzeriaapp.ui.screens.RegistroAdministradorScreen
import cl.duoc.pizzeriaapp.ui.screens.RecuperarContrasenaScreen
import cl.duoc.pizzeriaapp.ui.screens.GestionClientesScreen
import cl.duoc.pizzeriaapp.ui.screens.GestionPedidosScreen
import cl.duoc.pizzeriaapp.ui.screens.ConsultaPedidoClienteScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PizzeriaAppTheme {

                // EFT Semana 9: autenticación.
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory
                )

                val estadoAuth by authViewModel.estado.observeAsState(
                    AuthUiState()
                )

                var recuperandoContrasena by rememberSaveable {
                    mutableStateOf(false)
                }

                var consultaClienteAbierta by rememberSaveable {
                    mutableStateOf(false)
                }

                val registroViewModel: RegistroViewModel = viewModel(
                    factory = RegistroViewModel.Factory
                )

                // Los enlaces externos solo se procesan
                // después de iniciar sesión.
                LaunchedEffect(estadoAuth.autenticado) {
                    if (estadoAuth.autenticado) {
                        abrirPedidoDesdeEnlace(intent)
                    }
                }


// EFT: consulta pública de pedidos.
// No permite ingresar a la administración.
                if (!estadoAuth.autenticado && consultaClienteAbierta) {

                    ConsultaPedidoClienteScreen(
                        onConsultar =
                            registroViewModel::consultarPedidoCliente,
                        onVolver = {
                            consultaClienteAbierta = false
                        }
                    )

                    return@PizzeriaAppTheme
                }


                // Bloquear la interfaz principal
                // mientras no exista una sesión autenticada.
                if (!estadoAuth.autenticado) {

                    when {

                        // Primera ejecución o código recién generado.
                        !estadoAuth.cuentaCreada ||
                                (estadoAuth.codigoRecuperacion != null &&
                                        !recuperandoContrasena) -> {

                            RegistroAdministradorScreen(
                                cargando = estadoAuth.cargando,
                                error = estadoAuth.error,
                                codigoRecuperacion =
                                    estadoAuth.codigoRecuperacion,
                                onRegistrar =
                                    authViewModel::registrarAdministrador,
                                onCodigoGuardado = {
                                    authViewModel
                                        .consumirCodigoRecuperacion()
                                }
                            )
                        }

                        // Recuperación de contraseña.
                        recuperandoContrasena -> {

                            RecuperarContrasenaScreen(
                                cargando = estadoAuth.cargando,
                                error = estadoAuth.error,
                                codigoRecuperacion =
                                    estadoAuth.codigoRecuperacion,
                                onRecuperar =
                                    authViewModel::recuperarContrasena,
                                onCodigoGuardado = {
                                    authViewModel
                                        .consumirCodigoRecuperacion()

                                    recuperandoContrasena = false
                                },
                                onVolver = {
                                    authViewModel.limpiarError()
                                    recuperandoContrasena = false
                                }
                            )
                        }

                        // Cuenta existente: mostrar Login.
                        else -> {


                            LoginScreen(
                                onIngresar =
                                    authViewModel::iniciarSesion,
                                onRecuperar = {
                                    authViewModel.limpiarError()
                                    recuperandoContrasena = true
                                },
                                onConsultarPedido = {
                                    consultaClienteAbierta = true
                                },
                                error = estadoAuth.error,
                                cargando = estadoAuth.cargando
                            )
                        }
                    }

                    // No mostrar PizzeriaApp hasta autenticarse.
                    return@PizzeriaAppTheme
                }



                val cargando by registroViewModel.cargando.observeAsState(false)

                val mensajeCarga by registroViewModel.mensajeCarga.observeAsState(
                    "Procesando..."
                )

                val consultaViewModel: ConsultaViewModel = viewModel(
                    factory = ConsultaViewModel.Factory
                )

                val mainViewModel: MainViewModel = viewModel(
                    factory = MainViewModel.Factory
                )

                val cargandoResumen by mainViewModel.cargando.observeAsState(false)


                var seccionActual by rememberSaveable {
                    mutableStateOf("Inicio")
                }

                var contenidoVisible by remember {
                    mutableStateOf(false)
                }

                val scope = rememberCoroutineScope()

                val navegarA: (String) -> Unit = { destino ->

                    if (destino == "Cerrar sesión") {

                        authViewModel.cerrarSesion()
                        recuperandoContrasena = false
                        seccionActual = "Inicio"
                        contenidoVisible = true

                    } else if (destino == "Seguimiento") {

                        val intent = Intent(
                            this@MainActivity,
                            SeguimientoActivity::class.java
                        )

                        startActivity(intent)

                    } else if (
                        destino != seccionActual &&
                        contenidoVisible
                    ) {

                        contenidoVisible = false

                        scope.launch {
                            delay(350)
                            seccionActual = destino
                            contenidoVisible = true
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    contenidoVisible = true
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        MenuPizzeria(
                            seccionActual = seccionActual,
                            onSeleccionar = navegarA
                        )
                    }
                ) { innerPadding ->

                    AnimatedVisibility(
                        visible = contenidoVisible,
                        enter = fadeIn(
                            animationSpec = tween(durationMillis = 500)
                        ),
                        exit = fadeOut(
                            animationSpec = tween(durationMillis = 300)
                        ),
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        PantallaPizzeria(
                            registroViewModel = registroViewModel,
                            mainViewModel = mainViewModel,
                            consultaViewModel = consultaViewModel,
                            seccionActual = seccionActual,
                            onNavegar = navegarA
                        )
                    }
                }

                if (cargando || cargandoResumen) {
                    IndicadorProgreso(
                        mensaje = if (cargandoResumen) {
                            "Generando resumen..."
                        } else {
                            mensajeCarga
                        }
                    )
                }
            }
        }
    }


    private fun abrirPedidoDesdeEnlace(enlace: Intent?) {

        if (enlace?.action != Intent.ACTION_VIEW) return

        val uri = enlace.data ?: return

        if (uri.scheme != "pizzeriaapp" ||
            uri.host != "pedido"
        ) return

        // Validar que exista exactamente un segmento numérico.
        val idPedido = uri.pathSegments
            .singleOrNull()
            ?.toIntOrNull()
            ?: return

        if (idPedido <= 0) return

        // Navegar mediante Intent explícito a Seguimiento.
        val intentSeguimiento = Intent(
            this,
            SeguimientoActivity::class.java
        ).apply {
            putExtra("pedido_enlace_id", idPedido)
        }

        startActivity(intentSeguimiento)
    }



    @Composable
    fun PantallaPizzeria(
        registroViewModel: RegistroViewModel,
        mainViewModel: MainViewModel,
        consultaViewModel: ConsultaViewModel,
        seccionActual: String,
        onNavegar: (String) -> Unit,
        modifier: Modifier = Modifier
    ) {
        val resumen by registroViewModel.resumen.observeAsState()
        val error by registroViewModel.error.observeAsState()

        val pedidos by registroViewModel.pedidos.observeAsState(
            emptyList()
        )

        val versionClientes by
        registroViewModel.versionClientes.observeAsState(0)

        val clientes = remember(versionClientes) {
            registroViewModel.clientes.value.orEmpty()
        }

        val cargandoRegistro by registroViewModel.cargando.observeAsState(
            false
        )

        val resumenInicio by mainViewModel.resumen.observeAsState()

        val errorInicio by mainViewModel.error.observeAsState()


        val productos by consultaViewModel.productos.observeAsState(
            emptyList()
        )

        val cargandoProductos by consultaViewModel.cargando.observeAsState(
            false
        )

        val errorConsulta by consultaViewModel.error.observeAsState()

        LaunchedEffect(seccionActual) {
            when (seccionActual) {

                "Inicio" -> {
                    mainViewModel.actualizarResumen()
                }

                "Productos" -> {
                    consultaViewModel.cargarProductos()
                }

                "Pedidos" -> {
                    registroViewModel.cargarPedidos()
                }

                "Seguimiento" -> {
                    registroViewModel.cargarPedidos()
                }

                "Clientes" -> {
                    registroViewModel.cargarClientes()
                }
            }
        }

        val pedidoDemo = consultaViewModel.pedidoDemo

        if (seccionActual == "Seguimiento") {

            ListadoPedidosScreen(
                pedidos = pedidos,
                cargando = cargandoRegistro,
                error = error,
                onActualizar = registroViewModel::avanzarEstadoPedido,
                onCancelar = registroViewModel::cancelarPedido,
                onAsignarRepartidor = registroViewModel::asignarRepartidor,
                modifier = modifier
            )

        } else if (seccionActual == "Clientes") {

            GestionClientesScreen(
                clientes = clientes,
                versionClientes = versionClientes,
                cargando = cargandoRegistro,
                error = error,
                onRegistrarCliente =
                    registroViewModel::registrarCliente,
                onActualizarCliente =
                    registroViewModel::actualizarCliente,
                onEliminarCliente =
                    registroViewModel::eliminarCliente
            )


        } else if (seccionActual == "Pedidos") {

            GestionPedidosScreen(
                pedidos = pedidos,
                cargando = cargandoRegistro,
                error = error,
                onCrearPedido =
                    registroViewModel::crearPedidoPersonalizado,
                onActualizarPedido =
                    registroViewModel::actualizarPedido,
                onEliminarPedido =
                    registroViewModel::eliminarPedido
            )
        } else {

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (seccionActual) {

                    "Inicio" -> {
                        InicioScreen(
                            resumen = resumenInicio,
                            error = errorInicio,
                            onActualizarResumen = {
                                mainViewModel.cargarResumen()
                            },
                            onNavegar = onNavegar
                        )
                    }

                    "Pedidos" -> {
                        RegistroScreen(
                            seccionActual = seccionActual,
                            resumen = resumen,
                            error = error,
                            onRegistrarCliente =
                                registroViewModel::registrarCliente,
                            onRegistrarPedido =
                                registroViewModel::registrarPedido
                        )
                    }

                    "Productos" -> {
                        ProductoScreen(
                            productos = productos,
                            cargando = cargandoProductos,
                            error = errorConsulta,
                            pedidoDemo = pedidoDemo
                        )
                    }
                }
            }
        }
    }
}

