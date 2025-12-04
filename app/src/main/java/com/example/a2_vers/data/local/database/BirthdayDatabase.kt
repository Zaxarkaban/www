package com.example.a2_vers.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.a2_vers.data.local.dao.BirthdayDao
import com.example.a2_vers.data.local.entity.BirthdayEntity

// база данных Room
@Database(
    entities = [BirthdayEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BirthdayDatabase : RoomDatabase() {
    abstract fun birthdayDao(): BirthdayDao
    
    companion object {
        @Volatile
        private var INSTANCE: BirthdayDatabase? = null
        
        // создаем базу только один раз (singleton)
        fun getDatabase(context: Context): BirthdayDatabase {
            if (INSTANCE != null) {
                return INSTANCE!!
            }
            synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BirthdayDatabase::class.java,
                    "birthday_database"
                )
                    .fallbackToDestructiveMigration() // при изменении версии пересоздаем
                    .build()
                INSTANCE = instance
                return instance
            }
        }
    }
}
