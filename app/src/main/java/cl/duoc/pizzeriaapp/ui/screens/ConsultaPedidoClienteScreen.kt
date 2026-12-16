package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import cl.duoc.pizzeriaapp.data.PedidoResumen

import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ConsultaPedidoClienteScreen(
    onConsultar: (Int, String) -> PedidoResumen?,
    onVolver: () -> Unit
) {

    var idPedido by rememberSaveable {
        mutableStateOf("")
    }

    var telefono by rememberSaveable {
        mutableStateOf("")
    }

    var resultado by remember {
        mutableStateOf<PedidoResumen?>(null)
    }

    var mensajeError by remember {
        mutableStateOf<String?>(null)
    }

    val formatoFecha = remember {
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
    }

    val moneda = remember {
        NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("es-CL")
        )
    }

    val formularioValido =
        (idPedido.toIntOrNull() ?: 0) > 0 &&
                telefono.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Consultar mi pedido",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Ingresa el número de pedido y el " +
                    "teléfono utilizado al realizar la compra."
        )

        OutlinedTextField(
            value = idPedido,
            onValueChange = { nuevo ->
                idPedido = nuevo.filter { it.isDigit() }
                resultado = null
                mensajeError = null
            },
            label = { Text("Número de pedido") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = telefono,
            onValueChange = {
                telefono = it
                resultado = null
                mensajeError = null
            },
            label = { Text("Teléfono del cliente") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {

                try {
                    val id = idPedido.toIntOrNull()

                    resultado = if (id != null && id > 0) {
                        onConsultar(id, telefono.trim())
                    } else {
                        null
                    }

                    mensajeError = if (resultado == null) {
                        "No se encontró un pedido con esos datos."
                    } else {
                        null
                    }

                } catch (e: Exception) {
                    resultado = null
                    mensajeError =
                        "No fue posible consultar el pedido."
                }
            },
            enabled = formularioValido,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Consultar estado")
        }

        mensajeError?.let { mensaje ->
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error
            )
        }

        resultado?.let { pedido ->

            HorizontalDivider()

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

                    Text(
                        text = "Estado: ${pedido.estado.descripcion}",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text("Pizza: ${pedido.tipoPizza}")
                    Text("Tamaño: ${pedido.tamanoPizza}")
                    Text("Cantidad: ${pedido.cantidad}")

                    Text(
                        "Total: ${moneda.format(pedido.total)}"
                    )

                    Text(
                        "Repartidor: " +
                                (pedido.repartidorAsignado
                                    ?: "Por asignar")
                    )

                    if (pedido.preferenciasEntrega.isNotBlank()) {
                        Text(
                            "Preferencias: ${pedido.preferenciasEntrega}"
                        )
                    }
                }
            }

            Text(
                text = "Historial del pedido",
                style = MaterialTheme.typography.titleMedium
            )

            if (pedido.historial.isEmpty()) {

                Text("No hay eventos registrados.")

            } else {

                pedido.historial.asReversed().forEach { evento ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(4.dp)
                        ) {

                            Text(
                                text = evento.fechaHora.format(
                                    formatoFecha
                                ),
                                style =
                                    MaterialTheme.typography.bodySmall
                            )

                            Text(evento.descripcion)
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al inicio de sesión")
        }
    }
}
