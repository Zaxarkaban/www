package com.example.a2_vers.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a2_vers.data.repository.BirthdayRepository
import com.example.a2_vers.domain.model.Birthday
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BirthdayListViewModel(
    private val repository: BirthdayRepository
) : ViewModel() {
    
    // список дней рождения, который видит UI
    private val _birthdays = MutableStateFlow<List<Birthday>>(emptyList())
    val birthdays: StateFlow<List<Birthday>> = _birthdays.asStateFlow()
    
    // показывать ли загрузку
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // при создании ViewModel сразу загружаем данные
    init {
        loadBirthdays()
    }
    
    // загружаем список из базы
    private fun loadBirthdays() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.getAllBirthdays().collect { list ->
                    // сортируем по ближайшей дате
                    val sorted = list.sortedBy { it.getNextBirthday().time }
                    _birthdays.value = sorted
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }
    
    // удаляем день рождения
    fun deleteBirthday(birthday: Birthday) {
        viewModelScope.launch {
            repository.deleteBirthday(birthday)
        }
    }
}
