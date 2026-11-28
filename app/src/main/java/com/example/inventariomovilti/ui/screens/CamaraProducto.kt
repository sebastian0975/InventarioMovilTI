package com.example.inventariomovilti.ui.screens

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import java.io.File

@Composable
fun CamaraProducto(
    alTomarFoto: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var foto by remember { mutableStateOf<Bitmap?>(null) }

    val camara = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { imagen ->

        if (imagen != null) {
            foto = imagen

            val archivo = File(
                context.filesDir,
                "producto_${System.currentTimeMillis()}.jpg"
            )

            context.openFileOutput(
                archivo.name,
                Context.MODE_PRIVATE
            ).use {
                imagen.compress(Bitmap.CompressFormat.JPEG, 90, it)
            }

            alTomarFoto(archivo.absolutePath)
        }
    }

    Column {
        Button(onClick = { camara.launch(null) }) {
            Text("Tomar fotografía")
        }

        foto?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Foto del producto",
                modifier = Modifier.size(150.dp)
            )
        }
    }
}