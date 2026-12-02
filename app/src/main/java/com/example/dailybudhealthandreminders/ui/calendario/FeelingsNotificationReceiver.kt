package com.example.dailybudhealthandreminders.ui.calendario

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.dailybudhealthandreminders.R
import com.example.dailybudhealthandreminders.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FeelingsNotificationReceiver : BroadcastReceiver() {
    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("EXTRA_TITLE") ?: "Evento"
        val message = intent.getStringExtra("EXTRA_MESSAGE") ?: "Recordatorio"
        val notificationId = intent.getIntExtra("EXTRA_ID", System.currentTimeMillis().toInt())
        val eventId = intent.getIntExtra("EXTRA_EVENT_ID", -1)

        val channelId = "feelings_channel"
        val name = "Eventos y Diarios"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(channelId, name, importance).apply {
            description = "Canal para notificaciones de eventos"
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val notificationManagerCompat = NotificationManagerCompat.from(context)
        notificationManagerCompat.notify(notificationId, builder.build())

        if (eventId != -1) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    AppDatabase.obtener(context).eventoCalendarioDao().eliminarPorId(eventId)
                } catch (_: Exception) {
                }
            }
        }
    }
}
