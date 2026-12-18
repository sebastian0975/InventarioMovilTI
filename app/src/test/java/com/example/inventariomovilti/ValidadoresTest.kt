package com.example.inventariomovilti

import com.example.inventariomovilti.model.Rol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorProductoTest {

    @Test
    fun productoValido() {
        val errores = ValidadorProducto.validar("Notebook", "10", "3", emptyList())

        assertTrue(errores.esValido)
    }

    @Test
    fun nombreVacio() {
        val errores = ValidadorProducto.validar("", "10", "3", emptyList())

        assertFalse(errores.esValido)
        assertEquals("Ingresa el nombre", errores.nombre)
    }

    @Test
    fun stockNegativo() {
        val errores = ValidadorProducto.validar("Notebook", "-5", "3", emptyList())

        assertFalse(errores.esValido)
        assertEquals("El stock no puede ser negativo", errores.stock)
    }

    @Test
    fun productoDuplicado() {
        val errores = ValidadorProducto.validar("Notebook", "10", "3", listOf("Notebook"))

        assertFalse(errores.esValido)
        assertEquals("Este producto ya existe", errores.nombre)
    }

    @Test
    fun stockYMinimoNoNumericos() {
        val errores = ValidadorProducto.validar("Notebook", "abc", "xyz", emptyList())

        assertEquals("Ingresa un numero valido", errores.stock)
        assertEquals("Ingresa un numero valido", errores.minimo)
    }

    @Test
    fun minimoNegativo() {
        val errores = ValidadorProducto.validar("Notebook", "10", "-1", emptyList())

        assertEquals("El minimo no puede ser negativo", errores.minimo)
    }
}

class ValidadorUsuarioTest {

    @Test
    fun usuarioValido() {
        val errores = ValidadorUsuario.validar(
            "Ana Perez", "ana@correo.cl", "12345678", "clave123", "clave123"
        )

        assertTrue(errores.esValido)
    }

    @Test
    fun nombreVacioOCorto() {
        assertEquals("Ingresa el nombre", ValidadorUsuario.validarNombre(""))
        assertEquals("El nombre es muy corto", ValidadorUsuario.validarNombre("Al"))
        assertEquals("", ValidadorUsuario.validarNombre("Alan"))
    }

    @Test
    fun correoInvalido() {
        assertEquals("Ingresa el correo", ValidadorUsuario.validarCorreo(""))
        assertEquals("El correo no es valido", ValidadorUsuario.validarCorreo("ana.correo.cl"))
        assertEquals("El correo no es valido", ValidadorUsuario.validarCorreo("ana@correo"))
        assertEquals("", ValidadorUsuario.validarCorreo("ana@correo.cl"))
    }

    @Test
    fun telefonoOpcionalPeroConFormato() {
        assertEquals("", ValidadorUsuario.validarTelefono(""))
        assertEquals("", ValidadorUsuario.validarTelefono("12345678"))
        assertFalse(ValidadorUsuario.validarTelefono("123").isEmpty())
        assertFalse(ValidadorUsuario.validarTelefono("12ab5678").isEmpty())
    }

    @Test
    fun claveMinimaYOpcional() {
        assertFalse(ValidadorUsuario.validarClave("123").isEmpty())
        assertEquals("", ValidadorUsuario.validarClave("123456"))
        assertEquals("", ValidadorUsuario.validarClave("", obligatoria = false))
        assertFalse(ValidadorUsuario.validarClave("", obligatoria = true).isEmpty())
    }

    @Test
    fun clavesDistintas() {
        val errores = ValidadorUsuario.validar(
            "Ana Perez", "ana@correo.cl", "", "clave123", "otraClave"
        )

        assertFalse(errores.esValido)
        assertEquals("Las claves no coinciden", errores.repetir)
    }

    @Test
    fun loginPideCorreoYClave() {
        assertTrue(ValidadorUsuario.validarLogin("ana@correo.cl", "123").esValido)
        assertFalse(ValidadorUsuario.validarLogin("", "123").esValido)
        assertEquals("Ingresa la clave", ValidadorUsuario.validarLogin("ana@correo.cl", "").clave)
    }

    @Test
    fun recuperacionValidaCorreoYClaves() {
        assertTrue(ValidadorUsuario.validarRecuperacion("ana@correo.cl", "nueva123", "nueva123").esValido)
        assertFalse(ValidadorUsuario.validarRecuperacion("ana", "nueva123", "nueva123").esValido)
        assertFalse(ValidadorUsuario.validarRecuperacion("ana@correo.cl", "123", "123").esValido)
        assertFalse(ValidadorUsuario.validarRecuperacion("ana@correo.cl", "nueva123", "x").esValido)
    }
}

class ValidadorMovimientoTest {

    @Test
    fun productoObligatorio() {
        assertFalse(ValidadorMovimiento.validarProducto("").isEmpty())
        assertEquals("", ValidadorMovimiento.validarProducto("Mouse"))
    }

    @Test
    fun cantidadValida() {
        assertEquals("", ValidadorMovimiento.validarCantidad("5"))
        assertFalse(ValidadorMovimiento.validarCantidad("0").isEmpty())
        assertFalse(ValidadorMovimiento.validarCantidad("-3").isEmpty())
        assertFalse(ValidadorMovimiento.validarCantidad("abc").isEmpty())
    }
}

class RolTest {

    @Test
    fun cadaRolTienePermisosDistintos() {
        assertTrue(Rol.ADMIN.gestionaUsuarios)
        assertTrue(Rol.BODEGUERO.gestionaProductos)
        assertFalse(Rol.BODEGUERO.gestionaUsuarios)
        assertTrue(Rol.VENDEDOR.registraSalidas)
        assertFalse(Rol.VENDEDOR.registraEntradas)
        assertFalse(Rol.SUPERVISOR.registraSalidas)
        assertFalse(Rol.SUPERVISOR.editaMovimientos)
    }

    @Test
    fun desdeTextoEncuentraElRol() {
        assertEquals(Rol.ADMIN, Rol.desde("ADMIN"))
        assertEquals(Rol.BODEGUERO, Rol.desde("bodeguero"))
    }

    @Test
    fun rolDesconocidoQuedaConMenosPermisos() {
        assertEquals(Rol.SUPERVISOR, Rol.desde("Bodega"))
        assertEquals(Rol.SUPERVISOR, Rol.desde(""))
    }
}
