package com.example.a2_vers.data.mapper

import com.example.a2_vers.data.local.entity.BirthdayEntity
import com.example.a2_vers.domain.model.Birthday
import java.util.Date

/**
 * Преобразует данные между Entity (база данных) и Domain (приложение)
 */
object BirthdayMapper {
    // Из базы данных в модель приложения
    fun toDomain(entity: BirthdayEntity): Birthday {
        return Birthday(
            id = entity.id,
            name = entity.name,
            birthday = Date(entity.birthday),
            note = entity.note,
            reminderDays = entity.reminderDays
        )
    }
    
    // Из модели приложения в базу данных
    fun toEntity(domain: Birthday): BirthdayEntity {
        return BirthdayEntity(
            id = domain.id,
            name = domain.name,
            birthday = domain.birthday.time,
            note = domain.note,
            reminderDays = domain.reminderDays
        )
    }
    
    // Преобразует список
    fun toDomainList(entities: List<BirthdayEntity>): List<Birthday> {
        return entities.map { toDomain(it) }
    }
}
