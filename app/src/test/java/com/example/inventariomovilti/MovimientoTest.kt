package com.example.inventariomovilti

import com.example.inventariomovilti.model.DatosInvalidosException
import com.example.inventariomovilti.model.Entrada
import com.example.inventariomovilti.model.InventarioException
import com.example.inventariomovilti.model.Movimiento
import com.example.inventariomovilti.model.Salida
import com.example.inventariomovilti.model.StockInsuficienteException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class MovimientoTest {

    @Test
    fun entradaSumaStock() {
        val movimiento = Entrada(1, "Mouse", 5, "Compra")

        assertEquals(15, movimiento.aplicar(10))
    }

    @Test
    fun salidaRestaStock() {
        val movimiento = Salida(1, "Mouse", 4, "Venta")

        assertEquals(6, movimiento.aplicar(10))
    }

    @Test(expected = StockInsuficienteException::class)
    fun salidaConMasCantidadQueStockLanzaExcepcion() {
        Salida(1, "Mouse", 20, "Venta").aplicar(10)
    }

    @Test
    fun revertirEntradaRestaStock() {
        assertEquals(5, Entrada(1, "Mouse", 5, "").revertir(10))
    }

    @Test
    fun revertirSalidaSumaStock() {
        assertEquals(14, Salida(1, "Mouse", 4, "").revertir(10))
    }

    @Test(expected = StockInsuficienteException::class)
    fun revertirEntradaSinStockSuficienteLanzaExcepcion() {
        Entrada(1, "Mouse", 8, "").revertir(3)
    }

    @Test(expected = DatosInvalidosException::class)
    fun cantidadCeroLanzaExcepcion() {
        Entrada(1, "Mouse", 0, "")
    }

    @Test
    fun crearDevuelveLaClaseSegunElTipo() {
        val entrada = Movimiento.crear("Entrada", 1, "Mouse", 2, "", 7)
        val salida = Movimiento.crear("Salida", 1, "Mouse", 2, "")

        assertTrue(entrada is Entrada)
        assertTrue(salida is Salida)
        assertEquals("Entrada", entrada.tipo)
        assertEquals("Salida", salida.tipo)
        assertEquals(7L, entrada.id)
        assertNull(salida.id)
    }

    @Test(expected = DatosInvalidosException::class)
    fun crearConTipoInvalidoLanzaExcepcion() {
        Movimiento.crear("Traslado", 1, "Mouse", 2, "")
    }

    @Test
    fun copiarMantieneElTipoYCambiaLosDatos() {
        val original = Salida(3, "Teclado", 2, "Venta", 9)

        val copia = original.copiar(cantidad = 5, observacion = "Corregido")

        assertTrue(copia is Salida)
        assertEquals(5, copia.cantidad)
        assertEquals("Corregido", copia.observacion)
        assertEquals(9L, copia.id)
        assertEquals(3L, copia.productoId)

        val entrada = Entrada(3, "Teclado", 2, "", 1).copiar(id = 4)
        assertTrue(entrada is Entrada)
        assertEquals(4L, entrada.id)
    }

    @Test
    fun excepcionesPropiasHeredanDeInventarioException() {
        try {
            Salida(1, "Mouse", 20, "").aplicar(10)
            fail("Debia lanzar excepcion")
        } catch (e: InventarioException) {
            assertTrue(e is StockInsuficienteException)
            assertEquals(10, (e as StockInsuficienteException).disponible)
        }
    }
}
