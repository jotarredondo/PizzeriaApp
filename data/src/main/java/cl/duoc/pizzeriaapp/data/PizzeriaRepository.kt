package cl.duoc.pizzeriaapp.data

interface PizzeriaRepository {

    fun obtenerResumen(): ResumenPizzeria

    fun registrarCliente(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String
    ): ResumenPizzeria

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
