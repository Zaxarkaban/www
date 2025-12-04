package com.example.a2_vers.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a2_vers.data.repository.BirthdayRepository
import com.example.a2_vers.domain.model.Birthday
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * ViewModel для экрана списка дней рождения
 * Управляет состоянием списка
 */
class BirthdayListViewModel(
    private val repository: BirthdayRepository
) : ViewModel() {
    
    // Список дней рождения
    private val _birthdays = MutableStateFlow<List<Birthday>>(emptyList())
    val birthdays: StateFlow<List<Birthday>> = _birthdays.asStateFlow()
    
    // Загрузка
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    init {
        loadBirthdays()
    }
    
    // Загружает список из базы данных
    private fun loadBirthdays() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.getAllBirthdays()
                    .map { list ->
                        // Сортируем по ближайшей дате
                        list.sortedBy { it.getNextBirthday().time }
                    }
                    .collect { sortedList ->
                        _birthdays.value = sortedList
                        _isLoading.value = false
                    }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }
    
    // Удаляет день рождения
    fun deleteBirthday(birthday: Birthday) {
        viewModelScope.launch {
            repository.deleteBirthday(birthday)
        }
    }
}
