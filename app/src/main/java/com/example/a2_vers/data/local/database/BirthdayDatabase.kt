package com.example.a2_vers.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.a2_vers.data.local.dao.BirthdayDao
import com.example.a2_vers.data.local.entity.BirthdayEntity

/**
 * База данных Room
 * Singleton - один экземпляр на все приложение
 */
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
        
        fun getDatabase(context: Context): BirthdayDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BirthdayDatabase::class.java,
                    "birthday_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
