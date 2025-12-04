package com.example.a2_vers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.a2_vers.data.repository.BirthdayRepository
import com.example.a2_vers.notifications.NotificationScheduler
import com.example.a2_vers.ui.viewmodel.BirthdayEditViewModel
import com.example.a2_vers.ui.viewmodel.BirthdayListViewModel

/**
 * Фабрика для создания ViewModels с зависимостями
 */
class ViewModelFactory(
    private val repository: BirthdayRepository,
    private val notificationScheduler: NotificationScheduler
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(BirthdayListViewModel::class.java) -> {
                BirthdayListViewModel(repository) as T
            }
            modelClass.isAssignableFrom(BirthdayEditViewModel::class.java) -> {
                BirthdayEditViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
