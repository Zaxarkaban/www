package com.example.a2_vers.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a2_vers.ui.components.DatePickerDialog
import com.example.a2_vers.ui.viewmodel.BirthdayEditViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Экран добавления/редактирования дня рождения
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthdayEditScreen(
    viewModel: BirthdayEditViewModel,
    birthdayId: Long? = null,
    onBack: () -> Unit
) {
    val name by viewModel.name.collectAsState()
    val birthday by viewModel.birthday.collectAsState()
    val note by viewModel.note.collectAsState()
    val reminderDays by viewModel.reminderDays.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()
    
    var showDatePicker by remember { mutableStateOf(false) }
    
    // Загружаем данные при редактировании
    LaunchedEffect(birthdayId) {
        if (birthdayId != null && birthdayId > 0) {
            viewModel.loadBirthday(birthdayId)
        } else {
            viewModel.resetForm()
        }
    }
    
    // Возвращаемся назад после сохранения
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            onBack()
        }
    }
    
    val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("ru"))
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (birthdayId != null && birthdayId > 0) "Редактировать" else "Добавить") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Имя
            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.updateName(it) },
                label = { Text("Имя *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            // Дата рождения
            OutlinedTextField(
                value = birthday?.let { dateFormat.format(it) } ?: "",
                onValueChange = { },
                label = { Text("Дата рождения *") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                trailingIcon = {
                    TextButton(onClick = { showDatePicker = true }) {
                        Text("Выбрать")
                    }
                }
            )
            
            // Заметка
            OutlinedTextField(
                value = note,
                onValueChange = { viewModel.updateNote(it) },
                label = { Text("Заметка") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            
            // Напоминание
            Text("Напоминание", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = reminderDays.toString(),
                onValueChange = {
                    it.toIntOrNull()?.takeIf { it >= 0 }?.let { days ->
                        viewModel.updateReminderDays(days)
                    }
                },
                label = { Text("За сколько дней напоминать") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            
            // Кнопка сохранения
            Button(
                onClick = { viewModel.saveBirthday() },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && birthday != null
            ) {
                Text("Сохранить")
            }
        }
        
        // Диалог выбора даты
        if (showDatePicker) {
            DatePickerDialog(
                onDateSelected = { date ->
                    viewModel.updateBirthday(date)
                    showDatePicker = false
                },
                onDismiss = { showDatePicker = false },
                initialDate = birthday
            )
        }
    }
}
