package com.example.a2_vers.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Модель дня рождения для базы данных Room
 * Простая структура с основными полями
 */
@Entity(tableName = "birthdays")
data class BirthdayEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,                    // Имя человека
    val birthday: Long,                   // Дата рождения (timestamp)
    val note: String? = null,            // Заметка (необязательно)
    val reminderDays: Int = 1             // За сколько дней напоминать
)
