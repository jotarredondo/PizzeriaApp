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
fun RecuperarContrasenaScreen(
    cargando: Boolean,
    error: String?,
    codigoRecuperacion: String?,
    onRecuperar: (String, String, String) -> Unit,
    onCodigoGuardado: () -> Unit,
    onVolver: () -> Unit
) {
    var correo by rememberSaveable {
        mutableStateOf("")
    }

    // No guardar datos sensibles en el estado persistente.
    var codigo by remember {
        mutableStateOf("")
    }

    var nuevaContrasena by remember {
        mutableStateOf("")
    }

    var confirmarContrasena by remember {
        mutableStateOf("")
    }

    val contrasenasCoinciden =
        nuevaContrasena == confirmarContrasena

    val formularioValido =
        correo.isNotBlank() &&
                codigo.isNotBlank() &&
                nuevaContrasena.length >= 8 &&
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
            text = "Recuperar contraseña",
            style = MaterialTheme.typography.headlineMedium
        )

        if (codigoRecuperacion != null) {

            Text(
                text = "Contraseña actualizada correctamente",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Tu código de recuperación anterior " +
                        "ya no es válido. Guarda este nuevo código."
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
                text = "Guarda el código en un lugar seguro. " +
                        "No lo compartas ni lo incluyas en capturas.",
                color = MaterialTheme.colorScheme.error
            )

            Button(
                onClick = onCodigoGuardado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ya guardé el nuevo código")
            }

        } else {

            Text(
                text = "Ingresa el correo del administrador, " +
                        "el código de recuperación y una nueva contraseña.",
                style = MaterialTheme.typography.bodyLarge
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
                value = codigo,
                onValueChange = { codigo = it },
                label = { Text("Código de recuperación") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = nuevaContrasena,
                onValueChange = {
                    nuevaContrasena = it
                },
                label = { Text("Nueva contraseña") },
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
                label = { Text("Confirmar nueva contraseña") },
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
                    onRecuperar(
                        correo.trim(),
                        codigo.trim(),
                        nuevaContrasena
                    )
                },
                enabled = formularioValido && !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (cargando) {
                        "Restableciendo..."
                    } else {
                        "Restablecer contraseña"
                    }
                )
            }

            OutlinedButton(
                onClick = onVolver,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver al inicio de sesión")
            }
        }
    }
}
