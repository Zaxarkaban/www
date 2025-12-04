package com.example.a2_vers.domain.model

import java.util.Calendar
import java.util.Date

data class Birthday(
    val id: Long = 0,
    val name: String,
    val birthday: Date,
    val note: String? = null,
    val reminderDays: Int = 1
) {
    // когда будет следующий день рождения
    fun getNextBirthday(): Date {
        val calendar = Calendar.getInstance()
        val birthdayCalendar = Calendar.getInstance()
        birthdayCalendar.time = birthday
        
        val currentYear = calendar.get(Calendar.YEAR)
        val birthdayMonth = birthdayCalendar.get(Calendar.MONTH)
        val birthdayDay = birthdayCalendar.get(Calendar.DAY_OF_MONTH)
        
        // ставим на текущий год
        calendar.set(currentYear, birthdayMonth, birthdayDay, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        // если уже прошел, берем следующий год
        if (calendar.timeInMillis < System.currentTimeMillis()) {
            calendar.add(Calendar.YEAR, 1)
        }
        
        return calendar.time
    }
    
    // сколько лет будет на следующий день рождения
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
    
    // сколько дней осталось до дня рождения
    fun getDaysUntilBirthday(): Long {
        val nextBirthday = getNextBirthday()
        val currentTime = System.currentTimeMillis()
        val diff = nextBirthday.time - currentTime
        val oneDay = 1000 * 60 * 60 * 24 // миллисекунды в дне
        return diff / oneDay
    }
    
    // когда показывать напоминание
    fun getReminderTime(): Date? {
        val nextBirthday = getNextBirthday()
        val calendar = Calendar.getInstance()
        calendar.time = nextBirthday
        
        // вычитаем дни для напоминания
        calendar.add(Calendar.DAY_OF_YEAR, -reminderDays)
        
        // если уже прошло, не показываем
        if (calendar.timeInMillis < System.currentTimeMillis()) {
            return null
        }
        
        return calendar.time
    }
}
