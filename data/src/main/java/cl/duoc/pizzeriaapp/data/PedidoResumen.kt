package cl.duoc.pizzeriaapp.data

import cl.duoc.pizzeriaapp.data.models.EstadoPedido

data class PedidoResumen(
    val idPedido: Int,
    val nombreCliente: String,
    val estado: EstadoPedido,
    val cantidad: Int,
    val total: Double
)