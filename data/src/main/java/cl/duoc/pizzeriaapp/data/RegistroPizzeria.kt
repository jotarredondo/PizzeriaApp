package cl.duoc.pizzeriaapp.data

import cl.duoc.pizzeriaapp.data.models.Cliente
import cl.duoc.pizzeriaapp.data.models.DetallePedido
import cl.duoc.pizzeriaapp.data.models.Pedido
import cl.duoc.pizzeriaapp.data.models.PeriodoPromocion
import cl.duoc.pizzeriaapp.data.models.Pizza
import cl.duoc.pizzeriaapp.utils.Validaciones
import java.time.LocalDate
import cl.duoc.pizzeriaapp.data.models.EstadoPedido

data class ResumenPizzeria (
    val totalClientes: Int,
    val totalPedidos: Int,
    val ultimoCliente: String
)

class RegistroPizzeria : PizzeriaRepository {

    private val clientes = mutableListOf<Cliente>()
    private val pedidos = mutableListOf<Pedido>()


    private fun Pedido.toResumen(): PedidoResumen {
        return PedidoResumen(
            idPedido = idPedido,
            nombreCliente = cliente.nombre,
            estado = estado,
            cantidad = detalles.sumOf { it.cantidad },
            total = calcularTotal()
        )
    }

    fun registrarCliente(cliente: Cliente): ResumenPizzeria {
        require(Validaciones.nombreClienteValido(cliente.nombre)) {
            "El nombre del cliente no puede estar vacío."
        }

        // Evitar duplicar clientes mediante su contacto.
        if (clientes.none { it.contacto == cliente.contacto }) {
            clientes.add(cliente)
        }

        return obtenerResumen()
    }


    // EFT: READ - Consultar clientes registrados.
    override fun obtenerClientes(): List<Cliente> {
        return clientes.toList()
    }

    // EFT: UPDATE - Modificar datos de un cliente.
    override fun actualizarCliente(
        telefonoActual: String,
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String
    ): ResumenPizzeria {

        val telefonoOriginal = telefonoActual.trim()

        val indice = clientes.indexOfFirst {
            it.contacto == telefonoOriginal
        }

        require(indice >= 0) {
            "No se encontró el cliente."
        }

        val clienteActualizado = crearCliente(
            nombre,
            telefono,
            direccion,
            correo
        )

        // El teléfono identifica al cliente en
        // el repositorio actual.
        val telefonoDuplicado = clientes.any {
            it.contacto == clienteActualizado.contacto &&
                    it.contacto != telefonoOriginal
        }

        require(!telefonoDuplicado) {
            "Ya existe otro cliente con ese teléfono."
        }

        clientes[indice] = clienteActualizado

        // Mantener la relación entre pedidos
        // existentes y el cliente actualizado.
        for (i in pedidos.indices) {

            val pedidoAnterior = pedidos[i]

            if (pedidoAnterior.cliente.contacto ==
                telefonoOriginal
            ) {
                pedidos[i] = Pedido(
                    idPedido = pedidoAnterior.idPedido,
                    cliente = clienteActualizado,
                    detalles = pedidoAnterior.detalles,
                    fecha = pedidoAnterior.fecha,
                    periodoPromocion =
                        pedidoAnterior.periodoPromocion,
                    estado = pedidoAnterior.estado
                )
            }
        }

        return obtenerResumen()
    }

    // EFT: DELETE - Eliminar un cliente sin pedidos.
    override fun eliminarCliente(
        telefono: String
    ): ResumenPizzeria {

        val telefonoNormalizado = telefono.trim()

        val cliente = clientes.find {
            it.contacto == telefonoNormalizado
        } ?: throw IllegalArgumentException(
            "No se encontró el cliente."
        )

        // Evitar pedidos que apunten a clientes eliminados.
        require(
            pedidos.none {
                it.cliente.contacto == telefonoNormalizado
            }
        ) {
            "No se puede eliminar un cliente con pedidos asociados."
        }

        clientes.remove(cliente)

        return obtenerResumen()
    }

    fun registrarPedido(pedido: Pedido): ResumenPizzeria {

        // Asegurar que el cliente también esté registrado.
        registrarCliente(pedido.cliente)

        pedidos.add(pedido)

        return obtenerResumen()
    }


    // Crear un cliente desde los datos del formulario.
    private fun crearCliente(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String
    ): Cliente {

        require(Validaciones.nombreClienteValido(nombre)) {
            "El nombre del cliente no puede estar vacío."
        }

        require(Validaciones.telefonoValido(telefono)) {
            "El teléfono no puede estar vacío."
        }

        return Cliente(
            nombre = Validaciones.normalizarNombre(nombre),
            contacto = telefono.trim(),
            direccion = direccion.trim().ifBlank {
                "No informada"
            },
            correo = correo.trim().ifBlank {
                "No informado"
            }
        )
    }

    // Registrar cliente utilizando datos del formulario.
    override fun registrarCliente(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String
    ): ResumenPizzeria {

        val cliente = crearCliente(
            nombre, telefono, direccion, correo
        )

        return registrarCliente(cliente)
    }

    // Construir y registrar un pedido.
    override fun registrarPedido(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String,
        cantidad: Int
    ): ResumenPizzeria {

        require(Validaciones.cantidadPizzasValida(cantidad)) {
            "La cantidad debe estar entre 1 y 100."
        }

        val cliente = crearCliente(
            nombre, telefono, direccion, correo
        )

        val pizza = Pizza(
            nombre = "Pepperoni",
            precio = 9990.0,
            ingredientes = mapOf(
                "Masa" to 1,
                "Salsa" to 1,
                "Queso" to 2,
                "Pepperoni" to 1
            )
        )

        val pedido = Pedido(
            idPedido = 1001 + pedidos.size,
            cliente = cliente,
            detalles = listOf(
                DetallePedido(pizza, cantidad)
            ),
            fecha = LocalDate.now(),
            periodoPromocion = PeriodoPromocion(
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 15)
            )
        )

        return registrarPedido(pedido)
    }

    override fun obtenerPedidos(): List<PedidoResumen> {
        return pedidos.map { it.toResumen() }
    }


    override fun avanzarEstadoPedido(
        idPedido: Int
    ): PedidoResumen {

        val pedido = pedidos.find { it.idPedido == idPedido }
            ?: throw IllegalArgumentException(
                "No se encontró el pedido."
            )

        val siguienteEstado = when (pedido.estado) {
            EstadoPedido.PENDIENTE ->
                EstadoPedido.EN_PREPARACION

            EstadoPedido.EN_PREPARACION ->
                EstadoPedido.LISTO

            EstadoPedido.LISTO ->
                EstadoPedido.EN_CAMINO

            EstadoPedido.EN_CAMINO ->
                EstadoPedido.ENTREGADO

            EstadoPedido.ENTREGADO,
            EstadoPedido.RECHAZADO,
            EstadoPedido.CANCELADO ->
                throw IllegalArgumentException(
                    "Este pedido ya no puede actualizarse."
                )
        }

        pedido.cambiarEstado(siguienteEstado)

        return pedido.toResumen()
    }


    override fun cancelarPedido(
        idPedido: Int
    ): PedidoResumen {

        val pedido = pedidos.find { it.idPedido == idPedido }
            ?: throw IllegalArgumentException(
                "No se encontró el pedido."
            )

        require(
            pedido.estado != EstadoPedido.ENTREGADO &&
                    pedido.estado != EstadoPedido.CANCELADO &&
                    pedido.estado != EstadoPedido.RECHAZADO
        ) {
            "El pedido no puede cancelarse en su estado actual."
        }

        pedido.cambiarEstado(EstadoPedido.CANCELADO)

        return pedido.toResumen()
    }


    override fun obtenerResumen(): ResumenPizzeria {
        return ResumenPizzeria(
            totalClientes = clientes.size,
            totalPedidos = pedidos.size,
            ultimoCliente = clientes.lastOrNull()?.let {
                Validaciones.normalizarNombre(it.nombre)
            } ?: "Sin registros"
        )
    }
}
