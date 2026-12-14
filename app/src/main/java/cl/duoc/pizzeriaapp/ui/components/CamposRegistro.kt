package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun CamposRegistro(
    nombre: String,
    onNombreChange: (String) -> Unit,
    telefono: String,
    onTelefonoChange: (String) -> Unit,
    direccion: String,
    onDireccionChange: (String) -> Unit,
    correo: String,
    onCorreoChange: (String) -> Unit,
    cantidad: String,
    onCantidadChange: (String) -> Unit,
    mostrarCantidad: Boolean = false
) {

    // Identificar los campos que el usuario modificó.
    var nombreEditado by rememberSaveable {
        mutableStateOf(false)
    }

    var telefonoEditado by rememberSaveable {
        mutableStateOf(false)
    }

    var cantidadEditada by rememberSaveable {
        mutableStateOf(false)
    }

    // Validaciones reactivas.
    val nombreInvalido =
        nombreEditado && nombre.isBlank()

    val telefonoInvalido =
        telefonoEditado && telefono.isBlank()

    val cantidadValida =
        cantidad.toIntOrNull()?.let {
            it in 1..100
        } ?: false

    val cantidadInvalida =
        mostrarCantidad &&
                cantidadEditada &&
                !cantidadValida

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombreEditado = true
                onNombreChange(it)
            },
            label = { Text("Nombre del cliente") },
            singleLine = true,
            isError = nombreInvalido,
            supportingText = if (nombreInvalido) {
                { Text("El nombre es obligatorio.") }
            } else null,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = telefono,
            onValueChange = {
                telefonoEditado = true
                onTelefonoChange(it)
            },
            label = { Text("Teléfono") },
            singleLine = true,
            isError = telefonoInvalido,
            supportingText = if (telefonoInvalido) {
                { Text("El teléfono es obligatorio.") }
            } else null,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = direccion,
            onValueChange = onDireccionChange,
            label = { Text("Dirección (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = correo,
            onValueChange = onCorreoChange,
            label = { Text("Correo (opcional)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (mostrarCantidad) {

            OutlinedTextField(
                value = cantidad,
                onValueChange = {
                    cantidadEditada = true
                    onCantidadChange(it)
                },
                label = {
                    Text("Cantidad de pizzas (1-100)")
                },
                singleLine = true,
                isError = cantidadInvalida,
                supportingText = if (cantidadInvalida) {
                    {
                        Text(
                            "Ingresa una cantidad entre 1 y 100."
                        )
                    }
                } else null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

