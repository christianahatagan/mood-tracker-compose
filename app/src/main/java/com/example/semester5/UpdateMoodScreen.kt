package com.example.semester5

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.semester5.data.local.MoodEntry
import com.example.semester5.ui.components.AppTextField
import com.example.semester5.ui.components.HoverButton
import java.time.*
import java.time.format.DateTimeFormatter
import androidx.compose.ui.Alignment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateMoodScreen(
    initial: MoodEntry,
    onSave: (MoodEntry) -> Unit,
    onCancel: () -> Unit
) {
    // --- STATE pre-populat (același stil ca Add) ---
    var selectedDate by remember { mutableStateOf(initial.date) }
    var moodType by remember { mutableStateOf(initial.moodType) }
    var colorTag by remember { mutableStateOf(initial.colorTag) }
    var note by remember { mutableStateOf(initial.note.orEmpty()) }

    val today = remember { LocalDate.now() }

    var dateError by remember { mutableStateOf<String?>(null) }
    var moodError by remember { mutableStateOf<String?>(null) }
    var colorError by remember { mutableStateOf<String?>(null) }

    val moods = listOf("Happy", "Content", "Sad", "Angry", "Tired", "Anxious", "Excited")
    val colors = listOf("Yellow", "Purple", "Blue", "Orange", "Red", "Green", "Pink")
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MM/dd/yyyy") }

    // DatePicker
    var showDatePicker by remember { mutableStateOf(false) }
    if (showDatePicker) {
        val initMillis = selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val picker = rememberDatePickerState(initialSelectedDateMillis = initMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let {
                        selectedDate = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = picker) }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Update Mood Entry") }) }) { pad ->
        Column(
            Modifier
                .padding(pad)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // === DATE ===
            Text("Date", style = MaterialTheme.typography.labelLarge)
            Box(Modifier.fillMaxWidth()) {
                AppTextField(
                    value = selectedDate.format(dateFormatter),
                    onValueChange = { /* read-only */ },
                    placeholder = "MM/dd/yyyy",
                    enabled = false,
                    isError = dateError != null
                )
                TextButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                ) { Text("Pick") }
            }
            if (dateError != null) {
                Text(dateError!!, color = MaterialTheme.colorScheme.error, fontSize = MaterialTheme.typography.bodySmall.fontSize)
            }

            // === MOOD TYPE  ===
            var mExpanded by remember { mutableStateOf(false) }
            Text("Mood Type", style = MaterialTheme.typography.labelLarge)
            ExposedDropdownMenuBox(
                expanded = mExpanded,
                onExpandedChange = { mExpanded = !mExpanded }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { mExpanded = true }
                ) {
                    AppTextField(
                        value = moodType,
                        onValueChange = { /* controlat doar din meniu */ },
                        placeholder = "Select mood",
                        isError = moodError != null,
                        enabled = false
                    )
                }
                ExposedDropdownMenu(
                    expanded = mExpanded,
                    onDismissRequest = { mExpanded = false }
                ) {
                    moods.forEach { m ->
                        DropdownMenuItem(
                            text = { Text(m) },
                            onClick = {
                                moodType = m
                                mExpanded = false
                                moodError = null
                            }
                        )
                    }
                }
            }
            if (moodError != null) {
                Text(moodError!!, color = MaterialTheme.colorScheme.error, fontSize = MaterialTheme.typography.bodySmall.fontSize)
            }

            // === NOTE ===
            Text("Note", style = MaterialTheme.typography.labelLarge)
            AppTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = "Enter your note",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            )

            // === COLOR TAG  ===
            var cExpanded by remember { mutableStateOf(false) }
            Text("Color Tag", style = MaterialTheme.typography.labelLarge)
            ExposedDropdownMenuBox(
                expanded = cExpanded,
                onExpandedChange = { cExpanded = !cExpanded }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { cExpanded = true }
                ) {
                    AppTextField(
                        value = colorTag,
                        onValueChange = { /* doar din meniu */ },
                        placeholder = "Select color",
                        isError = colorError != null,
                        enabled = false
                    )
                }
                ExposedDropdownMenu(
                    expanded = cExpanded,
                    onDismissRequest = { cExpanded = false }
                ) {
                    colors.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c) },
                            onClick = {
                                colorTag = c
                                cExpanded = false
                                colorError = null
                            }
                        )
                    }
                }
            }
            if (colorError != null) {
                Text(colorError!!, color = MaterialTheme.colorScheme.error, fontSize = MaterialTheme.typography.bodySmall.fontSize)
            }

            // === BUTTONS ===
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Cancel") }

                HoverButton(
                    onClick = {
                        dateError = if (selectedDate.isAfter(today)) "You can't set a future date" else null
                        moodError = if (moodType.isBlank()) "Required" else null
                        colorError = if (colorTag.isBlank()) "Required" else null

                        if (dateError == null && moodError == null && colorError == null) {
                            onSave(
                                initial.copy(
                                    date = selectedDate,
                                    moodType = moodType,
                                    note = note.ifBlank { null },
                                    colorTag = colorTag
                                )
                            )
                        }
                    },
                    text = "Save",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
