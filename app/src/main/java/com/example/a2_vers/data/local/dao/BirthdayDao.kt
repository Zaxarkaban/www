package com.example.a2_vers.data.local.dao

import androidx.room.*
import com.example.a2_vers.data.local.entity.BirthdayEntity
import kotlinx.coroutines.flow.Flow

/**
 * Интерфейс для работы с базой данных
 * Room автоматически создает реализацию
 */
@Dao
interface BirthdayDao {
    // Получить все дни рождения
    @Query("SELECT * FROM birthdays ORDER BY birthday ASC")
    fun getAllBirthdays(): Flow<List<BirthdayEntity>>
    
    // Получить по ID
    @Query("SELECT * FROM birthdays WHERE id = :id")
    suspend fun getBirthdayById(id: Long): BirthdayEntity?
    
    // Добавить новый
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBirthday(birthday: BirthdayEntity): Long
    
    // Обновить
    @Update
    suspend fun updateBirthday(birthday: BirthdayEntity)
    
    // Удалить
    @Delete
    suspend fun deleteBirthday(birthday: BirthdayEntity)
}
