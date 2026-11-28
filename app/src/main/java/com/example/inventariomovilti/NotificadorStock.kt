package com.example.inventariomovilti

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object NotificadorStock {

    fun avisar(context: Context, producto: String) {

        val canal = "stock_bajo"

        val administrador = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        val notificacion = NotificationChannel(
            canal,
            "Alertas de inventario",
            NotificationManager.IMPORTANCE_DEFAULT
        )

        administrador.createNotificationChannel(notificacion)

        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        val aviso = NotificationCompat.Builder(context, canal)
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