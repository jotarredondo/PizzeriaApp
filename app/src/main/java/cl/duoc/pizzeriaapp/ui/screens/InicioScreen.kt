package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign

import cl.duoc.pizzeriaapp.data.ResumenPizzeria
import cl.duoc.pizzeriaapp.ui.components.ResumenPizzeriaCard

@Composable
fun InicioScreen(
    resumen: ResumenPizzeria?,
    error: String?,
    onActualizarResumen: () -> Unit
) {
    Text(
        text = "Bienvenidos a la mejor pizzería de la ciudad",
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )

    ResumenPizzeriaCard(
        totalClientes = resumen?.totalClientes ?: 0,
        totalPedidos = resumen?.totalPedidos ?: 0,
        ultimoCliente = resumen?.ultimoCliente ?: "Sin registros"
    )

    Button(
        onClick = onActualizarResumen,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Actualizar resumen")
    }

    error?.let { mensaje ->
        Text(
            text = mensaje,
            color = MaterialTheme.colorScheme.error
        )
    }
}
