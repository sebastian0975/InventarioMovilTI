package com.example.inventariomovilti.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventariomovilti.ErroresProducto
import com.example.inventariomovilti.ValidadorProducto
import com.example.inventariomovilti.api.UsuarioRemoto
import com.example.inventariomovilti.data.RepositorioInventario
import com.example.inventariomovilti.model.InventarioException
import com.example.inventariomovilti.model.Movimiento
import com.example.inventariomovilti.model.Producto
import com.example.inventariomovilti.model.Rol
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class InventarioViewModel(
    private val repositorio: RepositorioInventario,
    private val avisarStockBajo: (String) -> Unit = {}
) : ViewModel() {

    var productos by mutableStateOf(repositorio.productosLocales())
        private set

    var movimientos by mutableStateOf(repositorio.movimientosLocales())
        private set

    var usuarios by mutableStateOf<List<UsuarioRemoto>>(emptyList())
        private set

    var usuarioActual by mutableStateOf<UsuarioRemoto?>(null)
        private set

    var mensaje by mutableStateOf("")
        private set

    var mensajeEsError by mutableStateOf(false)
        private set

    var cargando by mutableStateOf(false)
        private set

    val rol: Rol
        get() = Rol.desde(usuarioActual?.rol ?: "")

    // ---------- Apoyo ----------

    private fun avisar(texto: String, esError: Boolean = false) {
        mensaje = texto
        mensajeEsError = esError
    }

    fun limpiarMensaje() {
        mensaje = ""
    }

    private fun permitido(tienePermiso: Boolean): Boolean {
        if (!tienePermiso) {
            avisar("Tu rol no tiene permiso para esta accion", true)
        }
        return tienePermiso
    }

    private fun textoError(e: Exception): String {
        return when (e) {
            is InventarioException -> e.message ?: "Datos invalidos"
            is HttpException -> when (e.code()) {
                401 -> "Correo o clave incorrectos"
                404 -> "No se encontro el registro"
                409 -> "El correo ya esta registrado"
                else -> "El servidor respondio con error ${e.code()}"
            }
            is IOException -> "No hay conexion con el servidor"
            else -> "Ocurrio un error inesperado"
        }
    }

    // Ejecuta una accion de red y avisa al usuario si algo falla
    private fun ejecutar(
        alTerminar: (Boolean) -> Unit = {},
        accion: suspend () -> Unit
    ) {
        viewModelScope.launch {
            cargando = true
            mensaje = ""
            var correcto = true

            try {
                accion()
            } catch (e: Exception) {
                avisar(textoError(e), true)
                correcto = false
            }

            cargando = false
            alTerminar(correcto)
        }
    }

    private fun revisarStock(producto: Producto) {
        if (producto.stock <= producto.minimo) {
            avisarStockBajo(producto.nombre)
        }
    }

    private fun guardarLocal() {
        repositorio.guardarLocal(productos, movimientos)
    }

    // ---------- Sesion ----------

    fun iniciarSesion(
        correo: String,
        clave: String,
        alTerminar: (Boolean) -> Unit = {}
    ) {
        ejecutar(alTerminar) {
            usuarioActual = repositorio.login(correo.trim(), clave)
        }
    }

    fun cerrarSesion() {
        usuarioActual = null
        usuarios = emptyList()
        mensaje = ""
    }

    fun registrarse(
        nombre: String,
        correo: String,
        telefono: String,
        clave: String,
        alTerminar: (Boolean) -> Unit = {}
    ) {
        ejecutar(alTerminar) {
            repositorio.crearUsuario(
                UsuarioRemoto(
                    nombre = nombre.trim(),
                    correo = correo.trim(),
                    rol = Rol.VENDEDOR.name,
                    telefono = telefono.trim(),
                    clave = clave
                )
            )
            avisar("Cuenta creada. Ya puedes iniciar sesion")
        }
    }

    fun recuperarClave(
        correo: String,
        clave: String,
        alTerminar: (Boolean) -> Unit = {}
    ) {
        ejecutar(alTerminar) {
            repositorio.recuperarClave(correo.trim(), clave)
            avisar("Clave actualizada. Ya puedes iniciar sesion")
        }
    }

    fun guardarPerfil(
        nombre: String,
        telefono: String,
        clave: String,
        alTerminar: (Boolean) -> Unit = {}
    ) {
        val actual = usuarioActual
        if (actual == null) {
            alTerminar(false)
            return
        }

        val nuevo = actual.copy(
            nombre = nombre.trim(),
            telefono = telefono.trim(),
            clave = clave
        )

        ejecutar(alTerminar) {
            repositorio.actualizarUsuario(nuevo)
            usuarioActual = nuevo.copy(clave = "")
            avisar("Perfil actualizado")
        }
    }

    // ---------- Sincronizacion ----------

    fun sincronizar() {
        ejecutar(
            alTerminar = { correcto ->
                if (!correcto) {
                    mensaje += ". Se muestran los datos guardados en el telefono"
                }
            }
        ) {
            val lista = repositorio.sincronizarProductos(productos)
            productos = lista
            movimientos = repositorio.obtenerMovimientos(lista)
            guardarLocal()
        }
    }

    // ---------- Productos ----------

    fun validarProducto(
        nombre: String,
        stock: String,
        minimo: String,
        idEditando: Long? = null
    ): ErroresProducto {
        val otros = productos
            .filter { idEditando == null || it.id != idEditando }
            .map { it.nombre }

        return ValidadorProducto.validar(nombre, stock, minimo, otros)
    }

    fun guardarProducto(producto: Producto, alTerminar: (Boolean) -> Unit = {}) {
        if (!permitido(rol.gestionaProductos)) {
            alTerminar(false)
            return
        }

        val errores = validarProducto(
            producto.nombre,
            producto.stock.toString(),
            producto.minimo.toString(),
            producto.id
        )

        if (!errores.esValido) {
            avisar("Revisa los datos ingresados", true)
            alTerminar(false)
            return
        }

        val limpio = producto.copy(nombre = producto.nombre.trim())

        ejecutar(alTerminar) {
            if (limpio.id == null) {
                val creado = repositorio.crearProducto(limpio)
                productos = productos + creado
            } else {
                repositorio.actualizarProducto(limpio)
                productos = productos.map {
                    if (it.id == limpio.id) limpio else it
                }
            }

            guardarLocal()
            revisarStock(limpio)
            avisar("Producto guardado")
        }
    }

    fun eliminarProducto(producto: Producto, alTerminar: (Boolean) -> Unit = {}) {
        if (!permitido(rol.gestionaProductos)) {
            alTerminar(false)
            return
        }

        ejecutar(alTerminar) {
            repositorio.eliminarProducto(producto)
            productos = productos.filter { it.id != producto.id }
            guardarLocal()
            avisar("Producto eliminado")
        }
    }

    // ---------- Movimientos ----------

    fun registrarMovimiento(
        tipo: String,
        nombreProducto: String,
        cantidad: String,
        observacion: String,
        alTerminar: (Boolean) -> Unit = {}
    ) {
        val tienePermiso = if (tipo == "Entrada") rol.registraEntradas else rol.registraSalidas

        if (!permitido(tienePermiso)) {
            alTerminar(false)
            return
        }

        val producto = productos.find { it.nombre == nombreProducto }
        val productoId = producto?.id

        if (producto == null || productoId == null) {
            avisar("Selecciona un producto de la lista", true)
            alTerminar(false)
            return
        }

        try {
            val movimiento = Movimiento.crear(
                tipo,
                productoId,
                producto.nombre,
                cantidad.toIntOrNull() ?: 0,
                observacion.trim()
            )
            val actualizado = producto.copy(stock = movimiento.aplicar(producto.stock))

            ejecutar(alTerminar) {
                val guardado = repositorio.crearMovimiento(movimiento)
                repositorio.actualizarProducto(actualizado)

                cambiarProducto(actualizado)
                movimientos = movimientos + guardado
                guardarLocal()
                revisarStock(actualizado)
                avisar("Movimiento registrado")
            }
        } catch (e: InventarioException) {
            avisar(textoError(e), true)
            alTerminar(false)
        }
    }

    fun editarMovimiento(
        movimiento: Movimiento,
        cantidad: String,
        observacion: String,
        alTerminar: (Boolean) -> Unit = {}
    ) {
        if (!permitido(rol.editaMovimientos)) {
            alTerminar(false)
            return
        }

        val producto = productos.find { it.id == movimiento.productoId }

        if (producto == null) {
            avisar("El producto de este movimiento ya no existe", true)
            alTerminar(false)
            return
        }

        try {
            val nuevo = movimiento.copiar(
                cantidad = cantidad.toIntOrNull() ?: 0,
                observacion = observacion.trim()
            )
            // Primero se deshace el movimiento viejo y luego se aplica el nuevo
            val stockBase = movimiento.revertir(producto.stock)
            val actualizado = producto.copy(stock = nuevo.aplicar(stockBase))

            ejecutar(alTerminar) {
                repositorio.actualizarMovimiento(nuevo)
                repositorio.actualizarProducto(actualizado)

                cambiarProducto(actualizado)
                movimientos = movimientos.map {
                    if (it.id == nuevo.id) nuevo else it
                }
                guardarLocal()
                revisarStock(actualizado)
                avisar("Movimiento actualizado")
            }
        } catch (e: InventarioException) {
            avisar(textoError(e), true)
            alTerminar(false)
        }
    }

    fun eliminarMovimiento(movimiento: Movimiento, alTerminar: (Boolean) -> Unit = {}) {
        if (!permitido(rol.editaMovimientos)) {
            alTerminar(false)
            return
        }

        val producto = productos.find { it.id == movimiento.productoId }

        try {
            val actualizado: Producto? = if (producto != null) {
                producto.copy(stock = movimiento.revertir(producto.stock))
            } else {
                null
            }

            ejecutar(alTerminar) {
                repositorio.eliminarMovimiento(movimiento)

                if (actualizado != null) {
                    repositorio.actualizarProducto(actualizado)
                    cambiarProducto(actualizado)
                }

                movimientos = movimientos.filter { it.id != movimiento.id }
                guardarLocal()
                avisar("Movimiento eliminado")
            }
        } catch (e: InventarioException) {
            avisar(textoError(e), true)
            alTerminar(false)
        }
    }

    private fun cambiarProducto(actualizado: Producto) {
        productos = productos.map {
            if (it.id == actualizado.id) actualizado else it
        }
    }

    // ---------- Usuarios (solo administrador) ----------

    fun cargarUsuarios() {
        if (!permitido(rol.gestionaUsuarios)) return

        ejecutar {
            usuarios = repositorio.obtenerUsuarios()
        }
    }

    fun guardarUsuario(usuario: UsuarioRemoto, alTerminar: (Boolean) -> Unit = {}) {
        if (!permitido(rol.gestionaUsuarios)) {
            alTerminar(false)
            return
        }

        ejecutar(alTerminar) {
            if (usuario.id == null) {
                repositorio.crearUsuario(usuario)
            } else {
                repositorio.actualizarUsuario(usuario)

                if (usuario.id == usuarioActual?.id) {
                    usuarioActual = usuario.copy(clave = "")
                }
            }

            usuarios = repositorio.obtenerUsuarios()
            avisar("Usuario guardado")
        }
    }

    fun eliminarUsuario(id: Long, alTerminar: (Boolean) -> Unit = {}) {
        if (!permitido(rol.gestionaUsuarios)) {
            alTerminar(false)
            return
        }

        if (id == usuarioActual?.id) {
            avisar("No puedes eliminar tu propio usuario", true)
            alTerminar(false)
            return
        }

        ejecutar(alTerminar) {
            repositorio.eliminarUsuario(id)
            usuarios = repositorio.obtenerUsuarios()
            avisar("Usuario eliminado")
        }
    }
}
