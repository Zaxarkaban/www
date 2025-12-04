package com.example.a2_vers.data.mapper

import com.example.a2_vers.data.local.entity.BirthdayEntity
import com.example.a2_vers.domain.model.Birthday
import java.util.Date

// преобразует между Entity (база данных) и Domain (приложение)
object BirthdayMapper {
    // из базы в приложение
    fun toDomain(entity: BirthdayEntity): Birthday {
        return Birthday(
            id = entity.id,
            name = entity.name,
            birthday = Date(entity.birthday), // Long в Date
            note = entity.note,
            reminderDays = entity.reminderDays
        )
    }
    
    // из приложения в базу
    fun toEntity(domain: Birthday): BirthdayEntity {
        return BirthdayEntity(
            id = domain.id,
            name = domain.name,
            birthday = domain.birthday.time, // Date в Long
            note = domain.note,
            reminderDays = domain.reminderDays
        )
    }
    
    // список из базы в список для приложения
    fun toDomainList(entities: List<BirthdayEntity>): List<Birthday> {
        val result = mutableListOf<Birthday>()
        for (entity in entities) {
            result.add(toDomain(entity))
        }
        return result
    }
}
