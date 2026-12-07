package cl.duoc.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

import cl.duoc.pizzeriaapp.data.ProductoRepository
import cl.duoc.pizzeriaapp.data.models.Producto

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

import cl.duoc.pizzeriaapp.data.ResumenPedido
import cl.duoc.pizzeriaapp.data.generarPedidoDemo

class ConsultaViewModel(
    private val repository: ProductoRepository
) : ViewModel() {

    val pedidoDemo: ResumenPedido = generarPedidoDemo()

    private val _productos =
        MutableLiveData<List<Producto>>(emptyList())

    val productos: LiveData<List<Producto>> = _productos

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun cargarProductos() {
        if (_cargando.value == true) return

        _cargando.value = true

        viewModelScope.launch {
            try {
                _productos.value = repository.obtenerProductos()
                _error.value = null

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _error.value =
                    "Error inesperado al consultar productos."

            } finally {
                _cargando.value = false
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    ConsultaViewModel(
                        PizzeriaContainer.productosRepository
                    )
                }
            }
    }
}
