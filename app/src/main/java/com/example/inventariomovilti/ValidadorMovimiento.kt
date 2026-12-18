package com.example.inventariomovilti

object ValidadorMovimiento {

    fun validarProducto(producto: String): String {
        return if (producto.isBlank()) "Selecciona un producto de la lista" else ""
    }

    fun validarCantidad(cantidad: String): String {
        val numero = cantidad.toIntOrNull()
        return if (numero == null) {
            "Ingresa un numero valido"
        } else if (numero <= 0) {
            "La cantidad debe ser mayor a 0"
        } else {
            ""
        }
    }
}
