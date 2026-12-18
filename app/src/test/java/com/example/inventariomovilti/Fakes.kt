package com.example.inventariomovilti

import com.example.inventariomovilti.api.MovimientoApi
import com.example.inventariomovilti.api.MovimientoRemoto
import com.example.inventariomovilti.api.ProductoApi
import com.example.inventariomovilti.api.ProductoRemoto
import com.example.inventariomovilti.api.UsuarioApi
import com.example.inventariomovilti.api.UsuarioRemoto
import com.example.inventariomovilti.data.AlmacenLocal
import com.example.inventariomovilti.model.DatosInvalidosException
import com.example.inventariomovilti.model.Movimiento
import com.example.inventariomovilti.model.Producto
import java.io.IOException

// Clases falsas que reemplazan al telefono y a los microservicios en las pruebas

class AlmacenFalso : AlmacenLocal {
    var productos: List<Producto> = emptyList()
    var movimientos: List<Movimiento> = emptyList()

    override fun guardarProductos(productos: List<Producto>) {
        this.productos = productos
    }

    override fun cargarProductos(): List<Producto> = productos

    override fun guardarMovimientos(movimientos: List<Movimiento>) {
        this.movimientos = movimientos
    }

    override fun cargarMovimientos(): List<Movimiento> = movimientos
}

class ProductoApiFalsa : ProductoApi {
    val datos = mutableListOf<ProductoRemoto>()
    var sinConexion = false
    private var siguienteId = 1L

    private fun revisarConexion() {
        if (sinConexion) throw IOException("Sin conexion")
    }

    fun agregar(nombre: String, stock: Int, minimo: Int): ProductoRemoto {
        val producto = ProductoRemoto(siguienteId++, nombre, stock, minimo)
        datos.add(producto)
        return producto
    }

    override suspend fun obtenerProductos(): List<ProductoRemoto> {
        revisarConexion()
        return datos.toList()
    }

    override suspend fun crearProducto(producto: ProductoRemoto): ProductoRemoto {
        revisarConexion()
        return agregar(producto.nombre, producto.stock, producto.minimo)
    }

    override suspend fun actualizarProducto(id: Long, producto: ProductoRemoto): ProductoRemoto {
        revisarConexion()
        val nuevo = producto.copy(id = id)
        datos.replaceAll { if (it.id == id) nuevo else it }
        return nuevo
    }

    override suspend fun eliminarProducto(id: Long) {
        revisarConexion()
        datos.removeAll { it.id == id }
    }
}

class MovimientoApiFalsa : MovimientoApi {
    val datos = mutableListOf<MovimientoRemoto>()
    var sinConexion = false
    private var siguienteId = 1L

    private fun revisarConexion() {
        if (sinConexion) throw IOException("Sin conexion")
    }

    override suspend fun obtenerMovimientos(): List<MovimientoRemoto> {
        revisarConexion()
        return datos.toList()
    }

    override suspend fun crearMovimiento(movimiento: MovimientoRemoto): MovimientoRemoto {
        revisarConexion()
        val nuevo = movimiento.copy(id = siguienteId++)
        datos.add(nuevo)
        return nuevo
    }

    override suspend fun actualizarMovimiento(id: Long, movimiento: MovimientoRemoto): MovimientoRemoto {
        revisarConexion()
        val nuevo = movimiento.copy(id = id)
        datos.replaceAll { if (it.id == id) nuevo else it }
        return nuevo
    }

    override suspend fun eliminarMovimiento(id: Long) {
        revisarConexion()
        datos.removeAll { it.id == id }
    }
}

class UsuarioApiFalsa : UsuarioApi {
    val datos = mutableListOf<UsuarioRemoto>()
    var sinConexion = false
    private var siguienteId = 1L

    private fun revisarConexion() {
        if (sinConexion) throw IOException("Sin conexion")
    }

    fun agregar(nombre: String, correo: String, rol: String, clave: String): UsuarioRemoto {
        val usuario = UsuarioRemoto(siguienteId++, nombre, correo, rol, "", clave)
        datos.add(usuario)
        return usuario
    }

    override suspend fun obtenerUsuarios(): List<UsuarioRemoto> {
        revisarConexion()
        return datos.toList()
    }

    override suspend fun crearUsuario(usuario: UsuarioRemoto): UsuarioRemoto {
        revisarConexion()
        return agregar(usuario.nombre, usuario.correo, usuario.rol, usuario.clave.orEmpty())
    }

    override suspend fun actualizarUsuario(id: Long, usuario: UsuarioRemoto): UsuarioRemoto {
        revisarConexion()
        val nuevo = usuario.copy(id = id)
        datos.replaceAll { if (it.id == id) nuevo else it }
        return nuevo
    }

    override suspend fun eliminarUsuario(id: Long) {
        revisarConexion()
        datos.removeAll { it.id == id }
    }

    override suspend fun login(datos: UsuarioRemoto): UsuarioRemoto {
        revisarConexion()
        return this.datos.find { it.correo == datos.correo && it.clave == datos.clave }
            ?: throw DatosInvalidosException("Correo o clave incorrectos")
    }

    override suspend fun recuperarClave(datos: UsuarioRemoto): UsuarioRemoto {
        revisarConexion()
        val usuario = this.datos.find { it.correo == datos.correo }
            ?: throw DatosInvalidosException("No se encontro el usuario")
        val nuevo = usuario.copy(clave = datos.clave)
        this.datos.replaceAll { if (it.id == usuario.id) nuevo else it }
        return nuevo
    }
}

// Agrega un movimiento directo en el servidor falso (como si ya existiera)
fun MovimientoApiFalsa.crearMovimientoDirecto(productoId: Long) {
    datos.add(
        com.example.inventariomovilti.api.MovimientoRemoto(
            id = 100, productoId = productoId, tipo = "Entrada", cantidad = 3, observacion = "Inicial"
        )
    )
}
