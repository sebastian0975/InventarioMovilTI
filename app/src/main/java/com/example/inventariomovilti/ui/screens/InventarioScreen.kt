package com.example.inventariomovilti.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.inventariomovilti.viewmodel.InventarioViewModel

@Composable
fun InventarioScreen(viewModel: InventarioViewModel) {

    val navegacion = rememberNavController()

    NavHost(
        navController = navegacion,
        startDestination = "inventario"
    ) {

        composable("inventario") {

            Scaffold(
                floatingActionButton = {
                    Column {
                        FloatingActionButton(
                            onClick = {
                                navegacion.navigate("usuarios")
                            }
                        ) {
                            Text("USUARIOS")
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        FloatingActionButton(
                            onClick = {
                                navegacion.navigate("externos")
                            }
                        ) {
                            Text("API")
                        }
                    }
                }
            ) { espacio ->

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(espacio)
                ) {
                    PantallaInventario(
                        viewModel,
                        { navegacion.navigate("producto") },
                        { navegacion.navigate("movimientos") }
                    )
                }
            }
        }

        composable("producto") {
            PantallaProducto(viewModel) {
                navegacion.popBackStack()
            }
        }

        composable("movimientos") {
            PantallaMovimientos(
                viewModel,
                { navegacion.navigate("historial") },
                { navegacion.popBackStack() }
            )
        }

        composable("historial") {
            PantallaHistorial(viewModel) {
                navegacion.popBackStack()
            }
        }

        composable("externos") {
            ProductosExternosScreen()
        }

        composable("usuarios") {
            UsuariosScreen(viewModel) {
                navegacion.popBackStack()
            }
        }
    }
}