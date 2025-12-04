package com.example.a2_vers.domain.model

import java.util.Calendar
import java.util.Date

/**
 * Модель дня рождения для использования в приложении
 * Содержит логику вычисления следующего дня рождения
 */
data class Birthday(
    val id: Long = 0,
    val name: String,
    val birthday: Date,
    val note: String? = null,
    val reminderDays: Int = 1
) {
    /**
     * Вычисляет дату следующего дня рождения
     */
    fun getNextBirthday(): Date {
        val calendar = Calendar.getInstance()
        val birthdayCalendar = Calendar.getInstance().apply {
            time = birthday
        }
        
        val currentYear = calendar.get(Calendar.YEAR)
        val birthdayMonth = birthdayCalendar.get(Calendar.MONTH)
        val birthdayDay = birthdayCalendar.get(Calendar.DAY_OF_MONTH)
        
        // Устанавливаем дату на текущий год
        calendar.set(currentYear, birthdayMonth, birthdayDay, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        // Если день рождения уже прошел, берем следующий год
        if (calendar.timeInMillis < System.currentTimeMillis()) {
            calendar.add(Calendar.YEAR, 1)
        }
        
        return calendar.time
    }
    
    /**
     * Вычисляет возраст на следующий день рождения
     */
    fun getAgeOnNextBirthday(): Int {
        val calendar = Calendar.getInstance()
        calendar.time = birthday
        val birthYear = calendar.get(Calendar.YEAR)
        
        val nextBirthday = getNextBirthday()
        val nextBirthdayCalendar = Calendar.getInstance()
        nextBirthdayCalendar.time = nextBirthday
        val nextYear = nextBirthdayCalendar.get(Calendar.YEAR)
        
        return nextYear - birthYear
    }
    
    /**
     * Вычисляет количество дней до следующего дня рождения
     */
    fun getDaysUntilBirthday(): Long {
        val nextBirthday = getNextBirthday()
        val currentTime = System.currentTimeMillis()
        val diff = nextBirthday.time - currentTime
        return diff / (1000 * 60 * 60 * 24)
    }
    
    /**
     * Вычисляет дату и время для напоминания
     */
    fun getReminderTime(): Date? {
        val nextBirthday = getNextBirthday()
        val calendar = Calendar.getInstance()
        calendar.time = nextBirthday
        
        // Вычитаем дни для напоминания
        calendar.add(Calendar.DAY_OF_YEAR, -reminderDays)
        
        // Если время напоминания уже прошло, возвращаем null
        if (calendar.timeInMillis < System.currentTimeMillis()) {
            return null
        }
        
        return calendar.time
    }
}
