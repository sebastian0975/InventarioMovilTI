package com.example.inventariomovilti.ui.screens

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.inventariomovilti.viewmodel.InventarioViewModel

@Composable
fun InventarioScreen(viewModel: InventarioViewModel) {

    val navegacion = rememberNavController()

    NavHost(
        navController = navegacion,
        startDestination = "login",
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
    ) {

        composable("login") {
            PantallaLogin(
                viewModel,
                irARegistro = { navegacion.navigate("registro") },
                irARecuperar = { navegacion.navigate("recuperar") },
                entrar = {
                    navegacion.navigate("inventario") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("registro") {
            PantallaRegistro(viewModel) { navegacion.popBackStack() }
        }

        composable("recuperar") {
            PantallaRecuperar(viewModel) { navegacion.popBackStack() }
        }

        composable("inventario") {
            PantallaInventario(
                viewModel,
                irA = { navegacion.navigate(it) },
                cerrarSesion = {
                    viewModel.cerrarSesion()
                    navegacion.navigate("login") {
                        popUpTo("inventario") { inclusive = true }
                    }
                }
            )
        }

        // El id -1 significa producto nuevo
        composable(
            "producto/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entrada ->
            PantallaProducto(
                viewModel,
                entrada.arguments?.getLong("id") ?: -1L
            ) { navegacion.popBackStack() }
        }

        composable("movimientos") {
            PantallaMovimientos(
                viewModel,
                { navegacion.navigate("historial") },
                { navegacion.popBackStack() }
            )
        }

        composable("historial") {
            PantallaHistorial(viewModel) { navegacion.popBackStack() }
        }

        composable("usuarios") {
            UsuariosScreen(viewModel) { navegacion.popBackStack() }
        }

        composable("perfil") {
            PantallaPerfil(viewModel) { navegacion.popBackStack() }
        }

        composable("externos") {
            ProductosExternosScreen()
        }
    }
}
