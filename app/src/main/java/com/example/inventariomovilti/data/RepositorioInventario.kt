package com.example.inventariomovilti.data

import com.example.inventariomovilti.api.MovimientoApi
import com.example.inventariomovilti.api.MovimientoRemoto
import com.example.inventariomovilti.api.ProductoApi
import com.example.inventariomovilti.api.ProductoRemoto
import com.example.inventariomovilti.api.UsuarioApi
import com.example.inventariomovilti.api.UsuarioRemoto
import com.example.inventariomovilti.model.DatosInvalidosException
import com.example.inventariomovilti.model.InventarioException
import com.example.inventariomovilti.model.Movimiento
import com.example.inventariomovilti.model.Producto

// Junta los datos del telefono (AlmacenLocal) con los de los microservicios (Retrofit)
class RepositorioInventario(
    private val local: AlmacenLocal,
    private val productoApi: ProductoApi,
    private val movimientoApi: MovimientoApi,
    private val usuarioApi: UsuarioApi
) {

    // ---------- Datos locales ----------

    fun productosLocales(): List<Producto> = local.cargarProductos()

    fun movimientosLocales(): List<Movimiento> = local.cargarMovimientos()

    fun guardarLocal(productos: List<Producto>, movimientos: List<Movimiento>) {
        local.guardarProductos(productos)
        local.guardarMovimientos(movimientos)
    }

    // ---------- Productos ----------

    // La foto solo existe en el telefono, por eso se copia desde la lista actual
    suspend fun sincronizarProductos(actuales: List<Producto>): List<Producto> {
        val fotos = actuales.associate { it.id to it.foto }

        return productoApi.obtenerProductos().map {
            Producto(
                nombre = it.nombre,
                stock = it.stock,
                minimo = it.minimo,
                foto = fotos[it.id] ?: "",
                id = it.id
            )
        }
    }

    suspend fun crearProducto(producto: Producto): Producto {
        val remoto = productoApi.crearProducto(
            ProductoRemoto(
                nombre = producto.nombre,
                stock = producto.stock,
                minimo = producto.minimo
            )
        )
        return producto.copy(id = remoto.id)
    }

    suspend fun actualizarProducto(producto: Producto) {
        val id = producto.id ?: throw DatosInvalidosException("El producto no esta guardado en el servidor")

        productoApi.actualizarProducto(
            id,
            ProductoRemoto(id, producto.nombre, producto.stock, producto.minimo)
        )
    }

    suspend fun eliminarProducto(producto: Producto) {
        val id = producto.id ?: throw DatosInvalidosException("El producto no esta guardado en el servidor")
        productoApi.eliminarProducto(id)
    }

    // ---------- Movimientos ----------

    suspend fun obtenerMovimientos(productos: List<Producto>): List<Movimiento> {
        val lista = mutableListOf<Movimiento>()

        movimientoApi.obtenerMovimientos().forEach { remoto ->
            val nombre = productos.find { it.id == remoto.productoId }?.nombre
                ?: "Producto ${remoto.productoId}"

            try {
                lista.add(
                    Movimiento.crear(
                        remoto.tipo,
                        remoto.productoId,
                        nombre,
                        remoto.cantidad,
                        remoto.observacion,
                        remoto.id
                    )
                )
            } catch (e: InventarioException) {
                // Si un movimiento viene con datos malos se ignora
            }
        }

        return lista
    }

    suspend fun crearMovimiento(movimiento: Movimiento): Movimiento {
        val remoto = movimientoApi.crearMovimiento(aRemoto(movimiento))
        return movimiento.copiar(id = remoto.id)
    }

    suspend fun actualizarMovimiento(movimiento: Movimiento) {
        val id = movimiento.id ?: throw DatosInvalidosException("El movimiento no esta guardado en el servidor")
        movimientoApi.actualizarMovimiento(id, aRemoto(movimiento))
    }

    suspend fun eliminarMovimiento(movimiento: Movimiento) {
        val id = movimiento.id ?: throw DatosInvalidosException("El movimiento no esta guardado en el servidor")
        movimientoApi.eliminarMovimiento(id)
    }

    private fun aRemoto(movimiento: Movimiento): MovimientoRemoto {
        return MovimientoRemoto(
            id = movimiento.id,
            productoId = movimiento.productoId,
            tipo = movimiento.tipo,
            cantidad = movimiento.cantidad,
            observacion = movimiento.observacion
        )
    }

    // ---------- Usuarios ----------

    suspend fun obtenerUsuarios(): List<UsuarioRemoto> = usuarioApi.obtenerUsuarios()

    suspend fun crearUsuario(usuario: UsuarioRemoto): UsuarioRemoto = usuarioApi.crearUsuario(usuario)

    suspend fun actualizarUsuario(usuario: UsuarioRemoto): UsuarioRemoto {
        val id = usuario.id ?: throw DatosInvalidosException("El usuario no tiene id")
        return usuarioApi.actualizarUsuario(id, usuario)
    }

    suspend fun eliminarUsuario(id: Long) = usuarioApi.eliminarUsuario(id)

    suspend fun login(correo: String, clave: String): UsuarioRemoto {
        return usuarioApi.login(
            UsuarioRemoto(nombre = "", correo = correo, rol = "", clave = clave)
        )
    }

    suspend fun recuperarClave(correo: String, clave: String): UsuarioRemoto {
        return usuarioApi.recuperarClave(
            UsuarioRemoto(nombre = "", correo = correo, rol = "", clave = clave)
        )
    }
}
