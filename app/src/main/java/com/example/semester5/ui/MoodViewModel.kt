// ui/MoodViewModel.kt
package com.example.semester5.ui

import androidx.lifecycle.*
import com.example.semester5.data.MoodRepository
import com.example.semester5.data.local.MoodEntry
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MoodViewModel(private val repo: MoodRepository) : ViewModel() {
    private val userId = MutableStateFlow<Int?>(null)
    val currentUserId = userId.asStateFlow()
    val moods: StateFlow<List<MoodEntry>> =
        userId.filterNotNull()
            .flatMapLatest { repo.observe(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setUser(id: Int) { userId.value = id }
    fun create(m: MoodEntry) = viewModelScope.launch { repo.add(m) }
    fun update(m: MoodEntry) = viewModelScope.launch { repo.edit(m) }
    fun delete(id: Int)      = viewModelScope.launch { repo.remove(id) }
}
