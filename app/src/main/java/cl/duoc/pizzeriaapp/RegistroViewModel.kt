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
import cl.duoc.pizzeriaapp.data.models.Cliente
import cl.duoc.pizzeriaapp.data.ConfiguracionPedido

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

    // EFT: lista observable de clientes.
    private val _clientes = MutableLiveData<List<Cliente>>(
        repository.obtenerClientes()
    )

    val clientes: LiveData<List<Cliente>> = _clientes
    private val _versionClientes = MutableLiveData(0)
    val versionClientes: LiveData<Int> = _versionClientes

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
                // Refrescar los datos después de cada operación.
                _clientes.value = repository.obtenerClientes()

                // Forzar actualización visual incluso cuando
                // Cliente.equals() considera iguales los registros.
                _versionClientes.value = (_versionClientes.value ?: 0) + 1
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


    /**
     * EFT: consultar clientes registrados.
     */
    fun cargarClientes() {
        try {
            _clientes.value = repository.obtenerClientes()
            _versionClientes.value = (_versionClientes.value ?: 0) + 1
            _error.value = null

        } catch (e: Exception) {
            _error.value =
                "No se pudo consultar la lista de clientes."
        }
    }

    /**
     * EFT: actualizar los datos de un cliente.
     */
    fun actualizarCliente(
        telefonoActual: String,
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String
    ) {
        ejecutarRegistro("Actualizando cliente...") {
            repository.actualizarCliente(
                telefonoActual = telefonoActual,
                nombre = nombre,
                telefono = telefono,
                direccion = direccion,
                correo = correo
            )
        }
    }

    /**
     * EFT: eliminar un cliente sin pedidos asociados.
     */
    fun eliminarCliente(telefono: String) {
        ejecutarRegistro("Eliminando cliente...") {
            repository.eliminarCliente(telefono)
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

    /**
     * EFT: CREATE - Registrar un pedido personalizado.
     */
    fun crearPedidoPersonalizado(
        nombre: String,
        telefono: String,
        direccion: String,
        correo: String,
        configuracion: ConfiguracionPedido
    ) {
        ejecutarRegistro("Registrando pedido...") {

            repository.crearPedidoPersonalizado(
                nombre = nombre,
                telefono = telefono,
                direccion = direccion,
                correo = correo,
                configuracion = configuracion
            )

            repository.obtenerResumen()
        }
    }

    /**
     * EFT: UPDATE - Modificar los detalles
     * de un pedido pendiente.
     */
    fun actualizarPedido(
        idPedido: Int,
        configuracion: ConfiguracionPedido
    ) {
        ejecutarRegistro("Actualizando pedido...") {

            repository.actualizarPedido(
                idPedido = idPedido,
                configuracion = configuracion
            )

            repository.obtenerResumen()
        }
    }

    /**
     * EFT: DELETE - Eliminar un pedido pendiente.
     */
    fun eliminarPedido(idPedido: Int) {

        ejecutarRegistro("Eliminando pedido...") {

            repository.eliminarPedido(idPedido)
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


    /**
     * EFT: asignar repartidor y actualizar
     * la lista observable de pedidos.
     */
    fun asignarRepartidor(
        idPedido: Int,
        nombreRepartidor: String
    ) {
        ejecutarRegistro("Asignando repartidor...") {

            repository.asignarRepartidor(
                idPedido,
                nombreRepartidor
            )

            repository.obtenerResumen()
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

    /**
     * EFT: consulta de solo lectura para clientes.
     */
    fun consultarPedidoCliente(
        idPedido: Int,
        telefono: String
    ): PedidoResumen? {
        return repository.consultarPedidoCliente(
            idPedido,
            telefono
        )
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
