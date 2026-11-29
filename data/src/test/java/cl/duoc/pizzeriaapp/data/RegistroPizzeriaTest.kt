package cl.duoc.pizzeriaapp.data

import org.junit.Assert.assertEquals
import org.junit.Test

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
}
