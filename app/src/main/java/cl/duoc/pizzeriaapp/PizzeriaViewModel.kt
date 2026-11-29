package cl.duoc.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import cl.duoc.pizzeriaapp.data.RegistroPizzeria
import cl.duoc.pizzeriaapp.data.ResumenPizzeria
import cl.duoc.pizzeriaapp.data.models.Cliente
import cl.duoc.pizzeriaapp.data.models.Pedido

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PizzeriaViewModel : ViewModel() {

    private val registro = RegistroPizzeria()

    private val _resumen = MutableLiveData(
        registro.obtenerResumen()
    )
    val resumen: LiveData<ResumenPizzeria> = _resumen

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    // Estado del indicador de progreso.
    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _mensajeCarga = MutableLiveData("Procesando...")
    val mensajeCarga: LiveData<String> = _mensajeCarga

    private fun ejecutarConProgreso(
        mensaje: String,
        operacion: () -> ResumenPizzeria
    ) {
        if (_cargando.value == true) return

        viewModelScope.launch {
            _cargando.value = true
            _mensajeCarga.value = mensaje

            try {
                // Simulación de procesamiento para la actividad.
                delay(1200)

                _resumen.value = operacion()
                _error.value = null

            } catch (e: IllegalArgumentException) {
                _error.value = e.message

            } finally {
                _cargando.value = false
            }
        }
    }

    fun registrarCliente(cliente: Cliente) {
        ejecutarConProgreso("Registrando cliente...") {
            registro.registrarCliente(cliente)
        }
    }

    fun registrarPedido(pedido: Pedido) {
        ejecutarConProgreso("Registrando pedido...") {
            registro.registrarPedido(pedido)
        }
    }

    fun registrarClienteFormulario(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String
    ) {
        ejecutarConProgreso("Registrando cliente...") {
            registro.registrarCliente(
                nombre, telefono, direccion, correo
            )
        }
    }

    fun registrarPedidoFormulario(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String,
        cantidad: Int
    ) {
        ejecutarConProgreso("Registrando pedido...") {
            registro.registrarPedido(
                nombre, telefono, direccion, correo, cantidad
            )
        }
    }

    fun cargarResumen() {
        ejecutarConProgreso("Generando resumen...") {
            registro.obtenerResumen()
        }
    }
}
