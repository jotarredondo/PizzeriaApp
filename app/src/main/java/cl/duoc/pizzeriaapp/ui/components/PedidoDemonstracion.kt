package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

import cl.duoc.pizzeriaapp.ResumenPedido

import java.text.NumberFormat
import java.util.Locale

@Composable
fun PedidoDemostracion(
    pedido: ResumenPedido
) {
    val moneda = remember {
        NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("es-CL")
        ).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }

    Text(
        text = "PEDIDO DE DEMOSTRACIÓN",
        style = MaterialTheme.typography.titleMedium
    )

    Text("Cliente: ${pedido.nombreCliente}")
    Text("Producto: ${pedido.nombreProducto}")
    Text("Cantidad: ${pedido.cantidad}")

    Text("Subtotal: ${moneda.format(pedido.subtotal)}")
    Text("Descuento: ${moneda.format(pedido.descuento)}")
    Text("IVA (19%): ${moneda.format(pedido.impuesto)}")

    Text(
        text = "Total: ${moneda.format(pedido.total)}",
        style = MaterialTheme.typography.titleLarge
    )
}
