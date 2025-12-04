package com.example.a2_vers.data.local.dao

import androidx.room.*
import com.example.a2_vers.data.local.entity.BirthdayEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BirthdayDao {
    @Query("SELECT * FROM birthdays ORDER BY birthday ASC")
    fun getAllBirthdays(): Flow<List<BirthdayEntity>>
    
    @Query("SELECT * FROM birthdays WHERE id = :id")
    suspend fun getBirthdayById(id: Long): BirthdayEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBirthday(birthday: BirthdayEntity): Long
    
    @Update
    suspend fun updateBirthday(birthday: BirthdayEntity)
    
    @Delete
    suspend fun deleteBirthday(birthday: BirthdayEntity)
}
