package cl.duoc.pizzeriaapp.utils

object Validaciones {

    fun nombreClienteValido(nombre: String): Boolean {
        return nombre.trim().isNotEmpty()
    }

    fun telefonoValido(telefono: String): Boolean {
        return telefono.trim().isNotEmpty()
    }

    fun cantidadPizzasValida(cantidad: Int): Boolean {
        return cantidad in 1..100
    }

    fun normalizarNombre(nombre: String): String {
        return nombre.trim()
    }
}

