package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import cl.duoc.pizzeriaapp.R
import cl.duoc.pizzeriaapp.data.ResumenPizzeria
import cl.duoc.pizzeriaapp.ui.components.ResumenPizzeriaCard

@Composable
fun InicioScreen(
    resumen: ResumenPizzeria?,
    error: String?,
    onActualizarResumen: () -> Unit,
    onNavegar: (String) -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Image(
            painter = painterResource(R.drawable.logo_pizzeria),
            contentDescription = "Logotipo de PizzeriaApp",
            modifier = Modifier.size(120.dp)
        )

        Text(
            text = "Bienvenido a PizzeriaApp",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Gestiona clientes, registra pedidos y " +
                    "consulta su estado de entrega.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        HorizontalDivider()

        Text(
            text = "Gestión de la pizzería",
            style = MaterialTheme.typography.titleLarge
        )

        Button(
            onClick = { onNavegar("Clientes") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Gestionar clientes")
        }

        Button(
            onClick = { onNavegar("Pedidos") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar pedidos")
        }

        OutlinedButton(
            onClick = { onNavegar("Seguimiento") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Repartidores / Seguimiento")
        }

        HorizontalDivider()

        Text(
            text = "Resumen de actividad",
            style = MaterialTheme.typography.titleLarge
        )

        ResumenPizzeriaCard(
            totalClientes = resumen?.totalClientes ?: 0,
            totalPedidos = resumen?.totalPedidos ?: 0,
            ultimoCliente = resumen?.ultimoCliente ?: "Sin registros"
        )

        OutlinedButton(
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
}
