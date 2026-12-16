package cl.duoc.pizzeriaapp.data

import org.junit.Assert.assertEquals
import org.junit.Test
import cl.duoc.pizzeriaapp.data.models.EstadoPedido
import cl.duoc.pizzeriaapp.data.models.TamanoPizza

class RegistroPizzeriaTest {

    private val registro = RegistroPizzeria()

    @Test
    fun resumenInicialSinRegistros() {
        val resumen = registro.obtenerResumen()

        assertEquals(0, resumen.totalClientes)
        assertEquals(0, resumen.totalPedidos)
        assertEquals("Sin registros", resumen.ultimoCliente)
    }

    @Test
    fun registrarClienteActualizaResumen() {
        val resumen = registro.registrarCliente(
            "Juan Pérez",
            "912345678",
            "Santiago",
            "juan@test.com"
        )

        assertEquals(1, resumen.totalClientes)
        assertEquals(0, resumen.totalPedidos)
        assertEquals("Juan Pérez", resumen.ultimoCliente)
    }

    @Test
    fun evitaDuplicarClientePorTelefono() {
        repeat(2) {
            registro.registrarCliente(
                "Juan Pérez",
                "912345678",
                "Santiago",
                "juan@test.com"
            )
        }

        assertEquals(1, registro.obtenerResumen().totalClientes)
    }

    @Test
    fun registrarPedidoActualizaContadores() {
        val resumen = registro.registrarPedido(
            "María González",
            "987654321",
            "Santiago",
            "maria@test.com",
            2
        )

        assertEquals(1, resumen.totalClientes)
        assertEquals(1, resumen.totalPedidos)
        assertEquals("María González", resumen.ultimoCliente)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rechazaCantidadInvalida() {
        registro.registrarPedido(
            "Juan Pérez",
            "912345678",
            "Santiago",
            "juan@test.com",
            101
        )
    }


    private fun registrarPedidoPrueba() {
        registro.registrarPedido(
            nombre = "Ana Pérez",
            telefono = "912345678",
            direccion = "Santiago",
            correo = "ana@test.com",
            cantidad = 2
        )
    }

    @Test
    fun listarPedidosRegistrados() {
        registrarPedidoPrueba()

        val pedidos = registro.obtenerPedidos()

        assertEquals(1, pedidos.size)
        assertEquals("Ana Pérez", pedidos[0].nombreCliente)
        assertEquals(2, pedidos[0].cantidad)
        assertEquals(EstadoPedido.PENDIENTE, pedidos[0].estado)
    }

    @Test
    fun avanzarPedidoHastaEntregado() {
        registrarPedidoPrueba()

        val idPedido = registro.obtenerPedidos().first().idPedido

        val estadosEsperados = listOf(
            EstadoPedido.EN_PREPARACION,
            EstadoPedido.LISTO,
            EstadoPedido.EN_CAMINO,
            EstadoPedido.ENTREGADO
        )

        estadosEsperados.forEach { estadoEsperado ->
            val pedido = registro.avanzarEstadoPedido(idPedido)

            assertEquals(estadoEsperado, pedido.estado)
        }

        assertEquals(
            EstadoPedido.ENTREGADO,
            registro.obtenerPedidos().first().estado
        )
    }

    @Test
    fun cancelarPedidoPendiente() {
        registrarPedidoPrueba()

        val idPedido = registro.obtenerPedidos().first().idPedido

        val pedido = registro.cancelarPedido(idPedido)

        assertEquals(EstadoPedido.CANCELADO, pedido.estado)

        assertEquals(
            EstadoPedido.CANCELADO,
            registro.obtenerPedidos().first().estado
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun noPermitirAvanzarPedidoCancelado() {
        registrarPedidoPrueba()

        val idPedido = registro.obtenerPedidos().first().idPedido

        registro.cancelarPedido(idPedido)

        registro.avanzarEstadoPedido(idPedido)
    }

    @Test(expected = IllegalArgumentException::class)
    fun noPermitirAvanzarPedidoEntregado() {
        registrarPedidoPrueba()

        val idPedido = registro.obtenerPedidos().first().idPedido

        repeat(4) {
            registro.avanzarEstadoPedido(idPedido)
        }

        // Un pedido entregado no puede avanzar nuevamente.
        registro.avanzarEstadoPedido(idPedido)
    }


    @Test
    fun consultarClientesRegistrados() {
        registro.registrarCliente(
            "Ana Pérez",
            "912345678",
            "Santiago",
            "ana@test.cl"
        )

        val clientes = registro.obtenerClientes()

        assertEquals(1, clientes.size)
        assertEquals("Ana Pérez", clientes.first().nombre)
    }

    @Test
    fun actualizarClienteExistente() {
        registro.registrarCliente(
            "Ana Pérez",
            "912345678",
            "Santiago",
            "ana@test.cl"
        )

        registro.actualizarCliente(
            telefonoActual = "912345678",
            nombre = "Ana González",
            telefono = "912345678",
            direccion = "Providencia",
            correo = "ana@test.cl"
        )

        val cliente = registro.obtenerClientes().first()

        assertEquals("Ana González", cliente.nombre)
        assertEquals("Providencia", cliente.direccion)
    }

    @Test
    fun actualizarClienteConPedidoAsociado() {
        registrarPedidoPrueba()

        registro.actualizarCliente(
            telefonoActual = "912345678",
            nombre = "Ana González",
            telefono = "987654321",
            direccion = "Providencia",
            correo = "ana@test.cl"
        )

        assertEquals(
            "Ana González",
            registro.obtenerPedidos().first().nombreCliente
        )
        assertEquals(
            2,
            registro.obtenerPedidos().first().cantidad
        )
    }

    @Test
    fun eliminarClienteSinPedidos() {
        registro.registrarCliente(
            "Ana Pérez",
            "912345678",
            "Santiago",
            "ana@test.cl"
        )

        registro.eliminarCliente("912345678")

        assertEquals(0, registro.obtenerClientes().size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun impedirEliminarClienteConPedidos() {
        registrarPedidoPrueba()

        registro.eliminarCliente("912345678")
    }


    private fun configuracionPrueba(
        cantidad: Int = 2
    ) = ConfiguracionPedido(
        tipoPizza = "Pepperoni",
        ingredientes = listOf("Queso", "Pepperoni"),
        cantidad = cantidad,
        tamanoPizza = TamanoPizza.MEDIANA,
        preferenciasEntrega = "Tocar el timbre"
    )

    @Test
    fun crearPedidoPersonalizado() {

        val pedido = registro.crearPedidoPersonalizado(
            "Ana Pérez",
            "912345678",
            "Santiago",
            "ana@test.cl",
            configuracionPrueba()
        )

        assertEquals("Pepperoni", pedido.tipoPizza)
        assertEquals("Mediana", pedido.tamanoPizza)
        assertEquals(2, pedido.cantidad)
        assertEquals("Tocar el timbre", pedido.preferenciasEntrega)
    }

    @Test
    fun actualizarPedidoPendiente() {

        val pedido = registro.crearPedidoPersonalizado(
            "Ana Pérez",
            "912345678",
            "Santiago",
            "ana@test.cl",
            configuracionPrueba()
        )

        val actualizado = registro.actualizarPedido(
            pedido.idPedido,
            configuracionPrueba(cantidad = 4)
        )

        assertEquals(pedido.idPedido, actualizado.idPedido)
        assertEquals(4, actualizado.cantidad)
    }

    @Test
    fun eliminarPedidoYConservarIdsUnicos() {

        val primero = registro.crearPedidoPersonalizado(
            "Ana Pérez",
            "912345678",
            "Santiago",
            "ana@test.cl",
            configuracionPrueba()
        )

        val segundo = registro.crearPedidoPersonalizado(
            "Luis Pérez",
            "987654321",
            "Santiago",
            "luis@test.cl",
            configuracionPrueba()
        )

        registro.eliminarPedido(primero.idPedido)

        val tercero = registro.crearPedidoPersonalizado(
            "María Pérez",
            "911111111",
            "Santiago",
            "maria@test.cl",
            configuracionPrueba()
        )

        assertEquals(2, registro.obtenerPedidos().size)
        org.junit.Assert.assertTrue(
            tercero.idPedido > segundo.idPedido
        )
    }


    @Test
    fun asignarRepartidorAPedidoActivo() {

        registrarPedidoPrueba()

        val idPedido = registro.obtenerPedidos()
            .first().idPedido

        val actualizado = registro.asignarRepartidor(
            idPedido,
            "Carlos Soto"
        )

        assertEquals(
            "Carlos Soto",
            actualizado.repartidorAsignado
        )

        assertEquals(
            "Carlos Soto",
            registro.obtenerPedidos()
                .first().repartidorAsignado
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun impedirAsignarRepartidorAPedidoEntregado() {

        registrarPedidoPrueba()

        val idPedido = registro.obtenerPedidos()
            .first().idPedido

        repeat(4) {
            registro.avanzarEstadoPedido(idPedido)
        }

        registro.asignarRepartidor(
            idPedido,
            "Carlos Soto"
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rechazarRepartidorVacio() {

        registrarPedidoPrueba()

        val idPedido = registro.obtenerPedidos()
            .first().idPedido

        registro.asignarRepartidor(
            idPedido,
            "   "
        )
    }


    @Test
    fun registrarHistorialDeEventosDelPedido() {

        registrarPedidoPrueba()

        val idPedido = registro.obtenerPedidos()
            .first().idPedido

        registro.asignarRepartidor(
            idPedido,
            "Carlos Soto"
        )

        registro.avanzarEstadoPedido(idPedido)

        val historial = registro.obtenerPedidos()
            .first().historial

        assertEquals(3, historial.size)

        org.junit.Assert.assertTrue(
            historial[0].descripcion.contains("Pedido creado")
        )

        org.junit.Assert.assertTrue(
            historial[1].descripcion.contains("Carlos Soto")
        )

        org.junit.Assert.assertTrue(
            historial[2].descripcion.contains("En preparación")
        )
    }

    @Test
    fun clientePuedeConsultarSuPedido() {

        registrarPedidoPrueba()

        val idPedido = registro.obtenerPedidos()
            .first().idPedido

        val resultado = registro.consultarPedidoCliente(
            idPedido,
            "912345678"
        )

        org.junit.Assert.assertNotNull(resultado)

        assertEquals(
            idPedido,
            resultado?.idPedido
        )

        assertEquals(
            "Ana Pérez",
            resultado?.nombreCliente
        )
    }

    @Test
    fun clienteNoPuedeConsultarPedidoAjeno() {

        registrarPedidoPrueba()

        val idPedido = registro.obtenerPedidos()
            .first().idPedido

        val resultado = registro.consultarPedidoCliente(
            idPedido,
            "999999999"
        )

        org.junit.Assert.assertNull(resultado)
    }
}
