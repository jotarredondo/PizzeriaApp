package cl.duoc.pizzeriaapp.data

import cl.duoc.pizzeriaapp.data.models.Producto

interface ProductoRepository {
    fun obtenerProductos(): List<Producto>
}
