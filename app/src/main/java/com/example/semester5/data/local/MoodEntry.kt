package com.example.semester5.data.local

import androidx.room.*
import java.time.*

@Entity(tableName = "moods",  indices = [Index(value = ["userId", "date"], unique = true)])
data class MoodEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val date: LocalDate,
    val moodType: String,
    val note: String?,
    val colorTag: String
)

class Converters {
    @TypeConverter fun fromMillis(m: Long?): LocalDate? =
        m?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate() }
    @TypeConverter fun toMillis(d: LocalDate?): Long? =
        d?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
}
