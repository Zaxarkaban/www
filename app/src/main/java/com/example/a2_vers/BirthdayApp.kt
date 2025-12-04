package com.example.a2_vers

import android.app.Application
import com.example.a2_vers.data.local.database.BirthdayDatabase
import com.example.a2_vers.data.repository.BirthdayRepository
import com.example.a2_vers.notifications.NotificationScheduler

class BirthdayApp : Application() {
    // создаем базу данных (только один раз)
    val database by lazy { BirthdayDatabase.getDatabase(this) }
    
    // создаем репозиторий для работы с данными
    val birthdayRepository by lazy { 
        BirthdayRepository(database.birthdayDao()) 
    }
    
    // планировщик уведомлений
    val notificationScheduler by lazy { 
        NotificationScheduler(this) 
    }
    
    override fun onCreate() {
        super.onCreate()
        // запускаем проверку уведомлений каждый час
        notificationScheduler.startPeriodicCheck()
    }
}
