package com.example.a2_vers.data.repository

import com.example.a2_vers.data.local.dao.BirthdayDao
import com.example.a2_vers.data.mapper.BirthdayMapper
import com.example.a2_vers.domain.model.Birthday
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// репозиторий - работа с базой данных
class BirthdayRepository(
    private val birthdayDao: BirthdayDao
) {
    // получаем все дни рождения
    fun getAllBirthdays(): Flow<List<Birthday>> {
        return birthdayDao.getAllBirthdays().map { entities ->
            // преобразуем из Entity в Domain
            BirthdayMapper.toDomainList(entities)
        }
    }
    
    // получаем один по id
    suspend fun getBirthdayById(id: Long): Birthday? {
        val entity = birthdayDao.getBirthdayById(id)
        if (entity != null) {
            return BirthdayMapper.toDomain(entity)
        }
        return null
    }
    
    // сохраняем или обновляем
    suspend fun saveBirthday(birthday: Birthday): Long {
        val entity = BirthdayMapper.toEntity(birthday)
        // если id = 0, то новый, иначе обновляем
        if (birthday.id == 0L) {
            return birthdayDao.insertBirthday(entity)
        } else {
            birthdayDao.updateBirthday(entity)
            return birthday.id
        }
    }
    
    // удаляем
    suspend fun deleteBirthday(birthday: Birthday) {
        val entity = BirthdayMapper.toEntity(birthday)
        birthdayDao.deleteBirthday(entity)
    }
}
