package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import cl.duoc.pizzeriaapp.data.ConfiguracionPedido
import cl.duoc.pizzeriaapp.data.PedidoResumen
import cl.duoc.pizzeriaapp.data.models.EstadoPedido
import cl.duoc.pizzeriaapp.data.models.TamanoPizza
import cl.duoc.pizzeriaapp.ui.components.CamposRegistro

import java.text.NumberFormat
import java.util.Locale

private val tiposPizza = listOf(
    "Pepperoni",
    "Margarita",
    "Vegetariana"
)

private val ingredientesDisponibles = listOf(
    "Queso",
    "Pepperoni",
    "Champiñones",
    "Aceitunas",
    "Pimentón",
    "Cebolla"
)

@Composable
private fun CamposConfiguracionPedido(
    tipoPizza: String,
    onTipoChange: (String) -> Unit,
    ingredientes: Set<String>,
    onIngredientesChange: (Set<String>) -> Unit,
    tamano: TamanoPizza,
    onTamanoChange: (TamanoPizza) -> Unit,
    cantidad: String,
    onCantidadChange: (String) -> Unit,
    preferencias: String,
    onPreferenciasChange: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            "Tipo de pizza",
            style = MaterialTheme.typography.titleMedium
        )

        tiposPizza.forEach { tipo ->
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = tipoPizza == tipo,
                    onClick = { onTipoChange(tipo) }
                )
                Text(tipo)
            }
        }

        HorizontalDivider()

        Text(
            "Ingredientes",
            style = MaterialTheme.typography.titleMedium
        )

        ingredientesDisponibles.forEach { ingrediente ->

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = ingrediente in ingredientes,
                    onCheckedChange = { marcado ->
                        val nuevos = if (marcado) {
                            ingredientes + ingrediente
                        } else {
                            ingredientes - ingrediente
                        }
                        onIngredientesChange(nuevos)
                    }
                )
                Text(ingrediente)
            }
        }

        HorizontalDivider()

        Text(
            "Tamaño de pizza",
            style = MaterialTheme.typography.titleMedium
        )

        TamanoPizza.entries.forEach { opcion ->
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = tamano == opcion,
                    onClick = { onTamanoChange(opcion) }
                )
                Text(opcion.descripcion)
            }
        }

        OutlinedTextField(
            value = cantidad,
            onValueChange = onCantidadChange,
            label = { Text("Cantidad de pizzas (1-100)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = preferencias,
            onValueChange = onPreferenciasChange,
            label = { Text("Preferencias de entrega") },
            placeholder = {
                Text("Ej.: tocar el timbre")
            },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun GestionPedidosScreen(
    pedidos: List<PedidoResumen>,
    cargando: Boolean,
    error: String?,
    onCrearPedido: (
        String, String, String, String, ConfiguracionPedido
    ) -> Unit,
    onActualizarPedido: (Int, ConfiguracionPedido) -> Unit,
    onEliminarPedido: (Int) -> Unit
) {

    // Datos del cliente.
    var nombre by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }

    // Configuración de una nueva pizza.
    var tipoPizza by rememberSaveable {
        mutableStateOf("Pepperoni")
    }
    var ingredientes by remember {
        mutableStateOf(setOf("Queso", "Pepperoni"))
    }
    var tamano by remember {
        mutableStateOf(TamanoPizza.MEDIANA)
    }
    var cantidad by rememberSaveable {
        mutableStateOf("1")
    }
    var preferencias by rememberSaveable {
        mutableStateOf("")
    }

    var busqueda by rememberSaveable {
        mutableStateOf("")
    }

    // Edición de pedidos existentes.
    var pedidoEnEdicion by remember {
        mutableStateOf<PedidoResumen?>(null)
    }
    var tipoEditar by remember { mutableStateOf("Pepperoni") }
    var ingredientesEditar by remember {
        mutableStateOf(setOf("Queso"))
    }
    var tamanoEditar by remember {
        mutableStateOf(TamanoPizza.MEDIANA)
    }
    var cantidadEditar by remember { mutableStateOf("1") }
    var preferenciasEditar by remember { mutableStateOf("") }

    var pedidoParaEliminar by remember {
        mutableStateOf<PedidoResumen?>(null)
    }

    val cantidadValida =
        cantidad.toIntOrNull()?.let { it in 1..100 } == true

    val cantidadEdicionValida =
        cantidadEditar.toIntOrNull()?.let {
            it in 1..100
        } == true

    val moneda = remember {
        NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("es-CL")
        )
    }

    val pedidosFiltrados = pedidos.filter { pedido ->
        val filtro = busqueda.trim()
        pedido.idPedido.toString().contains(filtro) ||
                pedido.nombreCliente.contains(
                    filtro,
                    ignoreCase = true
                ) ||
                pedido.tipoPizza.contains(
                    filtro,
                    ignoreCase = true
                )
    }.sortedByDescending { it.idPedido }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            Text(
                "Gestión de pedidos",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            Text(
                "Nuevo pedido",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            CamposRegistro(
                nombre = nombre,
                onNombreChange = { nombre = it },
                telefono = telefono,
                onTelefonoChange = { telefono = it },
                direccion = direccion,
                onDireccionChange = { direccion = it },
                correo = correo,
                onCorreoChange = { correo = it },
                cantidad = cantidad,
                onCantidadChange = { cantidad = it },
                mostrarCantidad = false
            )
        }

        item {
            CamposConfiguracionPedido(
                tipoPizza = tipoPizza,
                onTipoChange = { tipoPizza = it },
                ingredientes = ingredientes,
                onIngredientesChange = { ingredientes = it },
                tamano = tamano,
                onTamanoChange = { tamano = it },
                cantidad = cantidad,
                onCantidadChange = { cantidad = it },
                preferencias = preferencias,
                onPreferenciasChange = { preferencias = it }
            )
        }

        item {
            Button(
                onClick = {
                    onCrearPedido(
                        nombre,
                        telefono,
                        direccion,
                        correo,
                        ConfiguracionPedido(
                            tipoPizza = tipoPizza,
                            ingredientes = ingredientes.toList(),
                            cantidad = cantidad.toInt(),
                            tamanoPizza = tamano,
                            preferenciasEntrega = preferencias
                        )
                    )
                },
                enabled = !cargando &&
                        nombre.isNotBlank() &&
                        telefono.isNotBlank() &&
                        cantidadValida &&
                        ingredientes.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar pedido")
            }
        }

        error?.let { mensaje ->
            item {
                Text(
                    mensaje,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        item { HorizontalDivider() }

        item {
            Text(
                "Pedidos registrados (${pedidos.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar pedido") },
                placeholder = {
                    Text("ID, cliente o tipo de pizza")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (pedidosFiltrados.isEmpty()) {
            item {
                Text("No se encontraron pedidos.")
            }
        }

        items(
            items = pedidosFiltrados,
            key = { it.idPedido }
        ) { pedido ->

            val esPendiente =
                pedido.estado == EstadoPedido.PENDIENTE

            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "Pedido #${pedido.idPedido}",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("Cliente: ${pedido.nombreCliente}")
                    Text("Pizza: ${pedido.tipoPizza}")
                    Text("Tamaño: ${pedido.tamanoPizza}")
                    Text("Cantidad: ${pedido.cantidad}")

                    Text(
                        "Ingredientes: " +
                                pedido.ingredientes.joinToString(", ")
                    )

                    Text(
                        "Preferencias: " +
                                pedido.preferenciasEntrega.ifBlank {
                                    "Sin preferencias"
                                }
                    )

                    Text(
                        "Estado: ${pedido.estado.descripcion}"
                    )

                    Text(
                        "Total: ${moneda.format(pedido.total)}"
                    )

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        OutlinedButton(
                            onClick = {
                                tipoEditar = pedido.tipoPizza
                                    .takeIf { it in tiposPizza }
                                    ?: "Pepperoni"

                                ingredientesEditar =
                                    pedido.ingredientes
                                        .filter {
                                            it in ingredientesDisponibles
                                        }
                                        .toSet()
                                        .ifEmpty { setOf("Queso") }

                                tamanoEditar =
                                    TamanoPizza.entries.firstOrNull {
                                        it.descripcion == pedido.tamanoPizza
                                    } ?: TamanoPizza.MEDIANA

                                cantidadEditar =
                                    pedido.cantidad.toString()

                                preferenciasEditar =
                                    pedido.preferenciasEntrega

                                pedidoEnEdicion = pedido
                            },
                            enabled = esPendiente && !cargando,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Editar")
                        }

                        OutlinedButton(
                            onClick = {
                                pedidoParaEliminar = pedido
                            },
                            enabled = esPendiente && !cargando,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }

    // Diálogo para editar un pedido pendiente.
    pedidoEnEdicion?.let { pedido ->

        AlertDialog(
            onDismissRequest = {
                pedidoEnEdicion = null
            },
            title = {
                Text("Editar pedido #${pedido.idPedido}")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    CamposConfiguracionPedido(
                        tipoPizza = tipoEditar,
                        onTipoChange = { tipoEditar = it },
                        ingredientes = ingredientesEditar,
                        onIngredientesChange = {
                            ingredientesEditar = it
                        },
                        tamano = tamanoEditar,
                        onTamanoChange = { tamanoEditar = it },
                        cantidad = cantidadEditar,
                        onCantidadChange = {
                            cantidadEditar = it
                        },
                        preferencias = preferenciasEditar,
                        onPreferenciasChange = {
                            preferenciasEditar = it
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onActualizarPedido(
                            pedido.idPedido,
                            ConfiguracionPedido(
                                tipoPizza = tipoEditar,
                                ingredientes =
                                    ingredientesEditar.toList(),
                                cantidad = cantidadEditar.toInt(),
                                tamanoPizza = tamanoEditar,
                                preferenciasEntrega =
                                    preferenciasEditar
                            )
                        )
                        pedidoEnEdicion = null
                    },
                    enabled = !cargando &&
                            cantidadEdicionValida &&
                            ingredientesEditar.isNotEmpty()
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pedidoEnEdicion = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Confirmación antes de eliminar.
    pedidoParaEliminar?.let { pedido ->
        AlertDialog(
            onDismissRequest = {
                pedidoParaEliminar = null
            },
            title = {
                Text("Eliminar pedido")
            },
            text = {
                Text(
                    "¿Eliminar definitivamente el " +
                            "pedido #${pedido.idPedido}?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminarPedido(pedido.idPedido)
                        pedidoParaEliminar = null
                    },
                    enabled = !cargando
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pedidoParaEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
