package com.example.semester5.data

import com.example.semester5.data.local.MoodDao
import com.example.semester5.data.local.MoodEntry

class MoodRepository(private val dao: MoodDao) {
    fun observe(userId: Int) = dao.observeMoods(userId)
    suspend fun add(m: MoodEntry) = dao.insert(m)
    suspend fun edit(m: MoodEntry) = dao.update(m)
    suspend fun remove(id: Int) = dao.deleteById(id)
}
