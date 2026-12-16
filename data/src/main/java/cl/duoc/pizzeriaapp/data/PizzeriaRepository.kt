package cl.duoc.pizzeriaapp.data

import cl.duoc.pizzeriaapp.data.models.Cliente
import cl.duoc.pizzeriaapp.data.models.TamanoPizza

data class ConfiguracionPedido(
    val tipoPizza: String,
    val ingredientes: List<String>,
    val cantidad: Int,
    val tamanoPizza: TamanoPizza,
    val preferenciasEntrega: String
)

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


    // EFT: crear un pedido con pizza personalizada.
    fun crearPedidoPersonalizado(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String,
        configuracion: ConfiguracionPedido
    ): PedidoResumen

    // EFT: editar un pedido pendiente.
    fun actualizarPedido(
        idPedido: Int,
        configuracion: ConfiguracionPedido
    ): PedidoResumen

    // EFT: eliminar un pedido pendiente.
    fun eliminarPedido(
        idPedido: Int
    ): ResumenPizzeria


    fun obtenerPedidos(): List<PedidoResumen>

    fun avanzarEstadoPedido(
        idPedido: Int
    ): PedidoResumen

    fun cancelarPedido(
        idPedido: Int
    ): PedidoResumen
    /**
     * EFT: asignar un repartidor a un pedido activo.
     */
    fun asignarRepartidor(
        idPedido: Int,
        nombreRepartidor: String
    ): PedidoResumen

    fun consultarPedidoCliente(
        idPedido: Int,
        telefono: String
    ): PedidoResumen?
}
