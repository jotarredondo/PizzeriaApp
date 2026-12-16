package cl.duoc.pizzeriaapp.data

import cl.duoc.pizzeriaapp.data.models.Cliente
import cl.duoc.pizzeriaapp.data.models.DetallePedido
import cl.duoc.pizzeriaapp.data.models.Pedido
import cl.duoc.pizzeriaapp.data.models.PeriodoPromocion
import cl.duoc.pizzeriaapp.data.models.Pizza
import cl.duoc.pizzeriaapp.utils.Validaciones
import java.time.LocalDate
import cl.duoc.pizzeriaapp.data.models.EstadoPedido
import cl.duoc.pizzeriaapp.data.models.CategoriaProducto
import cl.duoc.pizzeriaapp.data.models.TamanoPizza
import java.util.Locale
import java.time.LocalDateTime

data class ResumenPizzeria (
    val totalClientes: Int,
    val totalPedidos: Int,
    val ultimoCliente: String
)

class RegistroPizzeria : PizzeriaRepository {

    private val clientes = mutableListOf<Cliente>()
    private val pedidos = mutableListOf<Pedido>()
    private var siguienteIdPedido = 1001
    private val historialPedidos =
        mutableMapOf<Int, MutableList<EventoPedido>>()

    private fun registrarEvento(
        idPedido: Int,
        descripcion: String
    ) {
        val eventos = historialPedidos.getOrPut(idPedido) {
            mutableListOf()
        }

        eventos.add(
            EventoPedido(
                fechaHora = LocalDateTime.now(),
                descripcion = descripcion
            )
        )
    }

    private fun Pedido.toResumen(): PedidoResumen {

        val pizzas = detalles.filter {
            it.producto.categoria == CategoriaProducto.PIZZA
        }

        val tiposPizza = pizzas.joinToString(", ") {
            it.producto.nombre
        }.ifBlank {
            "Sin especificar"
        }

        val ingredientesPedido = pizzas
            .flatMap { it.producto.ingredientes.keys }
            .distinct()

        return PedidoResumen(
            idPedido = idPedido,
            nombreCliente = cliente.nombre,
            estado = estado,
            cantidad = detalles.sumOf { it.cantidad },
            total = calcularTotal(),
            tipoPizza = tiposPizza,
            tamanoPizza = tamanoPizza.descripcion,
            ingredientes = ingredientesPedido,
            preferenciasEntrega = preferenciasEntrega,
            repartidorAsignado = repartidorAsignado,
            historial = historialPedidos[idPedido]?.toList().orEmpty()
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
                    periodoPromocion = pedidoAnterior.periodoPromocion,
                    estado = pedidoAnterior.estado,
                    tamanoPizza = pedidoAnterior.tamanoPizza,
                    preferenciasEntrega = pedidoAnterior.preferenciasEntrega,
                    repartidorAsignado = pedidoAnterior.repartidorAsignado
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
        require(pedidos.none { it.idPedido == pedido.idPedido }) {
            "Ya existe un pedido con ese identificador."
        }
        registrarCliente(pedido.cliente)
        pedidos.add(pedido)
        siguienteIdPedido = maxOf(
            siguienteIdPedido,
            pedido.idPedido + 1
        )
        registrarEvento(
            pedido.idPedido,
            "Pedido creado - ${pedido.estado.descripcion}"
        )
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
            idPedido = siguienteIdPedido,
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


    // CREATE: registrar un pedido personalizado.
    override fun crearPedidoPersonalizado(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String,
        configuracion: ConfiguracionPedido
    ): PedidoResumen {

        val cliente = crearCliente(
            nombre, telefono, direccion, correo
        )

        val pizza = construirPizza(configuracion)

        val pedido = Pedido(
            idPedido = siguienteIdPedido,
            cliente = cliente,
            detalles = listOf(
                DetallePedido(pizza, configuracion.cantidad)
            ),
            fecha = LocalDate.now(),
            periodoPromocion = PeriodoPromocion(
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 15)
            ),
            tamanoPizza = configuracion.tamanoPizza,
            preferenciasEntrega =
                configuracion.preferenciasEntrega.trim()
        )

        registrarPedido(pedido)

        return pedido.toResumen()
    }

    // UPDATE: editar un pedido mientras está pendiente.
    override fun actualizarPedido(
        idPedido: Int,
        configuracion: ConfiguracionPedido
    ): PedidoResumen {

        val indice = pedidos.indexOfFirst {
            it.idPedido == idPedido
        }

        require(indice >= 0) {
            "No se encontró el pedido."
        }

        val anterior = pedidos[indice]

        require(anterior.estado == EstadoPedido.PENDIENTE) {
            "Solo se pueden editar pedidos pendientes."
        }

        val pizzaActualizada = construirPizza(configuracion)

        val actualizado = Pedido(
            idPedido = anterior.idPedido,
            cliente = anterior.cliente,
            detalles = listOf(
                DetallePedido(
                    pizzaActualizada,
                    configuracion.cantidad
                )
            ),
            fecha = anterior.fecha,
            periodoPromocion = anterior.periodoPromocion,
            estado = anterior.estado,
            tamanoPizza = configuracion.tamanoPizza,
            preferenciasEntrega =
                configuracion.preferenciasEntrega.trim(),
            repartidorAsignado = anterior.repartidorAsignado
        )

        pedidos[indice] = actualizado

        registrarEvento(
            idPedido,
            "Detalles del pedido actualizados"
        )

        return actualizado.toResumen()
    }

    // DELETE: eliminar un pedido pendiente.
    override fun eliminarPedido(
        idPedido: Int
    ): ResumenPizzeria {

        val pedido = pedidos.find {
            it.idPedido == idPedido
        } ?: throw IllegalArgumentException(
            "No se encontró el pedido."
        )

        require(pedido.estado == EstadoPedido.PENDIENTE) {
            "Solo se pueden eliminar pedidos pendientes."
        }

        pedidos.remove(pedido)
        historialPedidos.remove(idPedido)

        return obtenerResumen()
    }

    /**
     * Construye una pizza personalizada.
     * Los precios son valores académicos de demostración.
     */
    private fun construirPizza(
        configuracion: ConfiguracionPedido
    ): Pizza {

        require(
            Validaciones.cantidadPizzasValida(configuracion.cantidad)
        ) {
            "La cantidad debe estar entre 1 y 100."
        }

        val tipo = configuracion.tipoPizza.trim()
            .lowercase(Locale.ROOT)

        val (nombrePizza, precioBase) = when (tipo) {
            "pepperoni" -> "Pepperoni" to 9990.0
            "margarita" -> "Margarita" to 8990.0
            "vegetariana" -> "Vegetariana" to 9490.0
            else -> throw IllegalArgumentException(
                "Tipo de pizza no válido."
            )
        }

        val ingredientesSeleccionados = configuracion.ingredientes
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        require(ingredientesSeleccionados.isNotEmpty()) {
            "Debes seleccionar al menos un ingrediente."
        }

        val ingredientes = mutableMapOf(
            "Masa" to 1,
            "Salsa" to 1
        )

        ingredientesSeleccionados.forEach { ingrediente ->
            ingredientes[ingrediente] =
                if (ingrediente.equals("Queso", ignoreCase = true)) {
                    2
                } else {
                    1
                }
        }

        val factorTamano = when (configuracion.tamanoPizza) {
            TamanoPizza.INDIVIDUAL -> 0.7
            TamanoPizza.MEDIANA -> 1.0
            TamanoPizza.FAMILIAR -> 1.5
        }

        return Pizza(
            nombre = nombrePizza,
            precio = precioBase * factorTamano,
            ingredientes = ingredientes
        )
    }


    /**
     * EFT: permite consultar un pedido cuando
     * coinciden el ID y el teléfono del cliente.
     *
     * No permite modificar datos.
     */
    override fun consultarPedidoCliente(
        idPedido: Int,
        telefono: String
    ): PedidoResumen? {

        val telefonoNormalizado = telefono.trim()

        if (idPedido <= 0 || telefonoNormalizado.isBlank()) {
            return null
        }

        val pedido = pedidos.firstOrNull {
            it.idPedido == idPedido &&
                    it.cliente.contacto == telefonoNormalizado
        }

        return pedido?.toResumen()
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
        registrarEvento(
            idPedido,
            "Estado actualizado: ${siguienteEstado.descripcion}"
        )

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
        registrarEvento(
            idPedido,
            "Pedido cancelado"
        )

        return pedido.toResumen()
    }


    /**
     * EFT: asignación de repartidores.
     * Solo se permite para pedidos no finalizados.
     */
    override fun asignarRepartidor(
        idPedido: Int,
        nombreRepartidor: String
    ): PedidoResumen {

        val pedido = pedidos.find {
            it.idPedido == idPedido
        } ?: throw IllegalArgumentException(
            "No se encontró el pedido."
        )

        val repartidor = nombreRepartidor.trim()

        require(repartidor.isNotBlank()) {
            "Debes seleccionar un repartidor."
        }

        require(
            pedido.estado != EstadoPedido.ENTREGADO &&
                    pedido.estado != EstadoPedido.CANCELADO &&
                    pedido.estado != EstadoPedido.RECHAZADO
        ) {
            "No se puede asignar un repartidor " +
                    "a un pedido finalizado."
        }

        pedido.repartidorAsignado = repartidor
        registrarEvento(
            idPedido,
            "Repartidor asignado: $repartidor"
        )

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
