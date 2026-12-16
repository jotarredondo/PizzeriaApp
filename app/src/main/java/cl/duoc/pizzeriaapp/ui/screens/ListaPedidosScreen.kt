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

        if (error != null) {
            item {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        if (pedidos.isEmpty()) {
            item {
                Text("Todavía no existen pedidos registrados.")
            }
        }

        items(
            items = pedidos,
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
