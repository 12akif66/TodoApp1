package com.example.todoapp.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.todoapp.data.TodoItem

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun scheduleTaskAlarm(todoItem: TodoItem) {
        if (todoItem.dueDateMillis == null) return // Tarih seçilmemişse alarm kurma

        // Geçmiş bir saate alarm kurulmasını engelle
        if (todoItem.dueDateMillis < System.currentTimeMillis()) return

        val intent = Intent(context, TaskAlarmReceiver::class.java).apply {
            putExtra("TASK_ID", todoItem.id)
            putExtra("TASK_TITLE", todoItem.title)
            putExtra("TASK_NOTES", todoItem.notes)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            todoItem.id, // Her görevin benzersiz ID'si ile pending intent oluşturulur
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Android 12 ve üzeri için kesin alarm yetkisi kontrolü
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    todoItem.dueDateMillis,
                    pendingIntent
                )
            } else {
                // İzin verilmemişse yaklaşık bir zamanda çalıştırır
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    todoItem.dueDateMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                todoItem.dueDateMillis,
                pendingIntent
            )
        }
    }

    fun cancelTaskAlarm(todoItem: TodoItem) {
        val intent = Intent(context, TaskAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            todoItem.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}