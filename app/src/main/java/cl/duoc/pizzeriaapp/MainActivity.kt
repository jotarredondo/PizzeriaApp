package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import cl.duoc.pizzeriaapp.ui.components.ResumenPizzeriaCard
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.ui.components.CamposRegistro
import cl.duoc.pizzeriaapp.ui.components.IndicadorProgreso
import cl.duoc.pizzeriaapp.ui.components.MenuPizzeria
import cl.duoc.pizzeriaapp.ui.components.PedidoDemostracion
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PizzeriaAppTheme {
                val pizzeriaViewModel: PizzeriaViewModel = viewModel()

                val cargando by pizzeriaViewModel.cargando.observeAsState(false)

                val mensajeCarga by pizzeriaViewModel.mensajeCarga.observeAsState(
                    "Procesando..."
                )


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

                                if (nuevaSeccion != seccionActual && contenidoVisible) {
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
                            viewModel = pizzeriaViewModel,
                            seccionActual = seccionActual
                        )
                    }
                }

                if (cargando) {
                    IndicadorProgreso(
                        mensaje = mensajeCarga
                    )

                }
            }
        }
    }


    @Composable
    fun PantallaPizzeria(
        viewModel: PizzeriaViewModel,
        seccionActual: String,
        modifier: Modifier = Modifier
    ) {
        val resumen by viewModel.resumen.observeAsState()
        val error by viewModel.error.observeAsState()

        var nombre by rememberSaveable { mutableStateOf("") }
        var telefono by rememberSaveable { mutableStateOf("") }
        var direccion by rememberSaveable { mutableStateOf("") }
        var correo by rememberSaveable { mutableStateOf("") }
        var cantidadTexto by rememberSaveable { mutableStateOf("2") }
        var mensajeLocal by rememberSaveable {
            mutableStateOf<String?>(null)
        }

        val pedidoDemo = remember { generarPedidoDemo() }

        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            when (seccionActual) {

                "Inicio" -> {
                    Text(
                        text = "Bienvenidos a la mejor pizzería de la ciudad",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ResumenPizzeriaCard(
                        totalClientes = resumen?.totalClientes ?: 0,
                        totalPedidos = resumen?.totalPedidos ?: 0,
                        ultimoCliente = resumen?.ultimoCliente ?: "Sin registros"
                    )

                    Button(
                        onClick = {
                            viewModel.cargarResumen()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Actualizar resumen")
                    }
                }

                "Clientes", "Pedidos" -> {
                    Text(
                        text = if (seccionActual == "Clientes")
                            "Gestión de clientes"
                        else
                            "Registro de pedidos",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    CamposRegistro(
                        nombre = nombre,
                        onNombreChange = { nombre = it },
                        telefono = telefono,
                        onTelefonoChange = { telefono = it },
                        direccion = direccion,
                        onDireccionChange = { direccion = it },
                        correo = correo,
                        onCorreoChange = { correo = it },
                        cantidad = cantidadTexto,
                        onCantidadChange = { cantidadTexto = it }
                    )

                    if (seccionActual == "Clientes") {
                        Button(
                            onClick = {
                                viewModel.registrarClienteFormulario(
                                    nombre = nombre,
                                    telefono = telefono,
                                    direccion = direccion,
                                    correo = correo
                                )
                                mensajeLocal = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Registrar cliente")
                        }
                    } else {
                        Button(
                            onClick = {
                                val cantidad = cantidadTexto.toIntOrNull()

                                if (cantidad == null) {
                                    mensajeLocal =
                                        "Ingresa una cantidad numérica válida."
                                } else {
                                    viewModel.registrarPedidoFormulario(
                                        nombre = nombre,
                                        telefono = telefono,
                                        direccion = direccion,
                                        correo = correo,
                                        cantidad = cantidad
                                    )
                                    mensajeLocal = null
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Registrar pedido")
                        }
                    }

                    mensajeLocal?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    ResumenPizzeriaCard(
                        totalClientes = resumen?.totalClientes ?: 0,
                        totalPedidos = resumen?.totalPedidos ?: 0,
                        ultimoCliente = resumen?.ultimoCliente ?: "Sin registros"
                    )
                }

                "Productos" -> {
                    Text(
                        text = "Productos",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Pizza Pepperoni",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text("Precio unitario: $9.990")
                            Text("Disponible para registrar pedidos.")
                        }
                    }

                    HorizontalDivider()

                    PedidoDemostracion(
                        pedido = pedidoDemo
                    )
                }
            }
        }
    }
}

