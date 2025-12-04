package com.example.a2_vers.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.a2_vers.data.local.database.BirthdayDatabase
import com.example.a2_vers.data.mapper.BirthdayMapper
import kotlinx.coroutines.flow.first

// фоновая задача, проверяет дни рождения каждый час
class BirthdayReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            val database = BirthdayDatabase.getDatabase(applicationContext)
            val dao = database.birthdayDao()
            val notificationHelper = NotificationHelper(applicationContext)
            
            // получаем все дни рождения
            val entities = dao.getAllBirthdays().first()
            val birthdays = BirthdayMapper.toDomainList(entities)
            
            val currentTime = System.currentTimeMillis()
            
            // проверяем каждое напоминание
            for (birthday in birthdays) {
                val reminderTime = birthday.getReminderTime()
                
                if (reminderTime != null) {
                    val reminderTimeMillis = reminderTime.time
                    val oneHour = 3600000L
                    
                    // если время пришло (с допуском в час)
                    if (reminderTimeMillis <= currentTime && 
                        reminderTimeMillis >= currentTime - oneHour) {
                        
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
            Result.retry() // повторить при ошибке
        }
    }
}
