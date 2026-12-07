package cl.duoc.pizzeriaapp.data

import cl.duoc.pizzeriaapp.data.models.Producto
import cl.duoc.pizzeriaapp.data.models.Pizza

class CatalogoProductosRepository : ProductoRepository {

    override fun obtenerProductos(): List<Producto> {
        return listOf(
            Pizza(
                nombre = "Pepperoni",
                precio = 9990.0,
                ingredientes = mapOf(
                    "Masa" to 1,
                    "Salsa" to 1,
                    "Queso" to 2,
                    "Pepperoni" to 1
                )
            )
        )
    }
}
