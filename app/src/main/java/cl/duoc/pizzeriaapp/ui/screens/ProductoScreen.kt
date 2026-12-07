package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import cl.duoc.pizzeriaapp.data.ResumenPedido
import cl.duoc.pizzeriaapp.data.models.Producto
import cl.duoc.pizzeriaapp.ui.components.PedidoDemostracion

import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProductoScreen(
    productos: List<Producto>,
    cargando: Boolean,
    error: String?,
    pedidoDemo: ResumenPedido
) {
    val moneda = remember {
        NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("es-CL")
        )
    }

    Text(
        text = "Productos",
        style = MaterialTheme.typography.headlineSmall
    )

    when {
        cargando -> {
            CircularProgressIndicator()
        }

        error != null -> {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        productos.isEmpty() -> {
            Text("No hay productos disponibles.")
        }

        else -> {
            productos.forEach { producto ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = producto.nombre,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = "Precio unitario: ${
                                moneda.format(producto.precio)
                            }"
                        )

                        Text(
                            text = "Categoría: ${producto.categoria}"
                        )

                        Text(
                            text = "Disponible para registrar pedidos."
                        )
                    }
                }
            }
        }
    }

    HorizontalDivider()

    PedidoDemostracion(
        pedido = pedidoDemo
    )
}
