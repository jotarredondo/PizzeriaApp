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

                LaunchedEffect(Unit) {
                    contenidoVisible = true
                }


                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        MenuPizzeria(
                            seccionActual = seccionActual,

                            onSeleccionar = { nuevaSeccion ->

                                if (nuevaSeccion == "Seguimiento") {

                                    // Navegación mediante Intent explícito.
                                    val intent = Intent(
                                        this@MainActivity,
                                        SeguimientoActivity::class.java
                                    )

                                    startActivity(intent)

                                } else if (
                                    nuevaSeccion != seccionActual &&
                                    contenidoVisible
                                ) {

                                    // Conservar las animaciones anteriores.
                                    contenidoVisible = false

                                    scope.launch {
                                        delay(350)
                                        seccionActual = nuevaSeccion
                                        contenidoVisible = true
                                    }
                                }
                            }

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
                            seccionActual = seccionActual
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

    @Composable
    fun PantallaPizzeria(
        registroViewModel: RegistroViewModel,
        mainViewModel: MainViewModel,
        consultaViewModel: ConsultaViewModel,
        seccionActual: String,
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
                            }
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

