package com.example.inventariomovilti

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object NotificadorStock {

    private const val CANAL = "stock_bajo"

    // Recurso nativo: vibrador del telefono (VIBRATE es un permiso normal, no se pide en pantalla)
    @Suppress("DEPRECATION")
    private fun vibrar(context: Context) {
        try {
            val vibrador: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val administrador = context.getSystemService(
                    Context.VIBRATOR_MANAGER_SERVICE
                ) as VibratorManager
                administrador.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            if (!vibrador.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrador.vibrate(
                    VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                vibrador.vibrate(400)
            }
        } catch (e: SecurityException) {
            // Si el sistema no deja vibrar, el aviso sigue funcionando sin vibracion
        }
    }

    @SuppressLint("MissingPermission")
    fun avisar(context: Context, producto: String) {

        // La vibracion no depende del permiso de notificaciones
        vibrar(context)

        // El permiso de notificaciones solo existe desde Android 13
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        // Los canales de notificacion solo existen desde Android 8
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val administrador = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            administrador.createNotificationChannel(
                NotificationChannel(
                    CANAL,
                    "Alertas de inventario",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }

        val aviso = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Stock bajo")
            .setContentText("$producto necesita reposición")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(
            producto.hashCode(),
            aviso
        )
    }
}
