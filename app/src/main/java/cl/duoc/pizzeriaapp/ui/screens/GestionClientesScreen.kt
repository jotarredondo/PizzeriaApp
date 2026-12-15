package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import cl.duoc.pizzeriaapp.data.models.Cliente
import cl.duoc.pizzeriaapp.ui.components.CamposRegistro

/**
 * EFT Semana 9.
 * Pantalla CRUD de clientes con búsqueda y confirmación
 * de eliminación.
 */
@Composable
fun GestionClientesScreen(
    clientes: List<Cliente>,
    versionClientes: Int,
    cargando: Boolean,
    error: String?,
    onRegistrarCliente: (String, String, String, String) -> Unit,
    onActualizarCliente: (
        String, String, String, String, String
    ) -> Unit,
    onEliminarCliente: (String) -> Unit
) {

    var nombre by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }

    var busqueda by rememberSaveable { mutableStateOf("") }

    var clienteEnEdicion by remember {
        mutableStateOf<Cliente?>(null)
    }

    var clienteParaEliminar by remember {
        mutableStateOf<Cliente?>(null)
    }

    var nombreEditado by remember { mutableStateOf("") }
    var telefonoEditado by remember { mutableStateOf("") }
    var direccionEditada by remember { mutableStateOf("") }
    var correoEditado by remember { mutableStateOf("") }

    val clientesFiltrados = remember(clientes, busqueda, versionClientes) {
        clientes.filter { cliente ->
            cliente.nombre.contains(
                busqueda.trim(),
                ignoreCase = true
            ) ||
                    cliente.contacto.contains(busqueda.trim()) ||
                    cliente.correo.contains(
                        busqueda.trim(),
                        ignoreCase = true
                    )
        }.sortedBy { it.nombre.lowercase() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            Text(
                text = "Gestión de clientes",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            Text(
                text = "Registrar nuevo cliente",
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            CamposRegistro(
                nombre = nombre,
                onNombreChange = { nombre = it },
                telefono = telefono,
                onTelefonoChange = { telefono = it },
                direccion = direccion,
                onDireccionChange = { direccion = it },
                correo = correo,
                onCorreoChange = { correo = it },
                cantidad = "1",
                onCantidadChange = {},
                mostrarCantidad = false
            )
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Button(
                    onClick = {
                        onRegistrarCliente(
                            nombre,
                            telefono,
                            direccion,
                            correo
                        )
                    },
                    enabled = !cargando &&
                            nombre.isNotBlank() &&
                            telefono.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Registrar cliente")
                }

                OutlinedButton(
                    onClick = {
                        nombre = ""
                        telefono = ""
                        direccion = ""
                        correo = ""
                    },
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Limpiar formulario")
                }
            }
        }

        error?.let { mensaje ->
            item {
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        item {
            HorizontalDivider()
        }

        item {
            Text(
                text = "Clientes registrados (${clientes.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = {
                    Text("Buscar cliente")
                },
                placeholder = {
                    Text("Nombre, teléfono o correo")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (clientesFiltrados.isEmpty()) {
            item {
                Text(
                    text = if (clientes.isEmpty()) {
                        "No hay clientes registrados."
                    } else {
                        "No se encontraron clientes."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        items(
            items = clientesFiltrados,
            key = { it.contacto }
        ) { cliente ->

            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = cliente.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text("Teléfono: ${cliente.contacto}")
                    Text("Dirección: ${cliente.direccion}")
                    Text("Correo: ${cliente.correo}")

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        OutlinedButton(
                            onClick = {
                                clienteEnEdicion = cliente
                                nombreEditado = cliente.nombre
                                telefonoEditado = cliente.contacto
                                direccionEditada = cliente.direccion
                                correoEditado = cliente.correo
                            },
                            enabled = !cargando,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Editar")
                        }

                        OutlinedButton(
                            onClick = {
                                clienteParaEliminar = cliente
                            },
                            enabled = !cargando,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }

    // Diálogo de edición.
    clienteEnEdicion?.let { cliente ->

        AlertDialog(
            onDismissRequest = {
                clienteEnEdicion = null
            },
            title = {
                Text("Editar cliente")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedTextField(
                        value = nombreEditado,
                        onValueChange = {
                            nombreEditado = it
                        },
                        label = { Text("Nombre") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = telefonoEditado,
                        onValueChange = {
                            telefonoEditado = it
                        },
                        label = { Text("Teléfono") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = direccionEditada,
                        onValueChange = {
                            direccionEditada = it
                        },
                        label = { Text("Dirección") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = correoEditado,
                        onValueChange = {
                            correoEditado = it
                        },
                        label = { Text("Correo") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onActualizarCliente(
                            cliente.contacto,
                            nombreEditado,
                            telefonoEditado,
                            direccionEditada,
                            correoEditado
                        )

                        clienteEnEdicion = null
                    },
                    enabled = !cargando &&
                            nombreEditado.isNotBlank() &&
                            telefonoEditado.isNotBlank()
                ) {
                    Text("Guardar cambios")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        clienteEnEdicion = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Confirmación antes de eliminar.
    clienteParaEliminar?.let { cliente ->

        AlertDialog(
            onDismissRequest = {
                clienteParaEliminar = null
            },
            title = {
                Text("Eliminar cliente")
            },
            text = {
                Text(
                    "¿Deseas eliminar a ${cliente.nombre}?\n\n" +
                            "No se pueden eliminar clientes " +
                            "que tengan pedidos asociados."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminarCliente(cliente.contacto)
                        clienteParaEliminar = null
                    },
                    enabled = !cargando
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        clienteParaEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
