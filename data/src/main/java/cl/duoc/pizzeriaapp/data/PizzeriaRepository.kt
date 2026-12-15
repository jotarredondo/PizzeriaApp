package cl.duoc.pizzeriaapp.data

import cl.duoc.pizzeriaapp.data.models.Cliente

interface PizzeriaRepository {

    fun obtenerResumen(): ResumenPizzeria

    // CRUD de clientes
    fun registrarCliente(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String
    ): ResumenPizzeria

    fun obtenerClientes(): List<Cliente>

    fun actualizarCliente(
        telefonoActual: String,
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String
    ): ResumenPizzeria

    fun eliminarCliente(
        telefono: String
    ): ResumenPizzeria

    // Gestión de pedidos
    fun registrarPedido(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String,
        cantidad: Int
    ): ResumenPizzeria

    fun obtenerPedidos(): List<PedidoResumen>

    fun avanzarEstadoPedido(
        idPedido: Int
    ): PedidoResumen

    fun cancelarPedido(
        idPedido: Int
    ): PedidoResumen
}
