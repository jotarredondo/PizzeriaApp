package cl.duoc.pizzeriaapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule

import cl.duoc.pizzeriaapp.data.CatalogoProductosRepository
import cl.duoc.pizzeriaapp.data.RegistroPizzeria

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArquitecturaMvvmTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun configurar() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun registrarClienteActualizaResumenDeInicio() = runTest(dispatcher) {
        val repository = RegistroPizzeria()

        val registroViewModel = RegistroViewModel(repository)
        val mainViewModel = MainViewModel(repository)

        registroViewModel.registrarCliente(
            "Ana Pérez",
            "912345678",
            "Santiago",
            "ana@test.com"
        )

        advanceUntilIdle()
        mainViewModel.actualizarResumen()

        assertEquals(1, mainViewModel.resumen.value?.totalClientes)
        assertEquals(0, mainViewModel.resumen.value?.totalPedidos)
        assertEquals("Ana Pérez", mainViewModel.resumen.value?.ultimoCliente)
        assertFalse(registroViewModel.cargando.value == true)
    }

    @Test
    fun registrarPedidoActualizaResumenDeInicio() = runTest(dispatcher) {
        val repository = RegistroPizzeria()

        val registroViewModel = RegistroViewModel(repository)
        val mainViewModel = MainViewModel(repository)

        registroViewModel.registrarPedido(
            "Carlos Soto",
            "987654321",
            "Santiago",
            "carlos@test.com",
            2
        )

        advanceUntilIdle()
        mainViewModel.actualizarResumen()

        assertEquals(1, mainViewModel.resumen.value?.totalClientes)
        assertEquals(1, mainViewModel.resumen.value?.totalPedidos)
        assertFalse(registroViewModel.cargando.value == true)
    }

    @Test
    fun registroInvalidoMuestraError() = runTest(dispatcher) {
        val repository = RegistroPizzeria()
        val viewModel = RegistroViewModel(repository)

        viewModel.registrarPedido(
            "Ana Pérez",
            "912345678",
            "Santiago",
            "ana@test.com",
            101
        )

        advanceUntilIdle()

        assertEquals(
            "La cantidad debe estar entre 1 y 100.",
            viewModel.error.value
        )

        assertEquals(0, repository.obtenerResumen().totalPedidos)
        assertFalse(viewModel.cargando.value == true)
    }

    @Test
    fun consultaViewModelCargaProductos() = runTest(dispatcher) {
        val repository = CatalogoProductosRepository()
        val viewModel = ConsultaViewModel(repository)

        viewModel.cargarProductos()

        advanceUntilIdle()

        assertEquals(1, viewModel.productos.value?.size)
        assertEquals(
            "Pepperoni",
            viewModel.productos.value?.first()?.nombre
        )
        assertEquals(null, viewModel.error.value)
        assertFalse(viewModel.cargando.value == true)
    }
}
