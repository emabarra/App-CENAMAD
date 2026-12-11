package com.example.movilesprueba.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.movilesprueba.R

private const val CHANNEL_LECTURA_ID = "cenamad_lectura_channel"
private const val CHANNEL_ALERTAS_ID = "cenamad_alertas_channel"

fun mostrarNotificacionLeerMasTarde(context: Context, tituloNoticia: String) {
    asegurarCanal(
        context = context,
        channelId = CHANNEL_LECTURA_ID,
        name = "Recordatorios de Lectura",
        descriptionText = "Notificaciones para leer noticias guardadas de CENAMAD"
    )
    enviarNotificacion(
        context = context,
        channelId = CHANNEL_LECTURA_ID,
        titulo = "Recordatorio: Leer más tarde",
        cuerpo = tituloNoticia
    )
}

fun mostrarNotificacionNovedadCenamad(
    context: Context,
    titulo: String,
    detalle: String
) {
    asegurarCanal(
        context = context,
        channelId = CHANNEL_ALERTAS_ID,
        name = "Alertas de Investigación y Proyectos",
        descriptionText = "Novedades personalizadas sobre madera, proyectos e indicadores CENAMAD"
    )
    enviarNotificacion(
        context = context,
        channelId = CHANNEL_ALERTAS_ID,
        titulo = titulo,
        cuerpo = detalle
    )
}

private fun asegurarCanal(
    context: Context,
    channelId: String,
    name: String,
    descriptionText: String
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            name,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = descriptionText
        }
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}

private fun enviarNotificacion(
    context: Context,
    channelId: String,
    titulo: String,
    cuerpo: String
) {
    val notificationId = (System.currentTimeMillis() and 0x7FFFFFFF).toInt()
    val builder = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.isologo_cenamad_solo)
        .setContentTitle(titulo)
        .setContentText(cuerpo)
        .setStyle(NotificationCompat.BigTextStyle().bigText(cuerpo))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)

    val tienePermiso = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

    if (tienePermiso) {
        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }
}
