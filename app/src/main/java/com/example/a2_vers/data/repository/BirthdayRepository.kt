package com.example.a2_vers.data.repository

import com.example.a2_vers.data.local.dao.BirthdayDao
import com.example.a2_vers.data.mapper.BirthdayMapper
import com.example.a2_vers.domain.model.Birthday
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Репозиторий - единая точка доступа к данным
 * Скрывает детали работы с базой данных
 */
class BirthdayRepository(
    private val birthdayDao: BirthdayDao
) {
    // Получить все дни рождения
    fun getAllBirthdays(): Flow<List<Birthday>> {
        return birthdayDao.getAllBirthdays()
            .map { entities -> BirthdayMapper.toDomainList(entities) }
    }
    
    // Получить по ID
    suspend fun getBirthdayById(id: Long): Birthday? {
        return birthdayDao.getBirthdayById(id)?.let { 
            BirthdayMapper.toDomain(it) 
        }
    }
    
    // Сохранить (добавить или обновить)
    suspend fun saveBirthday(birthday: Birthday): Long {
        val entity = BirthdayMapper.toEntity(birthday)
        return if (birthday.id == 0L) {
            // Новый день рождения
            birthdayDao.insertBirthday(entity)
        } else {
            // Обновление существующего
            birthdayDao.updateBirthday(entity)
            birthday.id
        }
    }
    
    // Удалить
    suspend fun deleteBirthday(birthday: Birthday) {
        val entity = BirthdayMapper.toEntity(birthday)
        birthdayDao.deleteBirthday(entity)
    }
}
