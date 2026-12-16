package cl.duoc.pizzeriaapp.data

import java.time.LocalDateTime
import cl.duoc.pizzeriaapp.data.models.EstadoPedido

data class EventoPedido(
    val fechaHora: LocalDateTime,
    val descripcion: String
)
data class PedidoResumen(
    val idPedido: Int,
    val nombreCliente: String,
    val estado: EstadoPedido,
    val cantidad: Int,
    val total: Double,

    // Campos EFT: detalles del pedido.
    val tipoPizza: String = "Sin especificar",
    val tamanoPizza: String = "Mediana",
    val ingredientes: List<String> = emptyList(),
    val preferenciasEntrega: String = "",
    val repartidorAsignado: String? = null,
    val historial: List<EventoPedido> = emptyList()
)
