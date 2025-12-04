package com.example.a2_vers.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.a2_vers.ui.components.BirthdayCard
import com.example.a2_vers.ui.viewmodel.BirthdayListViewModel

/**
 * Экран списка дней рождения
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthdayListScreen(
    viewModel: BirthdayListViewModel,
    onAddClick: () -> Unit,
    onEditClick: (Long) -> Unit
) {
    val birthdays by viewModel.birthdays.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Дни рождения") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, "Добавить")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                birthdays.isEmpty() -> {
                    EmptyState(onAddClick, modifier = Modifier.fillMaxSize())
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(birthdays, key = { it.id }) { birthday ->
                            BirthdayCard(
                                birthday = birthday,
                                onEdit = { onEditClick(birthday.id) },
                                onDelete = { viewModel.deleteBirthday(birthday) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState(onAddClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Нет дней рождения",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onAddClick) {
            Icon(Icons.Default.Add, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Добавить день рождения")
        }
    }
}
