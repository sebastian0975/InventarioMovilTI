package com.example.inventariomovilti

import org.junit.Test
import org.junit.Assert.*

class ExampleUnitTest {

    @Test
    fun productoValido() {
        val errores = ValidadorProducto.validar(
            "Notebook",
            "10",
            "3",
            emptyList()
        )

        assertTrue(errores.esValido)
    }

    @Test
    fun nombreVacio() {
        val errores = ValidadorProducto.validar(
            "",
            "10",
            "3",
            emptyList()
        )

        assertFalse(errores.esValido)
    }

    @Test
    fun stockNegativo() {
        val errores = ValidadorProducto.validar(
            "Notebook",
            "-5",
            "3",
            emptyList()
        )

        assertFalse(errores.esValido)
    }

    @Test
    fun productoDuplicado() {
        val errores = ValidadorProducto.validar(
            "Notebook",
            "10",
            "3",
            listOf("Notebook")
        )

        assertFalse(errores.esValido)
    }
}