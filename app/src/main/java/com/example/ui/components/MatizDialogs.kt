package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.MatizDefaults
import com.example.data.TaskWithStatus
import com.example.data.local.GaragePhotoEntity
import com.example.data.local.MaintenanceTaskEntity
import com.example.data.local.VehicleProfileEntity
import com.example.ui.GlobalSearchResult
import com.example.ui.theme.OkGreen
import com.example.ui.theme.WarnAmber
import com.example.util.DateHelper
import java.io.File

@Composable
fun EditProfileDialog(
    profile: VehicleProfileEntity,
    onDismiss: () -> Unit,
    onSave: (currentKm: Int, plate: String, vin: String) -> Unit
) {
    var kmText by remember { mutableStateOf(profile.currentKm.toString()) }
    var plateText by remember { mutableStateOf(profile.plateNumber) }
    var vinText by remember { mutableStateOf(profile.vinNumber) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ažuriraj podatke Matiza") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = kmText,
                    onValueChange = { kmText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Kilometraža (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_km_input")
                )
                OutlinedTextField(
                    value = plateText,
                    onValueChange = { plateText = it },
                    label = { Text("Registracija") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_plate_input")
                )
                OutlinedTextField(
                    value = vinText,
                    onValueChange = { vinText = it },
                    label = { Text("Broj šasije (VIN)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_vin_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val km = kmText.toIntOrNull() ?: profile.currentKm
                    onSave(km, plateText.trim(), vinText.trim())
                },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Spremi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Odustani")
            }
        }
    )
}

@Composable
fun CompleteTaskDialog(
    task: MaintenanceTaskEntity,
    currentKm: Int,
    onDismiss: () -> Unit,
    onConfirm: (cost: Double, notes: String) -> Unit
) {
    var costText by remember { mutableStateOf("0") }
    var notesText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Završi: ${task.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Bilježi se na trenutnoj kilometraži: $currentKm km",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text("Trošak (EUR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complete_cost_input")
                )
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Bilješka (npr. koje ulje/dijelovi)") },
                    placeholder = { Text("Opcionalno") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complete_notes_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cost = costText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    onConfirm(cost, notesText.trim())
                },
                modifier = Modifier.testTag("confirm_complete_task_button")
            ) {
                Text("Spremi u dnevnik")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Odustani")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, category: String, intervalDays: Int?, intervalKm: Int?, notes: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(MatizDefaults.TASK_CATEGORIES[2]) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var daysText by remember { mutableStateOf("30") }
    var kmText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novi podsjetnik") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Naziv") },
                    placeholder = { Text("npr. Čišćenje klime") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_task_title_input")
                )

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategorija") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        MatizDefaults.TASK_CATEGORIES.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    category = option
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = daysText,
                    onValueChange = { daysText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Ponavljaj svakih (dana)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = kmText,
                    onValueChange = { kmText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Ili svakih (km) — opcionalno") },
                    placeholder = { Text("npr. 10000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Napomena") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(
                            title.trim(),
                            category,
                            daysText.toIntOrNull(),
                            kmText.toIntOrNull(),
                            notes.trim()
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_new_task_button")
            ) {
                Text("Dodaj")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Odustani")
            }
        }
    )
}

@Composable
fun AddManualLogDialog(
    currentKm: Int,
    onDismiss: () -> Unit,
    onAdd: (title: String, km: Int, cost: Double, notes: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var kmText by remember { mutableStateOf(currentKm.toString()) }
    var costText by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novi servisni zapis") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Opis servisa / dijela") },
                    placeholder = { Text("npr. Zamjena metlica brisača") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_log_title_input")
                )
                OutlinedTextField(
                    value = kmText,
                    onValueChange = { kmText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Kilometraža (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text("Trošak (EUR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Bilješka") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(
                            title.trim(),
                            kmText.toIntOrNull() ?: currentKm,
                            costText.replace(',', '.').toDoubleOrNull() ?: 0.0,
                            notes.trim()
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_manual_log_button")
            ) {
                Text("Spremi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Odustani")
            }
        }
    )
}

@Composable
fun GlobalSearchDialog(
    onDismiss: () -> Unit,
    onSearch: (String) -> GlobalSearchResult,
    onSelectChapter: (query: String, chapterId: String) -> Unit,
    onOpenReminders: () -> Unit,
    onOpenLogbook: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query) { onSearch(query) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pretraži cijelu aplikaciju",
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Zatvori pretragu"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ulje, H4, osigurač, pranje, gume...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("global_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (query.isBlank()) {
                    Text(
                        text = "Upišite pojam za pretragu Enciklopedije, Podsjetnika i Dnevnika.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (
                    results.chapters.isEmpty() &&
                    results.tasks.isEmpty() &&
                    results.logs.isEmpty()
                ) {
                    Text(
                        text = "Nema rezultata za \"$query\".",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (results.chapters.isNotEmpty()) {
                            item {
                                Text(
                                    text = "ENCIKLOPEDIJA (${results.chapters.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            items(results.chapters, key = { "ch_${it.chapter.id}" }) { match ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectChapter(query, match.chapter.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = match.chapter.title,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        if (match.matchedIn.isNotEmpty()) {
                                            Text(
                                                text = match.matchedIn.joinToString(" • "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (results.tasks.isNotEmpty()) {
                            item {
                                Text(
                                    text = "PODSJETNICI (${results.tasks.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            items(results.tasks, key = { "task_${it.task.id}" }) { item ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenReminders() },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(
                                        text = item.task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }

                        if (results.logs.isNotEmpty()) {
                            item {
                                Text(
                                    text = "DNEVNIK (${results.logs.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            items(results.logs, key = { "log_${it.id}" }) { log ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenLogbook() },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(
                                        text = "${log.title} (${DateHelper.formatHrDate(log.date)})",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Zatvori")
                }
            }
        }
    }
}

@Composable
fun DueSummaryDialog(
    dueTasks: List<TaskWithStatus>,
    onDismiss: () -> Unit,
    onOpenReminders: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daewoo Matiz 2001 Podsjetnik") },
        text = {
            if (dueTasks.isEmpty()) {
                Text(
                    text = "Sve je uredno! Nema hitnih ili skorih zadataka održavanja.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OkGreen,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Dospjelo ili uskoro na redu (${dueTasks.size}):",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    dueTasks.forEach { item ->
                        val daysStr = item.status.daysRemaining?.let { d ->
                            if (d <= 0) "Dospjelo (${-d} d)" else "Za $d d"
                        }
                        val kmStr = item.status.kmRemaining?.let { km ->
                            if (km <= 0) "Prekoračeno ${-km} km" else "Za $km km"
                        }
                        Column {
                            Text(
                                text = "• ${item.task.title}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = listOfNotNull(daysStr, kmStr).joinToString(" | "),
                                style = MaterialTheme.typography.bodySmall,
                                color = WarnAmber
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (dueTasks.isNotEmpty()) {
                Button(onClick = onOpenReminders) {
                    Text("Otvori podsjetnike")
                }
            } else {
                Button(onClick = onDismiss) {
                    Text("U redu")
                }
            }
        },
        dismissButton = {
            if (dueTasks.isNotEmpty()) {
                TextButton(onClick = onDismiss) {
                    Text("Zatvori")
                }
            }
        }
    )
}

@Composable
fun PhotoPreviewDialog(
    photo: GaragePhotoEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = File(photo.filePath),
                        contentDescription = "Uvećana fotografija",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDelete) {
                        Text("Obriši", color = MaterialTheme.colorScheme.error)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onDismiss) {
                        Text("Zatvori")
                    }
                }
            }
        }
    }
}
