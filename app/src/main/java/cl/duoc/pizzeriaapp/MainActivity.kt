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

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        abrirPedidoDesdeEnlace(intent)

        setContent {
            PizzeriaAppTheme {
                val registroViewModel: RegistroViewModel = viewModel(
                    factory = RegistroViewModel.Factory
                )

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

                    if (destino == "Seguimiento") {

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
                "Seguimiento" -> {
                    registroViewModel.cargarPedidos()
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
                modifier = modifier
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

                    "Clientes", "Pedidos" -> {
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

