package com.example.a2_vers.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a2_vers.domain.model.Birthday
import java.text.SimpleDateFormat
import java.util.*

/**
 * Карточка дня рождения
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthdayCard(
    birthday: Birthday,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("ru"))
    val nextBirthday = birthday.getNextBirthday()
    val daysUntil = birthday.getDaysUntilBirthday()
    val age = birthday.getAgeOnNextBirthday()
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        onClick = onEdit
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Заголовок с именем и кнопками
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Cake,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = birthday.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, "Редактировать")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, "Удалить", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))
            
            // Информация
            Text(
                text = "Дата рождения: ${dateFormat.format(birthday.birthday)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Следующий день рождения: ${dateFormat.format(nextBirthday)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Возраст: $age ${getAgeText(age)}",
                style = MaterialTheme.typography.bodyMedium
            )
            
            // Оставшееся время
            if (daysUntil >= 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (daysUntil > 0) {
                            "Осталось: $daysUntil ${getDaysText(daysUntil)}"
                        } else {
                            "День рождения сегодня! 🎉"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            
            // Заметка
            birthday.note?.takeIf { it.isNotBlank() }?.let { note ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Вспомогательные функции для правильных форм слов
private fun getAgeText(age: Int): String = when {
    age % 10 == 1 && age % 100 != 11 -> "год"
    age % 10 in 2..4 && age % 100 !in 12..14 -> "года"
    else -> "лет"
}

private fun getDaysText(days: Long): String = when {
    days % 10 == 1L && days % 100 != 11L -> "день"
    days % 10 in 2..4 && days % 100 !in 12..14 -> "дня"
    else -> "дней"
}
