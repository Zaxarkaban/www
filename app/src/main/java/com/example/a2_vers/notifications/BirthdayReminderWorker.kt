package com.example.a2_vers.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.a2_vers.data.local.database.BirthdayDatabase
import com.example.a2_vers.data.mapper.BirthdayMapper
import kotlinx.coroutines.flow.first

/**
 * Фоновая задача для проверки дней рождения
 * Запускается WorkManager каждый час
 */
class BirthdayReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            val database = BirthdayDatabase.getDatabase(applicationContext)
            val dao = database.birthdayDao()
            val notificationHelper = NotificationHelper(applicationContext)
            
            // Получаем все дни рождения
            val entities = dao.getAllBirthdays().first()
            val birthdays = BirthdayMapper.toDomainList(entities)
            
            val currentTime = System.currentTimeMillis()
            
            // Проверяем каждое напоминание
            birthdays.forEach { birthday ->
                val reminderTime = birthday.getReminderTime()
                
                if (reminderTime != null) {
                    val reminderTimeMillis = reminderTime.time
                    
                    // Если время напоминания наступило (с допуском в 1 час)
                    if (reminderTimeMillis <= currentTime && 
                        reminderTimeMillis >= currentTime - 3600000) {
                        
                        val daysUntil = birthday.getDaysUntilBirthday()
                        notificationHelper.showBirthdayReminder(
                            name = birthday.name,
                            daysUntil = daysUntil
                        )
                    }
                }
            }
            
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
