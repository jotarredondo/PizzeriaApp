package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import cl.duoc.pizzeriaapp.data.PedidoResumen
import cl.duoc.pizzeriaapp.data.models.EstadoPedido

import java.text.NumberFormat
import java.util.Locale

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.saveable.rememberSaveable
import java.time.format.DateTimeFormatter

@Composable
fun ListadoPedidosScreen(
    pedidos: List<PedidoResumen>,
    cargando: Boolean,
    error: String?,
    onActualizar: (Int) -> Unit,
    onCancelar: (Int) -> Unit,
    onCompartir: ((PedidoResumen) -> Unit)? = null,
    modifier: Modifier = Modifier,
    onAsignarRepartidor: (Int, String) -> Unit,
) {
    val moneda = remember {
        NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("es-CL")
        )
    }


    val formatoFecha = remember {
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
    }

    var busqueda by rememberSaveable {
        mutableStateOf("")
    }

    var filtroEstado by rememberSaveable {
        mutableStateOf("TODOS")
    }

    var ordenDescendente by rememberSaveable {
        mutableStateOf(true)
    }

    var menuEstadosAbierto by remember {
        mutableStateOf(false)
    }

    val pedidosFiltrados = pedidos
        .filter { pedido ->

            val texto = busqueda.trim()

            val coincideBusqueda =
                pedido.idPedido.toString().contains(texto) ||
                        pedido.nombreCliente.contains(
                            texto,
                            ignoreCase = true
                        ) ||
                        pedido.tipoPizza.contains(
                            texto,
                            ignoreCase = true
                        ) ||
                        pedido.repartidorAsignado.orEmpty().contains(
                            texto,
                            ignoreCase = true
                        )

            val coincideEstado =
                filtroEstado == "TODOS" ||
                        pedido.estado.name == filtroEstado

            coincideBusqueda && coincideEstado
        }
        .let { lista ->
            if (ordenDescendente) {
                lista.sortedByDescending { it.idPedido }
            } else {
                lista.sortedBy { it.idPedido }
            }
        }


    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Seguimiento de pedidos",
                style = MaterialTheme.typography.headlineSmall
            )
        }


        item {

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Buscar pedido") },
                    placeholder = {
                        Text("ID, cliente, pizza o repartidor")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Box {

                    OutlinedButton(
                        onClick = {
                            menuEstadosAbierto = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val descripcion =
                            EstadoPedido.entries.firstOrNull {
                                it.name == filtroEstado
                            }?.descripcion ?: "Todos"

                        Text("Filtrar por estado: $descripcion")
                    }

                    DropdownMenu(
                        expanded = menuEstadosAbierto,
                        onDismissRequest = {
                            menuEstadosAbierto = false
                        }
                    ) {

                        DropdownMenuItem(
                            text = { Text("Todos") },
                            onClick = {
                                filtroEstado = "TODOS"
                                menuEstadosAbierto = false
                            }
                        )

                        EstadoPedido.entries.forEach { estado ->

                            DropdownMenuItem(
                                text = {
                                    Text(estado.descripcion)
                                },
                                onClick = {
                                    filtroEstado = estado.name
                                    menuEstadosAbierto = false
                                }
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        ordenDescendente = !ordenDescendente
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (ordenDescendente) {
                            "Orden: ID descendente"
                        } else {
                            "Orden: ID ascendente"
                        }
                    )
                }

                Text(
                    "Mostrando ${pedidosFiltrados.size} " +
                            "de ${pedidos.size} pedidos",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (error != null) {
            item {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        if (pedidosFiltrados.isEmpty()) {
            item {
                Text(
                    if (pedidos.isEmpty()) {
                        "Todavía no existen pedidos registrados."
                    } else {
                        "No se encontraron pedidos con estos filtros."
                    }
                )
            }
        }

        items(
            items = pedidosFiltrados,
            key = { it.idPedido }
        ) { pedido ->

            val estadoFinal = pedido.estado in listOf(
                EstadoPedido.ENTREGADO,
                EstadoPedido.CANCELADO,
                EstadoPedido.RECHAZADO
            )
            var menuRepartidoresAbierto by remember(pedido.idPedido) {
                mutableStateOf(false)
            }
            var historialVisible by rememberSaveable(pedido.idPedido) {
                mutableStateOf(false)
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Pedido #${pedido.idPedido}",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("Cliente: ${pedido.nombreCliente}")

                    Text("Cantidad: ${pedido.cantidad}")

                    Text("Total: ${moneda.format(pedido.total)}")

                    Text(
                        text = "Estado: ${pedido.estado.descripcion}",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Repartidor: " +
                                (pedido.repartidorAsignado ?: "Sin asignar")
                    )

                    // Permitir asignaciones solo en pedidos activos.
                    if (!estadoFinal) {

                        Box {

                            OutlinedButton(
                                onClick = {
                                    menuRepartidoresAbierto = true
                                },
                                enabled = !cargando,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (pedido.repartidorAsignado == null) {
                                        "Asignar repartidor"
                                    } else {
                                        "Cambiar repartidor"
                                    }
                                )
                            }

                            DropdownMenu(
                                expanded = menuRepartidoresAbierto,
                                onDismissRequest = {
                                    menuRepartidoresAbierto = false
                                }
                            ) {

                                val repartidores = listOf(
                                    "Carlos Soto",
                                    "María López",
                                    "Javier Rojas"
                                )

                                repartidores.forEach { nombre ->

                                    DropdownMenuItem(
                                        text = {
                                            Text(nombre)
                                        },
                                        onClick = {
                                            menuRepartidoresAbierto = false

                                            onAsignarRepartidor(
                                                pedido.idPedido,
                                                nombre
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }


// EFT: historial de eventos del pedido.
                    OutlinedButton(
                        onClick = {
                            historialVisible = !historialVisible
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (historialVisible) {
                                "Ocultar historial (${pedido.historial.size})"
                            } else {
                                "Ver historial (${pedido.historial.size})"
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = historialVisible
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            HorizontalDivider()

                            Text(
                                "Historial de eventos",
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (pedido.historial.isEmpty()) {

                                Text("Sin eventos registrados.")

                            } else {

                                pedido.historial.asReversed().forEach { evento ->

                                    Text(
                                        text = evento.fechaHora.format(formatoFecha) +
                                                " — " + evento.descripcion,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onActualizar(pedido.idPedido)
                        },
                        enabled = !estadoFinal && !cargando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Avanzar estado")
                    }

                    OutlinedButton(
                        onClick = {
                            onCancelar(pedido.idPedido)
                        },
                        enabled = !estadoFinal && !cargando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancelar pedido")
                    }
                    if (onCompartir != null) {
                        OutlinedButton(
                            onClick = {
                                onCompartir(pedido)
                            },
                            enabled = !cargando,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Compartir pedido")
                        }
                    }
                }
            }
        }
    }
}
