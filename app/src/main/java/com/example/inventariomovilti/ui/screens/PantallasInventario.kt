package com.example.inventariomovilti.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.example.inventariomovilti.model.Producto
import com.example.inventariomovilti.model.Movimiento
import com.example.inventariomovilti.viewmodel.InventarioViewModel
import java.io.File

@Composable
fun PantallaInventario(
    viewModel: InventarioViewModel,
    nuevoProducto: () -> Unit,
    movimientos: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("Inventario Móvil TI", style = MaterialTheme.typography.headlineMedium)

        Button(onClick = nuevoProducto) {
            Text("Registrar producto")
        }

        Button(onClick = movimientos) {
            Text("Movimientos e historial")
        }

        Text("Productos", style = MaterialTheme.typography.titleLarge)

        viewModel.productos.forEach { producto ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 5.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    if (producto.foto.isNotEmpty()) {
                        val archivo = File(producto.foto)
                        if (archivo.exists()) {
                            val imagen = BitmapFactory.decodeFile(producto.foto)
                            imagen?.let {
                                Image(
                                    bitmap = it.asImageBitmap(),
                                    contentDescription = "Foto del producto",
                                    modifier = Modifier.size(100.dp)
                                )
                            }
                        }
                    }

                    Text(producto.nombre)
                    Text("Stock: ${producto.stock}")
                    Text("Stock mínimo: ${producto.minimo}")

                    AnimatedVisibility(
                        visible = producto.stock <= producto.minimo
                    ) {
                        Text(
                            "¡ALERTA! Stock bajo",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaProducto(
    viewModel: InventarioViewModel,
    volver: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var minimo by remember { mutableStateOf("") }
    var foto by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    val errores = viewModel.validarProducto(nombre, stock, minimo)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("Registrar producto", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            isError = errores.nombre.isNotEmpty(),
            supportingText = { Text(errores.nombre) }
        )

        OutlinedTextField(
            value = stock,
            onValueChange = { stock = it },
            label = { Text("Stock inicial") },
            isError = errores.stock.isNotEmpty(),
            supportingText = { Text(errores.stock) }
        )

        OutlinedTextField(
            value = minimo,
            onValueChange = { minimo = it },
            label = { Text("Stock mínimo") },
            isError = errores.minimo.isNotEmpty(),
            supportingText = { Text(errores.minimo) }
        )

        Text("Fotografía del producto")

        CamaraProducto(
            alTomarFoto = { foto = it }
        )

        Button(onClick = {
            val producto = Producto(
                nombre.trim(),
                stock.toIntOrNull() ?: -1,
                minimo.toIntOrNull() ?: -1,
                foto
            )

            mensaje = if (viewModel.registrarProducto(producto)) {
                nombre = ""
                stock = ""
                minimo = ""
                foto = ""
                "Producto registrado correctamente"
            } else {
                "Revisa los datos ingresados"
            }
        }) {
            Text("Guardar producto")
        }

        Text(mensaje)

        Button(onClick = volver) {
            Text("Volver")
        }
    }
}

@Composable
fun PantallaMovimientos(
    viewModel: InventarioViewModel,
    historial: () -> Unit,
    volver: () -> Unit
) {
    var producto by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var observacion by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Entrada") }
    var mensaje by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("Registrar movimiento", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = producto,
            onValueChange = { producto = it },
            label = { Text("Nombre del producto") }
        )

        Row {
            Button(onClick = { tipo = "Entrada" }) {
                Text("Entrada")
            }

            Button(onClick = { tipo = "Salida" }) {
                Text("Salida")
            }
        }

        Text("Tipo seleccionado: $tipo")

        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it },
            label = { Text("Cantidad") }
        )

        OutlinedTextField(
            value = observacion,
            onValueChange = { observacion = it },
            label = { Text("Observación") }
        )

        Button(onClick = {
            val movimiento = Movimiento(
                producto.trim(),
                tipo,
                cantidad.toIntOrNull() ?: 0,
                observacion
            )

            mensaje = if (viewModel.registrarMovimiento(movimiento)) {
                producto = ""
                cantidad = ""
                observacion = ""
                "Movimiento registrado"
            } else {
                "Revisa los datos o el stock disponible"
            }
        }) {
            Text("Guardar movimiento")
        }

        Text(mensaje)

        Button(onClick = historial) {
            Text("Ver historial")
        }

        Button(onClick = volver) {
            Text("Volver")
        }
    }
}

@Composable
fun PantallaHistorial(
    viewModel: InventarioViewModel,
    volver: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("Historial de movimientos", style = MaterialTheme.typography.headlineMedium)

        viewModel.movimientos.forEach { movimiento ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 5.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("Producto: ${movimiento.producto}")
                    Text("Tipo: ${movimiento.tipo}")
                    Text("Cantidad: ${movimiento.cantidad}")
                    Text("Observación: ${movimiento.observacion}")
                }
            }
        }

        Button(onClick = volver) {
            Text("Volver")
        }
    }
}