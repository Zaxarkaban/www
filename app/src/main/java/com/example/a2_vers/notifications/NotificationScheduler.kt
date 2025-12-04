package com.example.a2_vers.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Планирует периодическую проверку дней рождения
 * Использует только WorkManager (проще, чем AlarmManager)
 */
class NotificationScheduler(private val context: Context) {
    private val workManager = WorkManager.getInstance(context)
    
    companion object {
        private const val WORK_NAME = "birthday_reminder_work"
    }
    
    /**
     * Запускает проверку каждый час
     */
    fun startPeriodicCheck() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(false)
            .build()
        
        val workRequest = PeriodicWorkRequestBuilder<BirthdayReminderWorker>(
            1, TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .build()
        
        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
