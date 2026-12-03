package com.example.dailybudhealthandreminders.ui.recordatorios

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.dailybudhealthandreminders.R

class ReminderReceiver : BroadcastReceiver() {
    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("EXTRA_ID", 0)
        val titulo = intent.getStringExtra("EXTRA_TITULO") ?: "Recordatorio"
        val cadaCantidad = intent.getIntExtra("EXTRA_CADA_CANTIDAD", 0)
        val cadaUnidad = intent.getStringExtra("EXTRA_CADA_UNIDAD") ?: "Dias"
        val triggerAtMillis = intent.getLongExtra("EXTRA_TRIGGER_TIME", System.currentTimeMillis())

        val channelId = "reminder_channel"
        val name = "Recordatorios"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(channelId, name, importance).apply {
            description = "Canal para notificaciones de recordatorios"
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("No te olvides!")
            .setContentText("Recuérdalo: $titulo")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val notificationManagerCompat = NotificationManagerCompat.from(context)
        try {
            notificationManagerCompat.notify(id, builder.build())
        } catch (_: Exception) {
        }

        if (cadaCantidad > 0) {
            val intervalMillis = when (cadaUnidad) {
                Unidad.Minutos.name -> cadaCantidad * 60 * 1000L
                Unidad.Horas.name -> cadaCantidad * 60 * 60 * 1000L
                Unidad.Dias.name -> cadaCantidad * 24 * 60 * 60 * 1000L
                else -> 0L
            }
            if (intervalMillis > 0) {
                val nextTriggerTime = maxOf(triggerAtMillis + intervalMillis, System.currentTimeMillis() + 1000L)
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                val nextIntent = Intent(context, ReminderReceiver::class.java).apply {
                    putExtra("EXTRA_ID", id)
                    putExtra("EXTRA_TITULO", titulo)
                    putExtra("EXTRA_CADA_CANTIDAD", cadaCantidad)
                    putExtra("EXTRA_CADA_UNIDAD", cadaUnidad)
                    putExtra("EXTRA_TRIGGER_TIME", nextTriggerTime)
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    id,
                    nextIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (alarmManager.canScheduleExactAlarms()) {
                            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTriggerTime, pendingIntent)
                        } else {
                            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTriggerTime, pendingIntent)
                        }
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTriggerTime, pendingIntent)
                    } else {
                        alarmManager.setExact(AlarmManager.RTC_WAKEUP, nextTriggerTime, pendingIntent)
                    }
                } catch (_: Exception) {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTriggerTime, pendingIntent)
                        } else {
                            alarmManager.set(AlarmManager.RTC_WAKEUP, nextTriggerTime, pendingIntent)
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }
}
