package cl.duoc.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

import cl.duoc.pizzeriaapp.data.PizzeriaRepository
import cl.duoc.pizzeriaapp.data.ResumenPizzeria

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import cl.duoc.pizzeriaapp.data.PedidoResumen
import cl.duoc.pizzeriaapp.data.models.EstadoPedido

class RegistroViewModel(
    private val repository: PizzeriaRepository
) : ViewModel() {

    // Resumen actualizado después de cada registro.
    private val _resumen = MutableLiveData(
        repository.obtenerResumen()
    )
    val resumen: LiveData<ResumenPizzeria> = _resumen


    private val _pedidos = MutableLiveData<List<PedidoResumen>>(
        repository.obtenerPedidos()
    )

    val pedidos: LiveData<List<PedidoResumen>> = _pedidos


    // Estado de procesamiento.
    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _mensajeCarga = MutableLiveData("Procesando...")
    val mensajeCarga: LiveData<String> = _mensajeCarga

    // Manejo de errores.
    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error


    private val _avisoPedido =
        MutableLiveData<PedidoResumen?>(null)

    val avisoPedido: LiveData<PedidoResumen?> = _avisoPedido

    fun consumirAvisoPedido() {
        _avisoPedido.value = null
    }


    private fun ejecutarRegistro(
        mensaje: String,
        operacion: () -> ResumenPizzeria
    ) {
        if (_cargando.value == true) return

        _cargando.value = true
        _mensajeCarga.value = mensaje
        _error.value = null

        viewModelScope.launch {
            try {
                // Simulación de procesamiento de la semana 6.
                delay(1200)

                _resumen.value = operacion()
                _pedidos.value = repository.obtenerPedidos()

            } catch (e: CancellationException) {
                throw e

            } catch (e: IllegalArgumentException) {
                _error.value = e.message

            } catch (e: Exception) {
                _error.value =
                    "Error inesperado al registrar los datos."

            } finally {
                _cargando.value = false
            }
        }
    }

    fun registrarCliente(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String
    ) {
        ejecutarRegistro("Registrando cliente...") {
            repository.registrarCliente(
                nombre, telefono, direccion, correo
            )
        }
    }

    fun registrarPedido(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String,
        cantidad: Int
    ) {
        ejecutarRegistro("Registrando pedido...") {
            repository.registrarPedido(
                nombre, telefono, direccion, correo, cantidad
            )
        }
    }


    fun cargarPedidos() {
        try {
            _pedidos.value = repository.obtenerPedidos()
            _error.value = null
        } catch (e: Exception) {
            _error.value = "Error al consultar los pedidos."
        }
    }


    fun avanzarEstadoPedido(idPedido: Int) {

        ejecutarRegistro("Actualizando estado del pedido...") {

            val pedidoActualizado =
                repository.avanzarEstadoPedido(idPedido)

            if (
                pedidoActualizado.estado == EstadoPedido.EN_CAMINO ||
                pedidoActualizado.estado == EstadoPedido.ENTREGADO
            ) {
                _avisoPedido.value = pedidoActualizado
            }

            repository.obtenerResumen()
        }
    }


    fun cancelarPedido(idPedido: Int) {
        ejecutarRegistro("Cancelando pedido...") {
            repository.cancelarPedido(idPedido)
            repository.obtenerResumen()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    RegistroViewModel(
                        PizzeriaContainer.repository
                    )
                }
            }
    }
}
