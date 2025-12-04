package com.example.a2_vers.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.*

// диалог выбора даты
@Composable
fun DatePickerDialog(
    onDateSelected: (Date) -> Unit,
    onDismiss: () -> Unit,
    initialDate: Date? = null
) {
    val calendar = Calendar.getInstance()
    if (initialDate != null) {
        calendar.time = initialDate
    }
    
    // выбранные значения
    var selectedYear by remember { mutableStateOf(calendar.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableStateOf(calendar.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выберите дату рождения") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // выбор года
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Год:")
                    var yearText by remember { mutableStateOf(selectedYear.toString()) }
                    TextField(
                        value = yearText,
                        onValueChange = { newValue ->
                            // только цифры, максимум 4 символа
                            if (newValue.all { it.isDigit() } && newValue.length <= 4) {
                                yearText = newValue
                                val year = newValue.toIntOrNull()
                                if (year != null && year >= 1900 && year <= 2100) {
                                    selectedYear = year
                                }
                            }
                        },
                        modifier = Modifier.width(100.dp)
                    )
                }
                
                // выбор месяца
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Месяц:")
                    val months = listOf(
                        "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
                        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
                    )
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        Button(onClick = { expanded = true }) {
                            Text(months[selectedMonth])
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            months.forEachIndexed { index, month ->
                                DropdownMenuItem(
                                    text = { Text(month) },
                                    onClick = {
                                        selectedMonth = index
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                
                // выбор дня
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("День:")
                    var dayText by remember { mutableStateOf(selectedDay.toString()) }
                    TextField(
                        value = dayText,
                        onValueChange = { newValue ->
                            // проверяем что день правильный для выбранного месяца
                            if (newValue.all { it.isDigit() } && newValue.length <= 2) {
                                dayText = newValue
                                val day = newValue.toIntOrNull()
                                if (day != null) {
                                    val maxDayCalendar = Calendar.getInstance()
                                    maxDayCalendar.set(selectedYear, selectedMonth, 1)
                                    val maxDay = maxDayCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
                                    if (day >= 1 && day <= maxDay) {
                                        selectedDay = day
                                    }
                                }
                            }
                        },
                        modifier = Modifier.width(100.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val selectedDateCalendar = Calendar.getInstance()
                    selectedDateCalendar.set(selectedYear, selectedMonth, selectedDay, 0, 0, 0)
                    selectedDateCalendar.set(Calendar.MILLISECOND, 0)
                    val selectedDate = selectedDateCalendar.time
                    onDateSelected(selectedDate)
                }
            ) {
                Text("ОК")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

