package com.example.a2_vers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.a2_vers.data.repository.BirthdayRepository
import com.example.a2_vers.notifications.NotificationScheduler
import com.example.a2_vers.ui.viewmodel.BirthdayEditViewModel
import com.example.a2_vers.ui.viewmodel.BirthdayListViewModel

// фабрика для создания ViewModels (нужно чтобы передать repository)
class ViewModelFactory(
    private val repository: BirthdayRepository,
    private val notificationScheduler: NotificationScheduler
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // создаем нужный ViewModel
        if (modelClass.isAssignableFrom(BirthdayListViewModel::class.java)) {
            return BirthdayListViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(BirthdayEditViewModel::class.java)) {
            return BirthdayEditViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
