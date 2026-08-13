package com.example.todoapp.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.todoapp.MainActivity // Uygulamayı açmak için import edildi

class TaskAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra("TASK_ID", 0)
        val taskTitle = intent.getStringExtra("TASK_TITLE") ?: "Görev Vakti!"
        val taskNotes = intent.getStringExtra("TASK_NOTES") ?: "Planladığınız görevin zamanı geldi."

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "task_alarms_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Görev Hatırlatıcıları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Zamanlanmış görevleriniz için bildirimler"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // 1. TIKLANINCA UYGULAMAYI AÇACAK OLAN INTENT
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val tapPendingIntent = PendingIntent.getActivity(
            context,
            taskId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 2. BİLDİRİMİN İNŞA EDİLMESİ
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(taskTitle)
            .setContentText(taskNotes)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true) // Tıklanınca bildirimi üst bardan siler
            .setContentIntent(tapPendingIntent) // Tıklanabilir özelliği ekler
            .setShowWhen(true) // 3. SAATİ GÖSTERİR
            .build()

        notificationManager.notify(taskId, notification)
    }
}