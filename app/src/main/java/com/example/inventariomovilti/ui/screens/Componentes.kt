package com.example.inventariomovilti.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.inventariomovilti.viewmodel.InventarioViewModel

// Campo de texto con icono y mensaje de error por campo
@Composable
fun CampoTexto(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    icono: ImageVector,
    error: String = "",
    esClave: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(icono, contentDescription = null) },
        trailingIcon = {
            if (error.isNotEmpty()) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        isError = error.isNotEmpty(),
        supportingText = {
            if (error.isNotEmpty()) {
                Text(error)
            }
        },
        singleLine = true,
        visualTransformation = if (esClave) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (esClave) KeyboardType.Password else teclado
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

// Lista desplegable para elegir una opcion
@Composable
fun SelectorLista(
    titulo: String,
    opciones: List<String>,
    seleccionado: String,
    alCambiar: (String) -> Unit,
    error: String = ""
) {
    var abierto by remember { mutableStateOf(false) }

    Column {
        Text(titulo, style = MaterialTheme.typography.labelLarge)

        Box {
            OutlinedButton(
                onClick = { abierto = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (seleccionado.isEmpty()) "Seleccionar..." else seleccionado)
            }

            DropdownMenu(
                expanded = abierto,
                onDismissRequest = { abierto = false }
            ) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion) },
                        onClick = {
                            alCambiar(opcion)
                            abierto = false
                        }
                    )
                }
            }
        }

        if (error.isNotEmpty()) {
            Text(
                error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// Muestra el progreso y el mensaje de exito o error del ViewModel
@Composable
fun MensajeEstado(
    viewModel: InventarioViewModel,
    limpiarAlEntrar: Boolean = true
) {
    LaunchedEffect(Unit) {
        if (limpiarAlEntrar) viewModel.limpiarMensaje()
    }

    if (viewModel.cargando) {
        CircularProgressIndicator()
    }

    AnimatedVisibility(visible = viewModel.mensaje.isNotEmpty()) {
        Text(
            viewModel.mensaje,
            color = if (viewModel.mensajeEsError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            }
        )
    }
}
