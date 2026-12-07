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

class MainViewModel(
    private val repository: PizzeriaRepository
) : ViewModel() {

    // Datos observables de la pantalla Inicio.
    private val _resumen = MutableLiveData(
        repository.obtenerResumen()
    )
    val resumen: LiveData<ResumenPizzeria> = _resumen

    // Estado de carga.
    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    // Mensajes de error.
    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    // Consultar y actualizar el resumen.
    fun cargarResumen() {
        if (_cargando.value == true) return

        viewModelScope.launch {
            _cargando.value = true

            try {
                // Simulación de carga para mantener la
                // funcionalidad implementada en semana 6.
                delay(1200)

                _resumen.value = repository.obtenerResumen()
                _error.value = null

            } catch (e: CancellationException) {
                throw e

            } catch (e: IllegalArgumentException) {
                _error.value = e.message

            } catch (e: Exception) {
                _error.value =
                    "Error inesperado al obtener el resumen."

            } finally {
                _cargando.value = false
            }
        }
    }

    fun actualizarResumen() {
        try {
            _resumen.value = repository.obtenerResumen()
            _error.value = null

        } catch (e: Exception) {
            _error.value =
                "Error inesperado al actualizar el resumen."
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    MainViewModel(
                        PizzeriaContainer.repository
                    )
                }
            }
    }
}
