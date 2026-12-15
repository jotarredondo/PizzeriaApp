package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun RegistroAdministradorScreen(
    cargando: Boolean,
    error: String?,
    codigoRecuperacion: String?,
    onRegistrar: (String, String) -> Unit,
    onCodigoGuardado: () -> Unit
) {

    var correo by rememberSaveable {
        mutableStateOf("")
    }

    // No conservar las contraseñas en el estado guardado.
    var contrasena by remember {
        mutableStateOf("")
    }

    var confirmarContrasena by remember {
        mutableStateOf("")
    }

    val contrasenaValida = contrasena.length >= 8

    val contrasenasCoinciden =
        contrasena == confirmarContrasena

    val formularioValido =
        correo.isNotBlank() &&
                contrasenaValida &&
                contrasenasCoinciden

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "PizzeriaApp",
            style = MaterialTheme.typography.headlineLarge
        )

        if (codigoRecuperacion != null) {

            Text(
                text = "Cuenta creada correctamente",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Guarda este código de recuperación. " +
                        "Lo necesitarás si olvidas tu contraseña."
            )

            OutlinedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                SelectionContainer {
                    Text(
                        text = codigoRecuperacion,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }

            Text(
                text = "Este código se muestra una sola vez. " +
                        "No lo compartas con otras personas.",
                color = MaterialTheme.colorScheme.error
            )

            Button(
                onClick = onCodigoGuardado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ya guardé el código")
            }

        } else {

            Text(
                text = "Crear cuenta de administrador",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Configura las credenciales " +
                        "para acceder a la gestión de la pizzería."
            )

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = contrasena,
                onValueChange = { contrasena = it },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation =
                    PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                supportingText = {
                    Text("Mínimo 8 caracteres.")
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmarContrasena,
                onValueChange = {
                    confirmarContrasena = it
                },
                label = { Text("Confirmar contraseña") },
                singleLine = true,
                visualTransformation =
                    PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                isError = confirmarContrasena.isNotEmpty() &&
                        !contrasenasCoinciden,
                supportingText = {
                    if (
                        confirmarContrasena.isNotEmpty() &&
                        !contrasenasCoinciden
                    ) {
                        Text("Las contraseñas no coinciden.")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            error?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    onRegistrar(
                        correo.trim(),
                        contrasena
                    )
                },
                enabled = formularioValido && !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (cargando) {
                        "Creando cuenta..."
                    } else {
                        "Crear cuenta"
                    }
                )
            }
        }
    }
}
