package com.example.semester5

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import com.example.semester5.data.local.MoodEntry
import java.time.*
import java.time.format.TextStyle
import java.util.*

@Composable
fun CalendarScreen(
    items: List<MoodEntry>,
    onAddForDate: (LocalDate) -> Unit,
    onRequestUpdate: (MoodEntry) -> Unit,
    onRequestDelete: (Int) -> Unit
) {
    val today = remember { LocalDate.now() }
    var currentMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selected by remember { mutableStateOf<LocalDate?>(null) }

    val monthEntries = remember(items, currentMonth) { items.groupBy { it.date } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .wrapContentHeight()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Titlu: “October 2025”
            val monthLabel = currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
                .replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                }

            Text(
                "MoodTracker",
                color = MaterialTheme.colorScheme.primary.copy(alpha = .9f),
                style = MaterialTheme.typography.headlineLarge
            )
            Text("$monthLabel ${currentMonth.year}", style = MaterialTheme.typography.titleLarge)

            // Linie săptămâni
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                    Text(
                        it,
                        modifier = Modifier.width(40.dp),
                        color = MaterialTheme.colorScheme.primary.copy(.8f)
                    )
                }
            }

            // Calendar
            val grid = remember(currentMonth) { buildMonthGrid(currentMonth) }
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFFE9DDE0), RoundedCornerShape(16.dp))
                    .padding(6.dp)
            ) {
                grid.chunked(7).forEach { week ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        week.forEach { cellDate ->
                            val inMonth = cellDate.month == currentMonth.month
                            val dayEntries = monthEntries[cellDate].orEmpty()
                            val tint = dayEntries.firstOrNull()?.colorTag?.let { colorForTag(it) }
                            val label = dayEntries.firstOrNull()?.moodType?.lowercase()
                            val isFuture = cellDate.isAfter(today)

                            DayCell(
                                date = cellDate,
                                isInMonth = inMonth,
                                isSelected = selected == cellDate,
                                tint = tint,
                                label = label,
                                isFuture = isFuture,
                                onClick = { if (!isFuture) selected = cellDate }
                            )
                        }
                    }
                }
            }

            val selectedEntry = monthEntries[selected]?.firstOrNull()
            val canEdit = selected != null && !selected!!.isAfter(today)

            // Butoane principale
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (selectedEntry == null && selected != null)
                            onAddForDate(selected!!)
                        else if (selectedEntry != null)
                            onRequestUpdate(selectedEntry)
                    },
                    enabled = canEdit,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(if (selectedEntry == null) "Add" else "Update")
                }

                Button(
                    onClick = { selectedEntry?.let { onRequestDelete(it.id) } },
                    enabled = canEdit && selectedEntry != null,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Delete") }
            }

            // Navigare lună
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextButton(
                    onClick = { currentMonth = currentMonth.minusMonths(1); selected = null }
                ) { Text("Prev") }
                TextButton(
                    onClick = { currentMonth = currentMonth.plusMonths(1); selected = null }
                ) { Text("Next") }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isInMonth: Boolean,
    isSelected: Boolean,
    tint: Color?,
    label: String?,
    isFuture: Boolean,
    onClick: () -> Unit
) {
    val base = if (isInMonth) Color.White else Color.White.copy(alpha = 0.6f)
    val bg = when {
        isFuture -> base.copy(alpha = 0.5f)
        tint != null -> tint.copy(alpha = if (isInMonth) 0.6f else 0.35f)
        else -> base
    }
    val border = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFEAEAEA)

    Column(
        modifier = Modifier
            .width(40.dp)
            .height(48.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(6.dp))
            .clickable(enabled = !isFuture) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val textColor = if (isFuture) Color(0xFF8F8F8F) else Color(0xFF444444)
        Text("${date.dayOfMonth}", color = textColor)
        if (!label.isNullOrBlank() && !isFuture) {
            Text(
                label,
                color = Color(0xFF6A5F60),
                fontSize = MaterialTheme.typography.labelSmall.fontSize
            )
        }
    }
}

/* Utils identice */
private fun buildMonthGrid(ym: YearMonth): List<LocalDate> {
    val firstOfMonth = ym.atDay(1)
    val firstDow = DayOfWeek.SUNDAY
    val shift = (7 + (firstOfMonth.dayOfWeek.value % 7) - (firstDow.value % 7)) % 7
    val gridStart = firstOfMonth.minusDays(shift.toLong())
    return (0 until 42).map { gridStart.plusDays(it.toLong()) }
}

private fun colorForTag(tag: String): Color = when (tag.lowercase()) {
    "yellow" -> Color(0xFFFFE082)
    "purple" -> Color(0xFFD1C4E9)
    "blue" -> Color(0xFFB3E5FC)
    "orange" -> Color(0xFFFFE0B2)
    "red" -> Color(0xFFFFCDD2)
    "green" -> Color(0xFFC8E6C9)
    "pink" -> Color(0xFFF8BBD0)
    else -> Color.White
}
