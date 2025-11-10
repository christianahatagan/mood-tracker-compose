package com.example.semester5

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.semester5.data.local.MoodEntry
import com.example.semester5.ui.components.AppTextField
import com.example.semester5.ui.components.HoverButton
import java.time.*
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMoodScreen(
    onSave: (MoodEntry) -> Unit,
    onCancel: () -> Unit,
    userId: Int = 1,
    initialDate: LocalDate? = null,
    lockDate: Boolean = false
) {
    var selectedDate by remember { mutableStateOf<LocalDate?>(initialDate ?: LocalDate.now()) }
    var moodType by remember { mutableStateOf("") }
    var colorTag by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val today = remember { LocalDate.now() }

    var dateError by remember { mutableStateOf<String?>(null) }
    var moodError by remember { mutableStateOf<String?>(null) }
    var colorError by remember { mutableStateOf<String?>(null) }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("MM/dd/yyyy") }
    val moods = listOf("Happy", "Content", "Sad", "Angry", "Tired", "Anxious", "Excited")
    val colors = listOf("Yellow", "Purple", "Blue", "Orange", "Red", "Green", "Pink")

    // 📅 DatePicker
    var showDatePicker by remember { mutableStateOf(false) }
    if (showDatePicker) {
        val initMillis = selectedDate?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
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

    Scaffold(topBar = { TopAppBar(title = { Text("Add Mood Entry") }) }) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // === DATE ===
            Text("Date", style = MaterialTheme.typography.labelLarge)
            Box(Modifier.fillMaxWidth()) {
                AppTextField(
                    value = selectedDate?.format(dateFormatter) ?: "",
                    onValueChange = {},
                    placeholder = "MM/dd/yyyy",
                    enabled = false,
                    isError = dateError != null
                )
                if (!lockDate) {
                    TextButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 8.dp)
                    ) { Text("Pick") }
                }
            }
            if (dateError != null) {
                Text(dateError!!, color = MaterialTheme.colorScheme.error, fontSize = MaterialTheme.typography.bodySmall.fontSize)
            }

            // === MOOD TYPE ===
            var moodExpanded by remember { mutableStateOf(false) }
            Text("Mood Type", style = MaterialTheme.typography.labelLarge)
            Box {
                AppTextField(
                    value = moodType,
                    onValueChange = {},
                    placeholder = "Select mood",
                    isError = moodError != null,
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(
                    expanded = moodExpanded,
                    onDismissRequest = { moodExpanded = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE0E0E0))
                ) {
                    moods.forEach { m ->
                        DropdownMenuItem(
                            text = { Text(m) },
                            onClick = {
                                moodType = m
                                moodExpanded = false
                                moodError = null
                            }
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { moodExpanded = !moodExpanded }
                )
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
                    .fillMaxWidth(0.98f)
                    .heightIn(min = 48.dp)
                    .padding(vertical = 2.dp)
            )

            // === COLOR TAG ===
            var colorExpanded by remember { mutableStateOf(false) }
            Text("Color Tag", style = MaterialTheme.typography.labelLarge)
            Box {
                AppTextField(
                    value = colorTag,
                    onValueChange = {},
                    placeholder = "Select color",
                    isError = colorError != null,
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(
                    expanded = colorExpanded,
                    onDismissRequest = { colorExpanded = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE0E0E0))
                ) {
                    colors.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c) },
                            onClick = {
                                colorTag = c
                                colorExpanded = false
                                colorError = null
                            }
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { colorExpanded = !colorExpanded }
                )
            }
            if (colorError != null) {
                Text(colorError!!, color = MaterialTheme.colorScheme.error, fontSize = MaterialTheme.typography.bodySmall.fontSize)
            }

            // === BUTTONS ===
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Cancel") }

                HoverButton(
                    onClick = {
                        dateError = when {
                            selectedDate == null -> "Required"
                            selectedDate!!.isAfter(today) -> "You can't add a mood in the future"
                            else -> null
                        }
                        moodError = if (moodType.isBlank()) "Required" else null
                        colorError = if (colorTag.isBlank()) "Required" else null

                        if (dateError == null && moodError == null && colorError == null) {
                            onSave(
                                MoodEntry(
                                    id = 0,
                                    userId = userId,
                                    date = selectedDate!!,
                                    moodType = moodType,
                                    note = note.ifBlank { null },
                                    colorTag = colorTag
                                )
                            )
                        }
                    },
                    text = "Save",
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "Fields marked as required must be completed.",
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
