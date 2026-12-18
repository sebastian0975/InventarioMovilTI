package com.example.inventariomovilti.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.inventariomovilti.ErroresUsuario
import com.example.inventariomovilti.ValidadorUsuario
import com.example.inventariomovilti.viewmodel.InventarioViewModel

@Composable
fun PantallaLogin(
    viewModel: InventarioViewModel,
    irARegistro: () -> Unit,
    irARecuperar: () -> Unit,
    entrar: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(false) }

    val errores = if (intento) {
        ValidadorUsuario.validarLogin(correo, clave)
    } else {
        ErroresUsuario()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Inventario Móvil TI", style = MaterialTheme.typography.headlineMedium)
        Text("Inicia sesión", style = MaterialTheme.typography.titleMedium)

        CampoTexto(
            correo, { correo = it }, "Correo", Icons.Default.Email,
            errores.correo, teclado = KeyboardType.Email
        )

        CampoTexto(
            clave, { clave = it }, "Clave", Icons.Default.Lock,
            errores.clave, esClave = true
        )

        Button(
            onClick = {
                intento = true

                if (ValidadorUsuario.validarLogin(correo, clave).esValido) {
                    viewModel.iniciarSesion(correo, clave) { correcto ->
                        if (correcto) entrar()
                    }
                }
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar")
        }

        TextButton(onClick = irARegistro) {
            Text("Crear cuenta")
        }

        TextButton(onClick = irARecuperar) {
            Text("¿Olvidaste tu clave?")
        }

        MensajeEstado(viewModel, limpiarAlEntrar = false)
    }
}

@Composable
fun PantallaRegistro(
    viewModel: InventarioViewModel,
    volver: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(false) }

    val errores = if (intento) {
        ValidadorUsuario.validar(nombre, correo, telefono, clave, repetir)
    } else {
        ErroresUsuario()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Crear cuenta", style = MaterialTheme.typography.headlineMedium)

        CampoTexto(nombre, { nombre = it }, "Nombre", Icons.Default.Person, errores.nombre)

        CampoTexto(
            correo, { correo = it }, "Correo", Icons.Default.Email,
            errores.correo, teclado = KeyboardType.Email
        )

        CampoTexto(
            telefono, { telefono = it }, "Teléfono (opcional)", Icons.Default.Phone,
            errores.telefono, teclado = KeyboardType.Phone
        )

        CampoTexto(clave, { clave = it }, "Clave", Icons.Default.Lock, errores.clave, esClave = true)

        CampoTexto(
            repetir, { repetir = it }, "Repetir clave", Icons.Default.Lock,
            errores.repetir, esClave = true
        )

        Button(
            onClick = {
                intento = true

                if (ValidadorUsuario.validar(nombre, correo, telefono, clave, repetir).esValido) {
                    viewModel.registrarse(nombre, correo, telefono, clave) { correcto ->
                        if (correcto) volver()
                    }
                }
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrarme")
        }

        TextButton(onClick = volver) {
            Text("Volver")
        }

        MensajeEstado(viewModel)
    }
}

@Composable
fun PantallaRecuperar(
    viewModel: InventarioViewModel,
    volver: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(false) }

    val errores = if (intento) {
        ValidadorUsuario.validarRecuperacion(correo, clave, repetir)
    } else {
        ErroresUsuario()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Recuperar clave", style = MaterialTheme.typography.headlineMedium)
        Text("Escribe tu correo y la nueva clave")

        CampoTexto(
            correo, { correo = it }, "Correo", Icons.Default.Email,
            errores.correo, teclado = KeyboardType.Email
        )

        CampoTexto(clave, { clave = it }, "Nueva clave", Icons.Default.Lock, errores.clave, esClave = true)

        CampoTexto(
            repetir, { repetir = it }, "Repetir nueva clave", Icons.Default.Lock,
            errores.repetir, esClave = true
        )

        Button(
            onClick = {
                intento = true

                if (ValidadorUsuario.validarRecuperacion(correo, clave, repetir).esValido) {
                    viewModel.recuperarClave(correo, clave) { correcto ->
                        if (correcto) volver()
                    }
                }
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cambiar clave")
        }

        TextButton(onClick = volver) {
            Text("Volver")
        }

        MensajeEstado(viewModel)
    }
}

@Composable
fun PantallaPerfil(
    viewModel: InventarioViewModel,
    volver: () -> Unit
) {
    val usuario = viewModel.usuarioActual

    var nombre by remember { mutableStateOf(usuario?.nombre ?: "") }
    var telefono by remember { mutableStateOf(usuario?.telefono ?: "") }
    var clave by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(false) }

    val correo = usuario?.correo ?: ""

    val errores = if (intento) {
        ValidadorUsuario.validar(nombre, correo, telefono, clave, repetir, claveObligatoria = false)
    } else {
        ErroresUsuario()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineMedium)
        Text("Correo: $correo")
        Text("Rol: ${viewModel.rol.etiqueta}")

        CampoTexto(nombre, { nombre = it }, "Nombre", Icons.Default.Person, errores.nombre)

        CampoTexto(
            telefono, { telefono = it }, "Teléfono", Icons.Default.Phone,
            errores.telefono, teclado = KeyboardType.Phone
        )

        CampoTexto(
            clave, { clave = it }, "Nueva clave (opcional)", Icons.Default.Lock,
            errores.clave, esClave = true
        )

        CampoTexto(
            repetir, { repetir = it }, "Repetir nueva clave", Icons.Default.Lock,
            errores.repetir, esClave = true
        )

        Button(
            onClick = {
                intento = true

                val validacion = ValidadorUsuario.validar(
                    nombre, correo, telefono, clave, repetir, claveObligatoria = false
                )

                if (validacion.esValido) {
                    viewModel.guardarPerfil(nombre, telefono, clave) { correcto ->
                        if (correcto) {
                            clave = ""
                            repetir = ""
                            intento = false
                        }
                    }
                }
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar cambios")
        }

        TextButton(onClick = volver) {
            Text("Volver")
        }

        MensajeEstado(viewModel)
    }
}
