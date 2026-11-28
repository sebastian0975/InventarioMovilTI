package com.example.inventariomovilti

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.inventariomovilti.ui.screens.InventarioScreen
import com.example.inventariomovilti.ui.theme.InventarioMovilTITheme
import com.example.inventariomovilti.viewmodel.InventarioViewModel

class MainActivity : ComponentActivity() {

    private val permisoNotificaciones =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permisoNotificaciones.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        val viewModel = ViewModelProvider(this)
            .get(InventarioViewModel::class.java)

        viewModel.iniciar(applicationContext)

        setContent {
            InventarioMovilTITheme {
                InventarioScreen(viewModel)
            }
        }
    }
}