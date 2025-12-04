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

class BirthdayEditViewModel(
    private val repository: BirthdayRepository
) : ViewModel() {
    
    // поля формы
    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()
    
    private val _birthday = MutableStateFlow<Date?>(null)
    val birthday: StateFlow<Date?> = _birthday.asStateFlow()
    
    private val _note = MutableStateFlow("")
    val note: StateFlow<String> = _note.asStateFlow()
    
    private val _reminderDays = MutableStateFlow(1)
    val reminderDays: StateFlow<Int> = _reminderDays.asStateFlow()
    
    // id для редактирования, 0 если новый
    private val _birthdayId = MutableStateFlow(0L)
    
    // успешно ли сохранили
    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()
    
    // загружаем данные для редактирования
    fun loadBirthday(id: Long) {
        viewModelScope.launch {
            val birthday = repository.getBirthdayById(id)
            if (birthday != null) {
                _birthdayId.value = birthday.id
                _name.value = birthday.name
                _birthday.value = birthday.birthday
                if (birthday.note != null) {
                    _note.value = birthday.note
                } else {
                    _note.value = ""
                }
                _reminderDays.value = birthday.reminderDays
            }
        }
    }
    
    // обновляем поля когда пользователь вводит
    fun updateName(newName: String) {
        _name.value = newName
    }
    
    fun updateBirthday(date: Date) {
        _birthday.value = date
    }
    
    fun updateNote(newNote: String) {
        _note.value = newNote
    }
    
    fun updateReminderDays(days: Int) {
        _reminderDays.value = days
    }
    
    // сохраняем в базу
    fun saveBirthday() {
        // проверяем что все заполнено
        if (_name.value.isBlank() || _birthday.value == null) {
            return
        }
        
        viewModelScope.launch {
            // заметка может быть пустой
            var noteValue: String? = null
            if (_note.value.isNotBlank()) {
                noteValue = _note.value
            }
            
            val birthday = Birthday(
                id = _birthdayId.value,
                name = _name.value.trim(),
                birthday = _birthday.value!!,
                note = noteValue,
                reminderDays = _reminderDays.value
            )
            
            repository.saveBirthday(birthday)
            _saveSuccess.value = true
        }
    }
    
    // очищаем форму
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
