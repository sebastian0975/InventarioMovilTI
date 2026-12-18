package com.example.inventariomovilti.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingCart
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.inventariomovilti.ErroresProducto
import com.example.inventariomovilti.ValidadorMovimiento
import com.example.inventariomovilti.model.Movimiento
import com.example.inventariomovilti.model.Producto
import com.example.inventariomovilti.viewmodel.InventarioViewModel
import java.io.File

@Composable
fun PantallaInventario(
    viewModel: InventarioViewModel,
    irA: (String) -> Unit,
    cerrarSesion: () -> Unit
) {
    val rol = viewModel.rol

    LaunchedEffect(Unit) {
        viewModel.sincronizar()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Inventario Móvil TI", style = MaterialTheme.typography.headlineMedium)
        Text("Usuario: ${viewModel.usuarioActual?.nombre ?: ""} (${rol.etiqueta})")

        if (rol.gestionaProductos) {
            Button(onClick = { irA("producto/-1") }) {
                Text("Registrar producto")
            }
        }

        if (rol.registraEntradas || rol.registraSalidas) {
            Button(onClick = { irA("movimientos") }) {
                Text("Registrar movimiento")
            }
        }

        Button(onClick = { irA("historial") }) {
            Text("Historial de movimientos")
        }

        if (rol.gestionaUsuarios) {
            Button(onClick = { irA("usuarios") }) {
                Text("Gestión de usuarios")
            }
        }

        Button(onClick = { irA("perfil") }) {
            Text("Mi perfil")
        }

        Button(onClick = { irA("externos") }) {
            Text("Productos externos (API)")
        }

        OutlinedButton(onClick = { viewModel.sincronizar() }) {
            Text("Actualizar datos")
        }

        OutlinedButton(onClick = cerrarSesion) {
            Text("Cerrar sesión")
        }

        MensajeEstado(viewModel)

        Text("Productos", style = MaterialTheme.typography.titleLarge)

        viewModel.productos.forEach { producto ->
            val imagen = remember(producto.foto) {
                if (producto.foto.isNotEmpty() && File(producto.foto).exists()) {
                    BitmapFactory.decodeFile(producto.foto)
                } else {
                    null
                }
            }

            Card(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).animateContentSize()
            ) {
                Column(Modifier.padding(12.dp)) {
                    imagen?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "Foto del producto",
                            modifier = Modifier.size(100.dp)
                        )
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

                    if (rol.gestionaProductos) {
                        Row {
                            TextButton(onClick = { irA("producto/${producto.id ?: -1}") }) {
                                Text("Editar")
                            }

                            TextButton(onClick = { viewModel.eliminarProducto(producto) }) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaProducto(
    viewModel: InventarioViewModel,
    id: Long,
    volver: () -> Unit
) {
    // Si el id es -1 es un producto nuevo, si no se esta editando
    val existente = viewModel.productos.find { it.id == id }

    var nombre by remember { mutableStateOf(existente?.nombre ?: "") }
    var stock by remember { mutableStateOf(existente?.stock?.toString() ?: "") }
    var minimo by remember { mutableStateOf(existente?.minimo?.toString() ?: "") }
    var foto by remember { mutableStateOf(existente?.foto ?: "") }
    var intento by remember { mutableStateOf(false) }

    val errores = if (intento) {
        viewModel.validarProducto(nombre, stock, minimo, existente?.id)
    } else {
        ErroresProducto()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            if (existente == null) "Registrar producto" else "Editar producto",
            style = MaterialTheme.typography.headlineMedium
        )

        CampoTexto(
            nombre, { nombre = it }, "Nombre", Icons.Default.ShoppingCart, errores.nombre
        )

        CampoTexto(
            stock, { stock = it }, "Stock", Icons.Default.Add,
            errores.stock, teclado = KeyboardType.Number
        )

        CampoTexto(
            minimo, { minimo = it }, "Stock mínimo", Icons.Default.Notifications,
            errores.minimo, teclado = KeyboardType.Number
        )

        Text("Fotografía del producto")

        CamaraProducto(
            alTomarFoto = { foto = it }
        )

        Button(
            onClick = {
                intento = true

                val producto = Producto(
                    nombre.trim(),
                    stock.toIntOrNull() ?: -1,
                    minimo.toIntOrNull() ?: -1,
                    foto,
                    existente?.id
                )

                viewModel.guardarProducto(producto) { correcto ->
                    if (correcto) volver()
                }
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar producto")
        }

        MensajeEstado(viewModel)

        OutlinedButton(onClick = volver, modifier = Modifier.fillMaxWidth()) {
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
    val rol = viewModel.rol

    // Cada rol solo ve los tipos de movimiento que puede registrar
    val tipos = listOfNotNull(
        if (rol.registraEntradas) "Entrada" else null,
        if (rol.registraSalidas) "Salida" else null
    )

    var producto by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf(tipos.firstOrNull() ?: "") }
    var cantidad by remember { mutableStateOf("") }
    var observacion by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(false) }

    val errorProducto = if (intento) ValidadorMovimiento.validarProducto(producto) else ""
    val errorCantidad = if (intento) ValidadorMovimiento.validarCantidad(cantidad) else ""

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Registrar movimiento", style = MaterialTheme.typography.headlineMedium)

        SelectorLista(
            "Producto",
            viewModel.productos.map { it.nombre },
            producto,
            { producto = it },
            errorProducto
        )

        SelectorLista("Tipo de movimiento", tipos, tipo, { tipo = it })

        CampoTexto(
            cantidad, { cantidad = it }, "Cantidad", Icons.Default.Add,
            errorCantidad, teclado = KeyboardType.Number
        )

        CampoTexto(
            observacion, { observacion = it }, "Observación", Icons.Default.Info
        )

        Button(
            onClick = {
                intento = true

                if (ValidadorMovimiento.validarProducto(producto).isEmpty() &&
                    ValidadorMovimiento.validarCantidad(cantidad).isEmpty()
                ) {
                    viewModel.registrarMovimiento(tipo, producto, cantidad, observacion) { correcto ->
                        if (correcto) {
                            producto = ""
                            cantidad = ""
                            observacion = ""
                            intento = false
                        }
                    }
                }
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar movimiento")
        }

        MensajeEstado(viewModel)

        OutlinedButton(onClick = historial, modifier = Modifier.fillMaxWidth()) {
            Text("Ver historial")
        }

        OutlinedButton(onClick = volver, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}

@Composable
fun PantallaHistorial(
    viewModel: InventarioViewModel,
    volver: () -> Unit
) {
    val rol = viewModel.rol

    var editando by remember { mutableStateOf<Movimiento?>(null) }
    var cantidad by remember { mutableStateOf("") }
    var observacion by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(false) }

    val errorCantidad = if (intento) ValidadorMovimiento.validarCantidad(cantidad) else ""

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Historial de movimientos", style = MaterialTheme.typography.headlineMedium)

        val movimientoEditado = editando

        AnimatedVisibility(visible = movimientoEditado != null) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Editando movimiento de ${movimientoEditado?.producto ?: ""}")

                CampoTexto(
                    cantidad, { cantidad = it }, "Cantidad", Icons.Default.Edit,
                    errorCantidad, teclado = KeyboardType.Number
                )

                CampoTexto(
                    observacion, { observacion = it }, "Observación", Icons.Default.Info
                )

                Row {
                    Button(onClick = {
                        intento = true

                        if (movimientoEditado != null &&
                            ValidadorMovimiento.validarCantidad(cantidad).isEmpty()
                        ) {
                            viewModel.editarMovimiento(
                                movimientoEditado, cantidad, observacion
                            ) { correcto ->
                                if (correcto) {
                                    editando = null
                                    intento = false
                                }
                            }
                        }
                    }) {
                        Text("Guardar cambios")
                    }

                    TextButton(onClick = {
                        editando = null
                        intento = false
                    }) {
                        Text("Cancelar")
                    }
                }
            }
        }

        MensajeEstado(viewModel)

        viewModel.movimientos.forEach { movimiento ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 5.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("Producto: ${movimiento.producto}")
                    Text("Tipo: ${movimiento.tipo}")
                    Text("Cantidad: ${movimiento.cantidad}")
                    Text("Observación: ${movimiento.observacion}")

                    if (rol.editaMovimientos) {
                        Row {
                            TextButton(onClick = {
                                editando = movimiento
                                cantidad = movimiento.cantidad.toString()
                                observacion = movimiento.observacion
                                intento = false
                            }) {
                                Text("Editar")
                            }

                            TextButton(onClick = { viewModel.eliminarMovimiento(movimiento) }) {
                                Text("Eliminar")
                            }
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
