package com.example.inventariomovilti

import com.example.inventariomovilti.api.UsuarioRemoto
import com.example.inventariomovilti.data.RepositorioInventario
import com.example.inventariomovilti.model.Producto
import com.example.inventariomovilti.model.Rol
import com.example.inventariomovilti.viewmodel.InventarioViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InventarioViewModelTest {

    private lateinit var almacen: AlmacenFalso
    private lateinit var productoApi: ProductoApiFalsa
    private lateinit var movimientoApi: MovimientoApiFalsa
    private lateinit var usuarioApi: UsuarioApiFalsa
    private lateinit var viewModel: InventarioViewModel
    private val avisos = mutableListOf<String>()

    @Before
    fun preparar() {
        // El ViewModel usa el hilo principal, en las pruebas se reemplaza
        Dispatchers.setMain(UnconfinedTestDispatcher())

        almacen = AlmacenFalso()
        productoApi = ProductoApiFalsa()
        movimientoApi = MovimientoApiFalsa()
        usuarioApi = UsuarioApiFalsa()
        avisos.clear()

        viewModel = crearViewModel()
    }

    @After
    fun terminar() {
        Dispatchers.resetMain()
    }

    private fun crearViewModel(): InventarioViewModel {
        val repositorio = RepositorioInventario(almacen, productoApi, movimientoApi, usuarioApi)
        return InventarioViewModel(repositorio) { avisos.add(it) }
    }

    // Crea un usuario con el rol indicado e inicia sesion con el
    private fun entrarComo(rol: Rol) {
        usuarioApi.agregar("Usuario ${rol.name}", "${rol.name}@correo.cl".lowercase(), rol.name, "123456")
        viewModel.iniciarSesion("${rol.name}@correo.cl".lowercase(), "123456")
    }

    // ---------- Sesion ----------

    @Test
    fun loginCorrectoGuardaElUsuarioActual() {
        var resultado = false
        usuarioApi.agregar("Ana", "ana@correo.cl", "ADMIN", "123456")

        viewModel.iniciarSesion(" ana@correo.cl ", "123456") { resultado = it }

        assertTrue(resultado)
        assertEquals("Ana", viewModel.usuarioActual?.nombre)
        assertEquals(Rol.ADMIN, viewModel.rol)
        assertFalse(viewModel.cargando)
    }

    @Test
    fun loginIncorrectoMuestraMensajeDeError() {
        var resultado = true
        usuarioApi.agregar("Ana", "ana@correo.cl", "ADMIN", "123456")

        viewModel.iniciarSesion("ana@correo.cl", "mala") { resultado = it }

        assertFalse(resultado)
        assertNull(viewModel.usuarioActual)
        assertEquals("Correo o clave incorrectos", viewModel.mensaje)
        assertTrue(viewModel.mensajeEsError)
    }

    @Test
    fun loginSinConexionInformaAlUsuario() {
        usuarioApi.sinConexion = true

        viewModel.iniciarSesion("ana@correo.cl", "123456")

        assertEquals("No hay conexion con el servidor", viewModel.mensaje)
    }

    @Test
    fun cerrarSesionLimpiaElUsuario() {
        entrarComo(Rol.ADMIN)

        viewModel.cerrarSesion()

        assertNull(viewModel.usuarioActual)
        assertEquals(Rol.SUPERVISOR, viewModel.rol)
        assertEquals("", viewModel.mensaje)
    }

    @Test
    fun registrarseCreaUsuarioConRolVendedor() {
        var resultado = false

        viewModel.registrarse("Luis Soto", "luis@correo.cl", "12345678", "clave123") { resultado = it }

        assertTrue(resultado)
        assertEquals("VENDEDOR", usuarioApi.datos[0].rol)
        assertEquals("Cuenta creada. Ya puedes iniciar sesion", viewModel.mensaje)
        assertFalse(viewModel.mensajeEsError)
    }

    @Test
    fun recuperarClaveCambiaLaClave() {
        usuarioApi.agregar("Ana", "ana@correo.cl", "ADMIN", "123456")

        viewModel.recuperarClave("ana@correo.cl", "nueva123")

        assertEquals("nueva123", usuarioApi.datos[0].clave)
        assertEquals("Clave actualizada. Ya puedes iniciar sesion", viewModel.mensaje)
    }

    @Test
    fun recuperarClaveDeCorreoInexistenteMuestraError() {
        var resultado = true

        viewModel.recuperarClave("nadie@correo.cl", "nueva123") { resultado = it }

        assertFalse(resultado)
        assertTrue(viewModel.mensajeEsError)
    }

    @Test
    fun guardarPerfilActualizaElUsuario() {
        entrarComo(Rol.VENDEDOR)

        viewModel.guardarPerfil("Nuevo Nombre", "87654321", "")

        assertEquals("Nuevo Nombre", viewModel.usuarioActual?.nombre)
        assertEquals("87654321", viewModel.usuarioActual?.telefono)
        assertEquals("Nuevo Nombre", usuarioApi.datos[0].nombre)
        assertEquals("Perfil actualizado", viewModel.mensaje)
    }

    @Test
    fun guardarPerfilSinSesionNoHaceNada() {
        var resultado = true

        viewModel.guardarPerfil("Nombre", "", "") { resultado = it }

        assertFalse(resultado)
    }

    // ---------- Sincronizacion ----------

    @Test
    fun sincronizarCargaProductosYMovimientos() {
        val mouse = productoApi.agregar("Mouse", 10, 2)
        movimientoApi.crearMovimientoDirecto(mouse.id!!)

        viewModel.sincronizar()

        assertEquals(1, viewModel.productos.size)
        assertEquals(1, viewModel.movimientos.size)
        assertEquals("Mouse", viewModel.movimientos[0].producto)
        assertEquals(1, almacen.productos.size)
        assertEquals(1, almacen.movimientos.size)
    }

    @Test
    fun sincronizarSinConexionAvisaYMantieneLosDatosLocales() {
        almacen.productos = listOf(Producto("Mouse", 5, 1, "", 1))
        viewModel = crearViewModel()
        productoApi.sinConexion = true

        viewModel.sincronizar()

        assertEquals(1, viewModel.productos.size)
        assertTrue(viewModel.mensaje.startsWith("No hay conexion con el servidor"))
        assertTrue(viewModel.mensaje.contains("datos guardados en el telefono"))
    }

    @Test
    fun sincronizarConservaLaFotoDelProducto() {
        productoApi.agregar("Mouse", 10, 2)
        almacen.productos = listOf(Producto("Mouse", 10, 2, "/ruta/foto.jpg", 1))
        viewModel = crearViewModel()

        viewModel.sincronizar()

        assertEquals("/ruta/foto.jpg", viewModel.productos[0].foto)
    }

    // ---------- Productos ----------

    @Test
    fun administradorGuardaUnProductoNuevo() {
        entrarComo(Rol.ADMIN)
        var resultado = false

        viewModel.guardarProducto(Producto("Notebook", 10, 3, "foto.jpg")) { resultado = it }

        assertTrue(resultado)
        assertEquals(1, viewModel.productos.size)
        assertNotNullId()
        assertEquals("foto.jpg", viewModel.productos[0].foto)
        assertEquals(1, productoApi.datos.size)
        assertEquals(1, almacen.productos.size)
        assertEquals("Producto guardado", viewModel.mensaje)
    }

    private fun assertNotNullId() {
        assertTrue(viewModel.productos[0].id != null)
    }

    @Test
    fun productoConDatosInvalidosNoSeGuarda() {
        entrarComo(Rol.ADMIN)
        var resultado = true

        viewModel.guardarProducto(Producto("", -1, 3)) { resultado = it }

        assertFalse(resultado)
        assertTrue(viewModel.productos.isEmpty())
        assertEquals("Revisa los datos ingresados", viewModel.mensaje)
    }

    @Test
    fun noSePuedeRepetirElNombreDeUnProducto() {
        entrarComo(Rol.ADMIN)
        viewModel.guardarProducto(Producto("Notebook", 10, 3))

        val errores = viewModel.validarProducto("notebook", "5", "1")

        assertEquals("Este producto ya existe", errores.nombre)
    }

    @Test
    fun alEditarUnProductoSuNombreNoCuentaComoDuplicado() {
        entrarComo(Rol.ADMIN)
        viewModel.guardarProducto(Producto("Notebook", 10, 3))
        val id = viewModel.productos[0].id

        val errores = viewModel.validarProducto("Notebook", "5", "1", id)

        assertTrue(errores.esValido)
    }

    @Test
    fun editarProductoActualizaServidorYLista() {
        entrarComo(Rol.BODEGUERO)
        viewModel.guardarProducto(Producto("Notebook", 10, 3))
        val original = viewModel.productos[0]

        viewModel.guardarProducto(original.copy(nombre = "Notebook HP", stock = 20))

        assertEquals(1, viewModel.productos.size)
        assertEquals("Notebook HP", viewModel.productos[0].nombre)
        assertEquals(20, productoApi.datos[0].stock)
    }

    @Test
    fun eliminarProductoLoQuitaDeTodosLados() {
        entrarComo(Rol.ADMIN)
        viewModel.guardarProducto(Producto("Notebook", 10, 3))

        viewModel.eliminarProducto(viewModel.productos[0])

        assertTrue(viewModel.productos.isEmpty())
        assertTrue(productoApi.datos.isEmpty())
        assertTrue(almacen.productos.isEmpty())
        assertEquals("Producto eliminado", viewModel.mensaje)
    }

    @Test
    fun productoConStockBajoGeneraAviso() {
        entrarComo(Rol.ADMIN)

        viewModel.guardarProducto(Producto("Monitor", 2, 3))

        assertEquals(listOf("Monitor"), avisos)
    }

    @Test
    fun sinConexionElProductoNoSeGuardaYSeAvisa() {
        entrarComo(Rol.ADMIN)
        productoApi.sinConexion = true

        viewModel.guardarProducto(Producto("Notebook", 10, 3))

        assertTrue(viewModel.productos.isEmpty())
        assertEquals("No hay conexion con el servidor", viewModel.mensaje)
        assertTrue(viewModel.mensajeEsError)
    }

    @Test
    fun vendedorNoPuedeGestionarProductos() {
        entrarComo(Rol.VENDEDOR)
        var resultado = true

        viewModel.guardarProducto(Producto("Notebook", 10, 3)) { resultado = it }
        viewModel.eliminarProducto(Producto("Notebook", 10, 3, "", 1)) { }

        assertFalse(resultado)
        assertTrue(viewModel.productos.isEmpty())
        assertEquals("Tu rol no tiene permiso para esta accion", viewModel.mensaje)
    }

    // ---------- Movimientos ----------

    private fun productoConStock(stock: Int): Producto {
        entrarComo(Rol.ADMIN)
        viewModel.guardarProducto(Producto("Mouse", stock, 2))
        return viewModel.productos[0]
    }

    @Test
    fun entradaSumaStockYSeGuarda() {
        productoConStock(10)
        var resultado = false

        viewModel.registrarMovimiento("Entrada", "Mouse", "5", " Compra ") { resultado = it }

        assertTrue(resultado)
        assertEquals(15, viewModel.productos[0].stock)
        assertEquals(15, productoApi.datos[0].stock)
        assertEquals(1, viewModel.movimientos.size)
        assertEquals("Compra", viewModel.movimientos[0].observacion)
        assertEquals(1, movimientoApi.datos.size)
        assertEquals("Movimiento registrado", viewModel.mensaje)
    }

    @Test
    fun salidaRestaStock() {
        productoConStock(10)

        viewModel.registrarMovimiento("Salida", "Mouse", "4", "")

        assertEquals(6, viewModel.productos[0].stock)
    }

    @Test
    fun salidaConMasCantidadQueStockMuestraError() {
        productoConStock(3)
        var resultado = true

        viewModel.registrarMovimiento("Salida", "Mouse", "10", "") { resultado = it }

        assertFalse(resultado)
        assertEquals(3, viewModel.productos[0].stock)
        assertTrue(viewModel.movimientos.isEmpty())
        assertEquals("Stock insuficiente. Disponible: 3", viewModel.mensaje)
    }

    @Test
    fun movimientoConCantidadInvalidaMuestraError() {
        productoConStock(10)

        viewModel.registrarMovimiento("Entrada", "Mouse", "abc", "")

        assertEquals("La cantidad debe ser mayor a 0", viewModel.mensaje)
        assertTrue(viewModel.movimientos.isEmpty())
    }

    @Test
    fun movimientoSinProductoSeleccionadoMuestraError() {
        productoConStock(10)

        viewModel.registrarMovimiento("Entrada", "", "5", "")

        assertEquals("Selecciona un producto de la lista", viewModel.mensaje)
    }

    @Test
    fun movimientoQueDejaStockBajoGeneraAviso() {
        productoConStock(10)
        avisos.clear()

        viewModel.registrarMovimiento("Salida", "Mouse", "9", "")

        assertEquals(listOf("Mouse"), avisos)
    }

    @Test
    fun sinConexionElMovimientoNoCambiaElStock() {
        productoConStock(10)
        movimientoApi.sinConexion = true

        viewModel.registrarMovimiento("Entrada", "Mouse", "5", "")

        assertEquals(10, viewModel.productos[0].stock)
        assertEquals("No hay conexion con el servidor", viewModel.mensaje)
    }

    @Test
    fun vendedorSoloPuedeRegistrarSalidas() {
        entrarComo(Rol.ADMIN)
        viewModel.guardarProducto(Producto("Mouse", 10, 2))
        viewModel.cerrarSesion()
        usuarioApi.agregar("Vendedor", "vendedor@correo.cl", "VENDEDOR", "123456")
        viewModel.iniciarSesion("vendedor@correo.cl", "123456")

        viewModel.registrarMovimiento("Entrada", "Mouse", "5", "")
        assertEquals("Tu rol no tiene permiso para esta accion", viewModel.mensaje)
        assertEquals(10, viewModel.productos[0].stock)

        viewModel.registrarMovimiento("Salida", "Mouse", "5", "")
        assertEquals(5, viewModel.productos[0].stock)
    }

    @Test
    fun editarMovimientoReajustaElStock() {
        productoConStock(10)
        viewModel.registrarMovimiento("Entrada", "Mouse", "5", "")
        val movimiento = viewModel.movimientos[0]

        viewModel.editarMovimiento(movimiento, "2", "Corregido")

        assertEquals(12, viewModel.productos[0].stock)
        assertEquals(2, viewModel.movimientos[0].cantidad)
        assertEquals("Corregido", viewModel.movimientos[0].observacion)
        assertEquals(2, movimientoApi.datos[0].cantidad)
        assertEquals("Movimiento actualizado", viewModel.mensaje)
    }

    @Test
    fun editarMovimientoConCantidadInvalidaMuestraError() {
        productoConStock(10)
        viewModel.registrarMovimiento("Entrada", "Mouse", "5", "")

        viewModel.editarMovimiento(viewModel.movimientos[0], "0", "")

        assertEquals("La cantidad debe ser mayor a 0", viewModel.mensaje)
        assertEquals(15, viewModel.productos[0].stock)
    }

    @Test
    fun editarMovimientoDeProductoInexistenteMuestraError() {
        productoConStock(10)
        viewModel.registrarMovimiento("Entrada", "Mouse", "5", "")
        val movimiento = viewModel.movimientos[0]
        viewModel.eliminarProducto(viewModel.productos[0])

        viewModel.editarMovimiento(movimiento, "2", "")

        assertEquals("El producto de este movimiento ya no existe", viewModel.mensaje)
    }

    @Test
    fun eliminarMovimientoDevuelveElStock() {
        productoConStock(10)
        viewModel.registrarMovimiento("Salida", "Mouse", "4", "")

        viewModel.eliminarMovimiento(viewModel.movimientos[0])

        assertEquals(10, viewModel.productos[0].stock)
        assertTrue(viewModel.movimientos.isEmpty())
        assertTrue(movimientoApi.datos.isEmpty())
        assertEquals("Movimiento eliminado", viewModel.mensaje)
    }

    @Test
    fun noSePuedeEliminarUnaEntradaCuyoStockYaSeUso() {
        productoConStock(0)
        viewModel.registrarMovimiento("Entrada", "Mouse", "5", "")
        viewModel.registrarMovimiento("Salida", "Mouse", "4", "")
        val entrada = viewModel.movimientos[0]

        viewModel.eliminarMovimiento(entrada)

        assertEquals(2, viewModel.movimientos.size)
        assertEquals(1, viewModel.productos[0].stock)
        assertEquals("Stock insuficiente. Disponible: 1", viewModel.mensaje)
    }

    @Test
    fun eliminarMovimientoDeProductoBorradoSoloQuitaElMovimiento() {
        productoConStock(10)
        viewModel.registrarMovimiento("Entrada", "Mouse", "5", "")
        val movimiento = viewModel.movimientos[0]
        viewModel.eliminarProducto(viewModel.productos[0])

        viewModel.eliminarMovimiento(movimiento)

        assertTrue(viewModel.movimientos.isEmpty())
    }

    @Test
    fun supervisorNoPuedeEditarNiEliminarMovimientos() {
        productoConStock(10)
        viewModel.registrarMovimiento("Entrada", "Mouse", "5", "")
        val movimiento = viewModel.movimientos[0]
        viewModel.cerrarSesion()
        usuarioApi.agregar("Super", "super@correo.cl", "SUPERVISOR", "123456")
        viewModel.iniciarSesion("super@correo.cl", "123456")

        viewModel.editarMovimiento(movimiento, "1", "")
        assertEquals("Tu rol no tiene permiso para esta accion", viewModel.mensaje)

        viewModel.eliminarMovimiento(movimiento)
        assertEquals(1, viewModel.movimientos.size)
    }

    // ---------- Usuarios ----------

    @Test
    fun administradorGestionaUsuarios() {
        entrarComo(Rol.ADMIN)

        viewModel.guardarUsuario(
            UsuarioRemoto(nombre = "Luis Soto", correo = "luis@correo.cl", rol = "BODEGUERO", clave = "123456")
        )
        assertEquals(2, viewModel.usuarios.size)

        val luis = viewModel.usuarios.find { it.correo == "luis@correo.cl" }!!
        viewModel.guardarUsuario(luis.copy(rol = "VENDEDOR"))
        assertEquals("VENDEDOR", viewModel.usuarios.find { it.correo == "luis@correo.cl" }?.rol)

        viewModel.eliminarUsuario(luis.id!!)
        assertEquals(1, viewModel.usuarios.size)
    }

    @Test
    fun cargarUsuariosTraeLaLista() {
        entrarComo(Rol.ADMIN)

        viewModel.cargarUsuarios()

        assertEquals(1, viewModel.usuarios.size)
    }

    @Test
    fun administradorNoPuedeEliminarseASiMismo() {
        entrarComo(Rol.ADMIN)
        var resultado = true

        viewModel.eliminarUsuario(viewModel.usuarioActual!!.id!!) { resultado = it }

        assertFalse(resultado)
        assertEquals("No puedes eliminar tu propio usuario", viewModel.mensaje)
        assertEquals(1, usuarioApi.datos.size)
    }

    @Test
    fun administradorQueSeEditaActualizaSuSesion() {
        entrarComo(Rol.ADMIN)
        val yo = viewModel.usuarioActual!!

        viewModel.guardarUsuario(yo.copy(nombre = "Otro Nombre"))

        assertEquals("Otro Nombre", viewModel.usuarioActual?.nombre)
    }

    @Test
    fun usuarioSinPermisoNoGestionaUsuarios() {
        entrarComo(Rol.BODEGUERO)
        var resultado = true

        viewModel.guardarUsuario(UsuarioRemoto(nombre = "X", correo = "x@x.cl", rol = "ADMIN")) { resultado = it }
        viewModel.eliminarUsuario(5) { }
        viewModel.cargarUsuarios()

        assertFalse(resultado)
        assertEquals(1, usuarioApi.datos.size)
        assertEquals("Tu rol no tiene permiso para esta accion", viewModel.mensaje)
    }

    @Test
    fun limpiarMensajeBorraElTexto() {
        viewModel.iniciarSesion("a@a.cl", "123456")
        assertTrue(viewModel.mensaje.isNotEmpty())

        viewModel.limpiarMensaje()

        assertEquals("", viewModel.mensaje)
    }
}
