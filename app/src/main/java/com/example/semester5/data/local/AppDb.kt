package com.example.semester5.data.local

import android.content.Context
import androidx.room.*

@Database(entities = [MoodEntry::class], version = 2)
@TypeConverters(Converters::class)
abstract class AppDb : RoomDatabase() {
    abstract fun moodDao(): MoodDao

    companion object {
        @Volatile private var INSTANCE: AppDb? = null
        fun get(context: Context): AppDb =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDb::class.java, "mood.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
