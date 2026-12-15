package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Logout

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPizzeria(
    seccionActual: String,
    onSeleccionar: (String) -> Unit
) {
    var desplegado by remember {
        mutableStateOf(false)
    }

    TopAppBar(
        title = {
            Text("PizzeriaApp · $seccionActual")
        },
        actions = {
            Box {
                IconButton(
                    onClick = { desplegado = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Abrir menú"
                    )
                }

                DropdownMenu(
                    expanded = desplegado,
                    onDismissRequest = {
                        desplegado = false
                    }
                ) {
                    val opciones: List<Pair<String, ImageVector>> =
                        listOf(
                            "Inicio" to Icons.Default.Home,
                            "Clientes" to Icons.Default.People,
                            "Productos" to Icons.Default.LocalPizza,
                            "Pedidos" to Icons.Default.ShoppingCart,
                            "Seguimiento" to Icons.Default.List
                        )

                    opciones.forEach { (titulo, icono) ->
                        DropdownMenuItem(
                            text = { Text(titulo) },
                            leadingIcon = {
                                Icon(
                                    imageVector = icono,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                desplegado = false
                                onSeleccionar(titulo)
                            }
                        )
                    }
                    HorizontalDivider()


                    DropdownMenuItem(
                        text = {
                            Text("Cerrar sesión")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            desplegado = false
                            onSeleccionar("Cerrar sesión")
                        }
                    )
                }
            }
        }
    )
}
