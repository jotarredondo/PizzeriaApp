package cl.duoc.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import cl.duoc.pizzeriaapp.data.RegistroPizzeria
import cl.duoc.pizzeriaapp.data.ResumenPizzeria

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import cl.duoc.pizzeriaapp.data.PizzeriaRepository
import kotlinx.coroutines.CancellationException

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

class PizzeriaViewModel(
    private val registro: PizzeriaRepository) : ViewModel() {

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
                // Simulación de procesamiento de la semana 6.
                delay(1200)

                _resumen.value = operacion()
                _error.value = null

            } catch (e: CancellationException) {
                // Respetar la cancelación de la corrutina.
                throw e

            } catch (e: IllegalArgumentException) {
                // Mostrar errores de validación.
                _error.value = e.message

            } catch (e: Exception) {
                // Evitar mostrar detalles técnicos al usuario.
                _error.value =
                    "Error inesperado al procesar la operación."

            } finally {
                // Desactivar el indicador incluso ante un error.
                _cargando.value = false
            }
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

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                PizzeriaViewModel(
                    PizzeriaContainer.repository
                )
            }
        }
    }

}
