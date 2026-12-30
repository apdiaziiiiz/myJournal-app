package com.example.myjournal.ui.screens.special

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myjournal.domain.model.SpecialMemory
import com.example.myjournal.domain.usecase.SpecialMemoryUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SpecialMemoryStoryViewModel @Inject constructor(
    private val useCases: SpecialMemoryUseCases
) : ViewModel() {

    private val _memory = MutableStateFlow<SpecialMemory?>(null)
    val memory: StateFlow<SpecialMemory?> = _memory.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var loadedId: Long = -1L

    fun loadMemory(memoryId: Long) {
        if (memoryId == loadedId && _memory.value != null) return
        loadedId = memoryId
        _isLoading.value = true
        viewModelScope.launch {
            useCases.getMemoryById(memoryId).collectLatest { item ->
                _memory.value = item
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite() {
        val current = _memory.value ?: return
        viewModelScope.launch {
            useCases.toggleFavorite(current.id, !current.isFavorite)
        }
    }

    fun updateContentDirect(encodedContent: String) {
        val current = _memory.value ?: return
        if (current.content == encodedContent) return
        viewModelScope.launch {
            useCases.saveMemory(
                current.copy(
                    content = encodedContent,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteMemory(onDeleted: () -> Unit) {
        val current = _memory.value ?: return
        viewModelScope.launch {
            useCases.deleteMemory(current)
            onDeleted()
        }
    }
}
