package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ResumenPizzeriaCard(
    totalClientes: Int,
    totalPedidos: Int,
    ultimoCliente: String
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "RESUMEN DE LA PIZZERÍA",
                style = MaterialTheme.typography.titleMedium
            )

            Text("Clientes registrados: $totalClientes")
            Text("Pedidos realizados: $totalPedidos")
            Text("Último cliente: $ultimoCliente")
        }
    }
}
