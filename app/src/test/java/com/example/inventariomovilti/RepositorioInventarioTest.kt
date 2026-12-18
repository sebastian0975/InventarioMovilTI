package com.example.inventariomovilti

import com.example.inventariomovilti.api.UsuarioRemoto
import com.example.inventariomovilti.data.RepositorioInventario
import com.example.inventariomovilti.model.DatosInvalidosException
import com.example.inventariomovilti.model.Entrada
import com.example.inventariomovilti.model.Producto
import com.example.inventariomovilti.model.Salida
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class RepositorioInventarioTest {

    private lateinit var almacen: AlmacenFalso
    private lateinit var productoApi: ProductoApiFalsa
    private lateinit var movimientoApi: MovimientoApiFalsa
    private lateinit var usuarioApi: UsuarioApiFalsa
    private lateinit var repositorio: RepositorioInventario

    @Before
    fun preparar() {
        almacen = AlmacenFalso()
        productoApi = ProductoApiFalsa()
        movimientoApi = MovimientoApiFalsa()
        usuarioApi = UsuarioApiFalsa()
        repositorio = RepositorioInventario(almacen, productoApi, movimientoApi, usuarioApi)
    }

    @Test
    fun guardaYCargaDatosLocales() {
        val productos = listOf(Producto("Mouse", 5, 2, "foto.jpg", 1))
        val movimientos = listOf(Entrada(1, "Mouse", 3, "Compra", 1))

        repositorio.guardarLocal(productos, movimientos)

        assertEquals(productos, repositorio.productosLocales())
        assertEquals(1, repositorio.movimientosLocales().size)
    }

    @Test
    fun sincronizarConservaLaFotoLocal() = runBlocking {
        productoApi.agregar("Mouse", 10, 2)
        productoApi.agregar("Teclado", 4, 1)
        val actuales = listOf(Producto("Mouse", 10, 2, "/ruta/mouse.jpg", 1))

        val lista = repositorio.sincronizarProductos(actuales)

        assertEquals(2, lista.size)
        assertEquals("/ruta/mouse.jpg", lista[0].foto)
        assertEquals("", lista[1].foto)
    }

    @Test(expected = IOException::class)
    fun sincronizarSinConexionLanzaIOException() {
        productoApi.sinConexion = true

        runBlocking { repositorio.sincronizarProductos(emptyList()) }
    }

    @Test
    fun crearProductoDevuelveElIdDelServidor() = runBlocking {
        val creado = repositorio.crearProducto(Producto("Monitor", 3, 1, "foto.jpg"))

        assertNotNull(creado.id)
        assertEquals("foto.jpg", creado.foto)
        assertEquals(1, productoApi.datos.size)
    }

    @Test
    fun actualizarYEliminarProducto() = runBlocking {
        val creado = repositorio.crearProducto(Producto("Monitor", 3, 1))

        repositorio.actualizarProducto(creado.copy(stock = 8))
        assertEquals(8, productoApi.datos[0].stock)

        repositorio.eliminarProducto(creado)
        assertTrue(productoApi.datos.isEmpty())
    }

    @Test(expected = DatosInvalidosException::class)
    fun actualizarProductoSinIdLanzaExcepcion() {
        runBlocking { repositorio.actualizarProducto(Producto("Monitor", 3, 1)) }
    }

    @Test(expected = DatosInvalidosException::class)
    fun eliminarProductoSinIdLanzaExcepcion() {
        runBlocking { repositorio.eliminarProducto(Producto("Monitor", 3, 1)) }
    }

    @Test
    fun crearYObtenerMovimientos() = runBlocking {
        val guardado = repositorio.crearMovimiento(Salida(1, "Mouse", 2, "Venta"))
        assertNotNull(guardado.id)

        val productos = listOf(Producto("Mouse", 8, 2, "", 1))
        val lista = repositorio.obtenerMovimientos(productos)

        assertEquals(1, lista.size)
        assertEquals("Mouse", lista[0].producto)
        assertEquals("Salida", lista[0].tipo)
    }

    @Test
    fun movimientoDeProductoDesconocidoUsaNombreGenerico() = runBlocking {
        repositorio.crearMovimiento(Entrada(9, "X", 1, ""))

        val lista = repositorio.obtenerMovimientos(emptyList())

        assertEquals("Producto 9", lista[0].producto)
    }

    @Test
    fun movimientosConDatosMalosSeIgnoran() = runBlocking {
        movimientoApi.datos.add(
            com.example.inventariomovilti.api.MovimientoRemoto(1, 1, "Raro", 3, "")
        )
        movimientoApi.datos.add(
            com.example.inventariomovilti.api.MovimientoRemoto(2, 1, "Entrada", 0, "")
        )
        movimientoApi.datos.add(
            com.example.inventariomovilti.api.MovimientoRemoto(3, 1, "Entrada", 4, "ok")
        )

        val lista = repositorio.obtenerMovimientos(emptyList())

        assertEquals(1, lista.size)
        assertEquals(3L, lista[0].id)
    }

    @Test
    fun actualizarYEliminarMovimiento() = runBlocking {
        val guardado = repositorio.crearMovimiento(Entrada(1, "Mouse", 2, "Compra"))

        repositorio.actualizarMovimiento(guardado.copiar(cantidad = 7))
        assertEquals(7, movimientoApi.datos[0].cantidad)

        repositorio.eliminarMovimiento(guardado)
        assertTrue(movimientoApi.datos.isEmpty())
    }

    @Test(expected = DatosInvalidosException::class)
    fun actualizarMovimientoSinIdLanzaExcepcion() {
        runBlocking { repositorio.actualizarMovimiento(Entrada(1, "Mouse", 2, "")) }
    }

    @Test(expected = DatosInvalidosException::class)
    fun eliminarMovimientoSinIdLanzaExcepcion() {
        runBlocking { repositorio.eliminarMovimiento(Entrada(1, "Mouse", 2, "")) }
    }

    @Test
    fun crudDeUsuarios() = runBlocking {
        val creado = repositorio.crearUsuario(
            UsuarioRemoto(nombre = "Ana", correo = "ana@correo.cl", rol = "ADMIN", clave = "123456")
        )
        assertEquals(1, repositorio.obtenerUsuarios().size)

        repositorio.actualizarUsuario(creado.copy(nombre = "Ana Maria"))
        assertEquals("Ana Maria", repositorio.obtenerUsuarios()[0].nombre)

        repositorio.eliminarUsuario(creado.id!!)
        assertTrue(repositorio.obtenerUsuarios().isEmpty())
    }

    @Test(expected = DatosInvalidosException::class)
    fun actualizarUsuarioSinIdLanzaExcepcion() {
        runBlocking {
            repositorio.actualizarUsuario(UsuarioRemoto(nombre = "Ana", correo = "a@a.cl", rol = "ADMIN"))
        }
    }

    @Test
    fun loginYRecuperarClave() = runBlocking {
        usuarioApi.agregar("Ana", "ana@correo.cl", "ADMIN", "123456")

        assertEquals("Ana", repositorio.login("ana@correo.cl", "123456").nombre)

        repositorio.recuperarClave("ana@correo.cl", "nueva123")

        assertEquals("Ana", repositorio.login("ana@correo.cl", "nueva123").nombre)
    }

    @Test(expected = DatosInvalidosException::class)
    fun loginConClaveIncorrectaFalla() {
        usuarioApi.agregar("Ana", "ana@correo.cl", "ADMIN", "123456")

        runBlocking { repositorio.login("ana@correo.cl", "mala") }
    }
}
