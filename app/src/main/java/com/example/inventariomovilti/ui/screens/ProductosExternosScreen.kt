package com.example.inventariomovilti.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.inventariomovilti.api.RetrofitExterno
import com.example.inventariomovilti.api.ProductoExterno
import com.example.inventariomovilti.api.RespuestaExterna
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun ProductosExternosScreen() {

    var productos by remember { mutableStateOf(emptyList<ProductoExterno>()) }
    var mensaje by remember { mutableStateOf("Presiona el botón para consultar productos") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Productos externos",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = {
            mensaje = "Cargando productos..."

            RetrofitExterno.api.obtenerProductos().enqueue(
                object : Callback<RespuestaExterna> {
                    override fun onResponse(
                        call: Call<RespuestaExterna>,
                        response: Response<RespuestaExterna>
                    ) {
                        if (response.isSuccessful) {
                            productos = response.body()?.products ?: emptyList()
                            mensaje = "Productos encontrados: ${productos.size}"
                        } else {
                            mensaje = "Error al consultar productos"
                        }
                    }

                    override fun onFailure(
                        call: Call<RespuestaExterna>,
                        t: Throwable
                    ) {
                        mensaje = "Error de conexión"
                    }
                }
            )
        }) {
            Text("Consultar productos")
        }

        Text(mensaje)

        LazyColumn {
            items(productos) { producto ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(producto.title)
                        Text("Precio: $${producto.price}")
                        Text("Categoría: ${producto.category}")
                    }
                }
            }
        }
    }
}