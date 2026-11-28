package com.example.inventariomovilti.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.inventariomovilti.api.UsuarioRemoto
import com.example.inventariomovilti.viewmodel.InventarioViewModel

@Composable
fun UsuariosScreen(
    viewModel: InventarioViewModel,
    volver: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("Bodega") }
    var telefono by remember { mutableStateOf("") }
    var usuarioEditando by remember { mutableStateOf<Long?>(null) }

    val usuarios = viewModel.usuarios

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Gestión de usuarios",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = rol,
            onValueChange = { rol = it },
            label = { Text("Rol") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text("Teléfono") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                if (nombre.isNotBlank() &&
                    correo.isNotBlank() &&
                    rol.isNotBlank()
                ) {
                    val usuario = UsuarioRemoto(
                        id = usuarioEditando,
                        nombre = nombre,
                        correo = correo,
                        rol = rol,
                        telefono = telefono
                    )

                    if (usuarioEditando == null) {
                        viewModel.registrarUsuario(usuario) { correcto ->
                            if (correcto) {
                                nombre = ""
                                correo = ""
                                rol = "Bodega"
                                telefono = ""
                            }
                        }
                    } else {
                        viewModel.actualizarUsuario(usuario)

                        nombre = ""
                        correo = ""
                        rol = "Bodega"
                        telefono = ""
                        usuarioEditando = null
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (usuarioEditando == null) {
                    "Registrar usuario"
                } else {
                    "Guardar cambios"
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Usuarios registrados")

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(usuarios) { usuario ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text("Nombre: ${usuario.nombre}")
                        Text("Correo: ${usuario.correo}")
                        Text("Rol: ${usuario.rol}")
                        Text("Teléfono: ${usuario.telefono}")

                        Row {
                            TextButton(
                                onClick = {
                                    nombre = usuario.nombre
                                    correo = usuario.correo
                                    rol = usuario.rol
                                    telefono = usuario.telefono
                                    usuarioEditando = usuario.id
                                }
                            ) {
                                Text("Editar")
                            }

                            TextButton(
                                onClick = {
                                    usuario.id?.let {
                                        viewModel.eliminarUsuario(it)
                                    }
                                }
                            ) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = volver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}