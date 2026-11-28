package com.example.inventariomovilti.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.inventariomovilti.ValidadorProducto
import com.example.inventariomovilti.ErroresProducto
import com.example.inventariomovilti.NotificadorStock
import com.example.inventariomovilti.api.RetrofitService
import com.example.inventariomovilti.api.ProductoRemoto
import com.example.inventariomovilti.api.MovimientoRetrofitService
import com.example.inventariomovilti.api.MovimientoRemoto
import com.example.inventariomovilti.api.UsuarioRetrofitService
import com.example.inventariomovilti.api.UsuarioRemoto
import com.example.inventariomovilti.data.RepositorioInventario
import com.example.inventariomovilti.model.Producto
import com.example.inventariomovilti.model.Movimiento
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class InventarioViewModel : ViewModel() {

    var productos by mutableStateOf<List<Producto>>(emptyList())
        private set

    var movimientos by mutableStateOf<List<Movimiento>>(emptyList())
        private set

    var usuarios by mutableStateOf<List<UsuarioRemoto>>(emptyList())
        private set

    private var contexto: Context? = null

    fun iniciar(context: Context) {
        contexto = context.applicationContext

        productos = RepositorioInventario.cargar(contexto!!)
        movimientos = RepositorioInventario.cargarMovimientos(contexto!!)

        cargarMovimientosRemotos()
        cargarUsuariosRemotos()

        RetrofitService.api.obtenerProductos().enqueue(
            object : Callback<List<ProductoRemoto>> {

                override fun onResponse(
                    call: Call<List<ProductoRemoto>>,
                    response: Response<List<ProductoRemoto>>
                ) {
                    if (response.isSuccessful) {
                        productos = response.body().orEmpty().map {
                            Producto(
                                nombre = it.nombre,
                                stock = it.stock,
                                minimo = it.minimo,
                                id = it.id
                            )
                        }

                        guardar()
                        Log.d("INVENTARIO_API", "Productos recibidos")
                    }
                }

                override fun onFailure(
                    call: Call<List<ProductoRemoto>>,
                    t: Throwable
                ) {
                    Log.e("INVENTARIO_API", "Error productos", t)
                }
            }
        )
    }

    fun validarProducto(
        nombre: String,
        stock: String,
        minimo: String
    ): ErroresProducto {
        return ValidadorProducto.validar(
            nombre,
            stock,
            minimo,
            productos.map { it.nombre }
        )
    }

    fun registrarProducto(producto: Producto): Boolean {
        val errores = validarProducto(
            producto.nombre,
            producto.stock.toString(),
            producto.minimo.toString()
        )

        if (!errores.esValido) return false

        val nuevo = producto.copy(nombre = producto.nombre.trim())

        productos = productos + nuevo
        guardar()

        val remoto = ProductoRemoto(
            nombre = nuevo.nombre,
            stock = nuevo.stock,
            minimo = nuevo.minimo
        )

        RetrofitService.api.crearProducto(remoto).enqueue(
            object : Callback<ProductoRemoto> {

                override fun onResponse(
                    call: Call<ProductoRemoto>,
                    response: Response<ProductoRemoto>
                ) {
                    if (response.isSuccessful) {
                        val id = response.body()?.id

                        productos = productos.map {
                            if (it.nombre == nuevo.nombre) it.copy(id = id)
                            else it
                        }

                        guardar()
                    }
                }

                override fun onFailure(
                    call: Call<ProductoRemoto>,
                    t: Throwable
                ) {
                    Log.e("INVENTARIO_API", "Error al guardar producto", t)
                }
            }
        )

        if (nuevo.stock <= nuevo.minimo) {
            contexto?.let {
                NotificadorStock.avisar(it, nuevo.nombre)
            }
        }

        return true
    }

    fun registrarMovimiento(movimiento: Movimiento): Boolean {
        val producto = productos.find {
            it.nombre == movimiento.producto
        } ?: return false

        if (movimiento.cantidad <= 0) return false

        if (movimiento.tipo != "Entrada" &&
            movimiento.tipo != "Salida"
        ) return false

        if (movimiento.tipo == "Salida" &&
            producto.stock < movimiento.cantidad
        ) return false

        productos = productos.map {
            if (it.nombre == movimiento.producto) {
                val stockNuevo = if (movimiento.tipo == "Entrada") {
                    it.stock + movimiento.cantidad
                } else {
                    it.stock - movimiento.cantidad
                }

                it.copy(stock = stockNuevo)
            } else {
                it
            }
        }

        movimientos = movimientos + movimiento
        guardar()

        val actualizado = productos.find {
            it.nombre == movimiento.producto
        }

        if (actualizado != null &&
            actualizado.stock <= actualizado.minimo
        ) {
            contexto?.let {
                NotificadorStock.avisar(it, actualizado.nombre)
            }
        }

        val productoId = producto.id

        if (productoId != null && actualizado != null) {

            val remoto = MovimientoRemoto(
                productoId = productoId,
                tipo = movimiento.tipo,
                cantidad = movimiento.cantidad,
                observacion = movimiento.observacion
            )

            MovimientoRetrofitService.api.crearMovimiento(remoto).enqueue(
                object : Callback<MovimientoRemoto> {

                    override fun onResponse(
                        call: Call<MovimientoRemoto>,
                        response: Response<MovimientoRemoto>
                    ) {
                        Log.d(
                            "MOVIMIENTOS_API",
                            "Movimiento enviado: ${response.code()}"
                        )
                    }

                    override fun onFailure(
                        call: Call<MovimientoRemoto>,
                        t: Throwable
                    ) {
                        Log.e("MOVIMIENTOS_API", "Error movimiento", t)
                    }
                }
            )

            val productoActualizado = ProductoRemoto(
                id = productoId,
                nombre = actualizado.nombre,
                stock = actualizado.stock,
                minimo = actualizado.minimo
            )

            RetrofitService.api.actualizarProducto(
                productoId,
                productoActualizado
            ).enqueue(
                object : Callback<ProductoRemoto> {

                    override fun onResponse(
                        call: Call<ProductoRemoto>,
                        response: Response<ProductoRemoto>
                    ) {
                        Log.d(
                            "INVENTARIO_API",
                            "Stock actualizado: ${response.code()}"
                        )
                    }

                    override fun onFailure(
                        call: Call<ProductoRemoto>,
                        t: Throwable
                    ) {
                        Log.e("INVENTARIO_API", "Error actualizando stock", t)
                    }
                }
            )
        } else {
            Log.e("MOVIMIENTOS_API", "El producto todavía no tiene ID remoto")
        }

        return true
    }

    fun cargarMovimientosRemotos() {
        MovimientoRetrofitService.api.obtenerMovimientos().enqueue(
            object : Callback<List<MovimientoRemoto>> {

                override fun onResponse(
                    call: Call<List<MovimientoRemoto>>,
                    response: Response<List<MovimientoRemoto>>
                ) {
                    if (response.isSuccessful) {
                        movimientos = response.body().orEmpty().map { remoto ->
                            Movimiento(
                                producto = productos.find {
                                    it.id == remoto.productoId
                                }?.nombre ?: "Producto ${remoto.productoId}",
                                tipo = remoto.tipo,
                                cantidad = remoto.cantidad,
                                observacion = remoto.observacion
                            )
                        }

                        guardar()
                        Log.d("MOVIMIENTOS_API", "Movimientos recibidos")
                    }
                }

                override fun onFailure(
                    call: Call<List<MovimientoRemoto>>,
                    t: Throwable
                ) {
                    Log.e("MOVIMIENTOS_API", "Error consultando movimientos", t)
                }
            }
        )
    }

    fun cargarUsuariosRemotos() {
        UsuarioRetrofitService.api.obtenerUsuarios().enqueue(
            object : Callback<List<UsuarioRemoto>> {

                override fun onResponse(
                    call: Call<List<UsuarioRemoto>>,
                    response: Response<List<UsuarioRemoto>>
                ) {
                    if (response.isSuccessful) {
                        usuarios = response.body().orEmpty()
                        Log.d("USUARIOS_API", "Usuarios recibidos: ${usuarios.size}")
                    }
                }

                override fun onFailure(
                    call: Call<List<UsuarioRemoto>>,
                    t: Throwable
                ) {
                    Log.e("USUARIOS_API", "Error consultando usuarios", t)
                }
            }
        )
    }

    fun registrarUsuario(
        usuario: UsuarioRemoto,
        resultado: (Boolean) -> Unit
    ) {
        UsuarioRetrofitService.api.crearUsuario(usuario).enqueue(
            object : Callback<UsuarioRemoto> {

                override fun onResponse(
                    call: Call<UsuarioRemoto>,
                    response: Response<UsuarioRemoto>
                ) {
                    if (response.isSuccessful) {
                        cargarUsuariosRemotos()
                        resultado(true)
                    } else {
                        Log.e(
                            "USUARIOS_API",
                            "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}"
                        )
                        resultado(false)
                    }
                }

                override fun onFailure(
                    call: Call<UsuarioRemoto>,
                    t: Throwable
                ) {
                    Log.e("USUARIOS_API", "Error creando usuario", t)
                    resultado(false)
                }
            }
        )
    }

    fun actualizarUsuario(usuario: UsuarioRemoto) {
        val id = usuario.id ?: return

        UsuarioRetrofitService.api.actualizarUsuario(id, usuario).enqueue(
            object : Callback<UsuarioRemoto> {

                override fun onResponse(
                    call: Call<UsuarioRemoto>,
                    response: Response<UsuarioRemoto>
                ) {
                    if (response.isSuccessful) {
                        cargarUsuariosRemotos()
                    }
                }

                override fun onFailure(
                    call: Call<UsuarioRemoto>,
                    t: Throwable
                ) {
                    Log.e("USUARIOS_API", "Error actualizando usuario", t)
                }
            }
        )
    }

    fun eliminarUsuario(id: Long) {
        UsuarioRetrofitService.api.eliminarUsuario(id).enqueue(
            object : Callback<Void> {

                override fun onResponse(
                    call: Call<Void>,
                    response: Response<Void>
                ) {
                    if (response.isSuccessful) {
                        cargarUsuariosRemotos()
                    }
                }

                override fun onFailure(
                    call: Call<Void>,
                    t: Throwable
                ) {
                    Log.e("USUARIOS_API", "Error eliminando usuario", t)
                }
            }
        )
    }

    private fun guardar() {
        contexto?.let {
            RepositorioInventario.guardar(it, productos)
            RepositorioInventario.guardarMovimientos(it, movimientos)
        }
    }
}