package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier

import cl.duoc.pizzeriaapp.data.ResumenPizzeria
import cl.duoc.pizzeriaapp.ui.components.CamposRegistro
import cl.duoc.pizzeriaapp.ui.components.ResumenPizzeriaCard

@Composable
fun RegistroScreen(
    seccionActual: String,
    resumen: ResumenPizzeria?,
    error: String?,
    onRegistrarCliente: (String, String, String, String) -> Unit,
    onRegistrarPedido: (String, String, String, String, Int) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var cantidadTexto by rememberSaveable { mutableStateOf("2") }

    var mensajeLocal by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val esPedido = seccionActual == "Pedidos"

    val datosClienteValidos =
        nombre.isNotBlank() && telefono.isNotBlank()

    val cantidadValida =
        cantidadTexto.toIntOrNull()?.let {
            it in 1..100
        } ?: false


    Text(
        text = if (esPedido) {
            "Registro de pedidos"
        } else {
            "Gestión de clientes"
        },
        style = MaterialTheme.typography.headlineSmall
    )

    CamposRegistro(
        nombre = nombre,
        onNombreChange = { nombre = it },
        telefono = telefono,
        onTelefonoChange = { telefono = it },
        direccion = direccion,
        onDireccionChange = { direccion = it },
        correo = correo,
        onCorreoChange = { correo = it },
        cantidad = cantidadTexto,
        onCantidadChange = { cantidadTexto = it },
        mostrarCantidad = esPedido
    )

    if (esPedido) {
        Button(
            enabled = datosClienteValidos && cantidadValida,
            onClick = {
                val cantidad = cantidadTexto.toIntOrNull()

                if (cantidad == null) {
                    mensajeLocal =
                        "Ingresa una cantidad numérica válida."
                } else {
                    onRegistrarPedido(
                        nombre,
                        telefono,
                        direccion,
                        correo,
                        cantidad
                    )
                    mensajeLocal = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar pedido")
        }

    } else {
        Button(
            enabled = datosClienteValidos,
            onClick = {
                onRegistrarCliente(
                    nombre,
                    telefono,
                    direccion,
                    correo
                )
                mensajeLocal = null
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar cliente")
        }
    }

    mensajeLocal?.let { mensaje ->
        Text(
            text = mensaje,
            color = MaterialTheme.colorScheme.error
        )
    }

    error?.let { mensaje ->
        Text(
            text = mensaje,
            color = MaterialTheme.colorScheme.error
        )
    }

    ResumenPizzeriaCard(
        totalClientes = resumen?.totalClientes ?: 0,
        totalPedidos = resumen?.totalPedidos ?: 0,
        ultimoCliente = resumen?.ultimoCliente ?: "Sin registros"
    )
}
