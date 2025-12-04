package com.example.a2_vers.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a2_vers.data.repository.BirthdayRepository
import com.example.a2_vers.domain.model.Birthday
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

/**
 * ViewModel для экрана добавления/редактирования
 * Управляет формой ввода
 */
class BirthdayEditViewModel(
    private val repository: BirthdayRepository
) : ViewModel() {
    
    // Поля формы
    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()
    
    private val _birthday = MutableStateFlow<Date?>(null)
    val birthday: StateFlow<Date?> = _birthday.asStateFlow()
    
    private val _note = MutableStateFlow("")
    val note: StateFlow<String> = _note.asStateFlow()
    
    private val _reminderDays = MutableStateFlow(1)
    val reminderDays: StateFlow<Int> = _reminderDays.asStateFlow()
    
    // ID редактируемого дня рождения (0 для нового)
    private val _birthdayId = MutableStateFlow(0L)
    
    // Сохранение
    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()
    
    // Загружает данные для редактирования
    fun loadBirthday(id: Long) {
        viewModelScope.launch {
            val birthday = repository.getBirthdayById(id)
            if (birthday != null) {
                _birthdayId.value = birthday.id
                _name.value = birthday.name
                _birthday.value = birthday.birthday
                _note.value = birthday.note ?: ""
                _reminderDays.value = birthday.reminderDays
            }
        }
    }
    
    // Обновляет поля
    fun updateName(newName: String) { _name.value = newName }
    fun updateBirthday(date: Date) { _birthday.value = date }
    fun updateNote(newNote: String) { _note.value = newNote }
    fun updateReminderDays(days: Int) { _reminderDays.value = days }
    
    // Сохраняет день рождения
    fun saveBirthday() {
        if (_name.value.isBlank() || _birthday.value == null) return
        
        viewModelScope.launch {
            val birthday = Birthday(
                id = _birthdayId.value,
                name = _name.value.trim(),
                birthday = _birthday.value!!,
                note = _note.value.takeIf { it.isNotBlank() },
                reminderDays = _reminderDays.value
            )
            
            repository.saveBirthday(birthday)
            _saveSuccess.value = true
        }
    }
    
    // Сбрасывает форму
    fun resetForm() {
        _name.value = ""
        _birthday.value = null
        _note.value = ""
        _reminderDays.value = 1
        _birthdayId.value = 0L
        _saveSuccess.value = false
    }
    
    fun resetSaveSuccess() {
        _saveSuccess.value = false
    }
}
