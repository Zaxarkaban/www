package com.example.a2_vers.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.a2_vers.MainActivity
import com.example.a2_vers.R

// показывает уведомления
class NotificationHelper(private val context: Context) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    companion object {
        const val CHANNEL_ID = "birthday_reminders"
        const val CHANNEL_NAME = "Напоминания о днях рождения"
    }
    
    init {
        createNotificationChannel()
    }
    
    // создаем канал для уведомлений (нужно для Android 8+)
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    // показываем уведомление о дне рождения
    fun showBirthdayReminder(name: String, daysUntil: Long) {
        val message: String
        if (daysUntil > 0) {
            message = "День рождения $name через $daysUntil ${getDaysText(daysUntil)}"
        } else {
            message = "День рождения $name сегодня! 🎉"
        }
        
        // при клике открываем приложение
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Напоминание о дне рождения")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // закрывается при клике
            .build()
        
        notificationManager.notify(name.hashCode(), notification)
    }
    
    // правильная форма слова
    private fun getDaysText(days: Long): String {
        if (days % 10 == 1L && days % 100 != 11L) {
            return "день"
        }
        if (days % 10 in 2..4 && days % 100 !in 12..14) {
            return "дня"
        }
        return "дней"
    }
}
