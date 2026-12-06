package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MatizDefaults
import com.example.data.TaskWithStatus
import com.example.data.local.MaintenanceTaskEntity
import com.example.ui.MatizUiState
import com.example.ui.theme.DangerRed
import com.example.ui.theme.OkGreen
import com.example.ui.theme.WarnAmber
import com.example.ui.theme.WarnAmberBg
import com.example.ui.theme.WarnAmberBorder
import com.example.util.DateHelper

@Composable
fun RemindersScreen(
    uiState: MatizUiState,
    onSelectCategory: (String) -> Unit,
    onCompleteTask: (MaintenanceTaskEntity) -> Unit,
    onDeleteTask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf("Sve") + MatizDefaults.TASK_CATEGORIES
    val filteredTasks = if (uiState.reminderCategoryFilter == "Sve") {
        uiState.tasks
    } else {
        uiState.tasks.filter { it.task.category == uiState.reminderCategoryFilter }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = uiState.reminderCategoryFilter == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat) },
                        modifier = Modifier.testTag("rem_cat_$cat")
                    )
                }
            }

            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.EventAvailable,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Nema podsjetnika u ovoj kategoriji.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Dodirnite gumb + za dodavanje novog podsjetnika.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTasks, key = { it.task.id }) { item ->
                        ReminderTaskCard(
                            item = item,
                            onComplete = { onCompleteTask(item.task) },
                            onDelete = { onDeleteTask(item.task.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderTaskCard(
    item: TaskWithStatus,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val t = item.task
    val isDue = item.status.isDue
    val statusParts = buildList {
        item.status.daysRemaining?.let { d ->
            add(if (d <= 0) "Rok istekao (${-d} d)" else "Preostalo: $d dana")
        }
        item.status.kmRemaining?.let { km ->
            add(if (km <= 0) "Prekoračeno ${-km} km" else "Preostalo: $km km")
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reminder_card_${t.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDue) WarnAmberBg else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDue) WarnAmberBorder else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = t.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = t.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isDue) Color(0xFF1A1C1E) else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_task_${t.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Obriši podsjetnik",
                        tint = DangerRed
                    )
                }
            }

            if (t.notes.isNotBlank()) {
                Text(
                    text = t.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDue) Color(0xFF4A4E54) else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text(
                text = "Zadnje: ${DateHelper.formatHrDate(t.lastDoneDate)} • ${t.lastDoneKm} km",
                style = MaterialTheme.typography.bodySmall,
                color = if (isDue) Color(0xFF5A5E65) else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = statusParts.joinToString("  •  "),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDue) WarnAmber else OkGreen
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("complete_task_${t.id}"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Označi kao obavljeno danas")
            }
        }
    }
}
