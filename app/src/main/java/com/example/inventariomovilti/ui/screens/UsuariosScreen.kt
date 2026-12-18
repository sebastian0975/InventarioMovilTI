package com.example.inventariomovilti.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.inventariomovilti.ErroresUsuario
import com.example.inventariomovilti.ValidadorUsuario
import com.example.inventariomovilti.api.UsuarioRemoto
import com.example.inventariomovilti.model.Rol
import com.example.inventariomovilti.viewmodel.InventarioViewModel

@Composable
fun UsuariosScreen(
    viewModel: InventarioViewModel,
    volver: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf(Rol.VENDEDOR.name) }
    var usuarioEditando by remember { mutableStateOf<Long?>(null) }
    var intento by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.cargarUsuarios()
    }

    // Al editar, la clave es opcional (si queda vacia no se cambia)
    val errores = if (intento) {
        ValidadorUsuario.validar(
            nombre, correo, telefono, clave, clave,
            claveObligatoria = usuarioEditando == null
        )
    } else {
        ErroresUsuario()
    }

    fun limpiarFormulario() {
        nombre = ""
        correo = ""
        telefono = ""
        clave = ""
        rol = Rol.VENDEDOR.name
        usuarioEditando = null
        intento = false
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Gestión de usuarios", style = MaterialTheme.typography.headlineMedium)

        CampoTexto(nombre, { nombre = it }, "Nombre", Icons.Default.Person, errores.nombre)

        CampoTexto(
            correo, { correo = it }, "Correo", Icons.Default.Email,
            errores.correo, teclado = KeyboardType.Email
        )

        CampoTexto(
            telefono, { telefono = it }, "Teléfono", Icons.Default.Phone,
            errores.telefono, teclado = KeyboardType.Phone
        )

        CampoTexto(
            clave,
            { clave = it },
            if (usuarioEditando == null) "Clave" else "Clave (vacía = no cambiar)",
            Icons.Default.Lock,
            errores.clave,
            esClave = true
        )

        SelectorLista(
            "Rol",
            Rol.values().map { it.name },
            rol,
            { rol = it }
        )

        Button(
            onClick = {
                intento = true

                val validacion = ValidadorUsuario.validar(
                    nombre, correo, telefono, clave, clave,
                    claveObligatoria = usuarioEditando == null
                )

                if (validacion.esValido) {
                    val usuario = UsuarioRemoto(
                        id = usuarioEditando,
                        nombre = nombre.trim(),
                        correo = correo.trim(),
                        rol = rol,
                        telefono = telefono.trim(),
                        clave = clave
                    )

                    viewModel.guardarUsuario(usuario) { correcto ->
                        if (correcto) limpiarFormulario()
                    }
                }
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (usuarioEditando == null) "Registrar usuario" else "Guardar cambios")
        }

        if (usuarioEditando != null) {
            OutlinedButton(
                onClick = { limpiarFormulario() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar edición")
            }
        }

        MensajeEstado(viewModel)

        Text("Usuarios registrados", style = MaterialTheme.typography.titleLarge)

        viewModel.usuarios.forEach { usuario ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Nombre: ${usuario.nombre}")
                    Text("Correo: ${usuario.correo}")
                    Text("Rol: ${Rol.desde(usuario.rol).etiqueta}")
                    Text("Teléfono: ${usuario.telefono}")

                    Row {
                        TextButton(
                            onClick = {
                                nombre = usuario.nombre
                                correo = usuario.correo
                                telefono = usuario.telefono
                                clave = ""
                                rol = Rol.desde(usuario.rol).name
                                usuarioEditando = usuario.id
                                intento = false
                            }
                        ) {
                            Text("Editar")
                        }

                        TextButton(
                            onClick = {
                                usuario.id?.let { viewModel.eliminarUsuario(it) }
                            }
                        ) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }

        OutlinedButton(onClick = volver, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}
