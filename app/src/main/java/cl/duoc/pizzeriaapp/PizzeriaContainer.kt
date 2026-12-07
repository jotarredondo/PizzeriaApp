package cl.duoc.pizzeriaapp

import cl.duoc.pizzeriaapp.data.PizzeriaRepository
import cl.duoc.pizzeriaapp.data.RegistroPizzeria
import cl.duoc.pizzeriaapp.data.ProductoRepository
import cl.duoc.pizzeriaapp.data.CatalogoProductosRepository

object PizzeriaContainer {

    val repository: PizzeriaRepository by lazy {
        RegistroPizzeria()
    }

    val productosRepository: ProductoRepository by lazy {
        CatalogoProductosRepository()
    }
}

