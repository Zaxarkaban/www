package com.example.a2_vers

import android.app.Application
import com.example.a2_vers.data.local.database.BirthdayDatabase
import com.example.a2_vers.data.repository.BirthdayRepository
import com.example.a2_vers.notifications.NotificationScheduler

/**
 * Application класс - инициализирует компоненты при запуске приложения
 */
class BirthdayApp : Application() {
    // База данных
    val database by lazy { BirthdayDatabase.getDatabase(this) }
    
    // Репозиторий для работы с данными
    val birthdayRepository by lazy { 
        BirthdayRepository(database.birthdayDao()) 
    }
    
    // Планировщик уведомлений
    val notificationScheduler by lazy { 
        NotificationScheduler(this) 
    }
    
    override fun onCreate() {
        super.onCreate()
        // Запускаем периодическую проверку уведомлений
        notificationScheduler.startPeriodicCheck()
    }
}
