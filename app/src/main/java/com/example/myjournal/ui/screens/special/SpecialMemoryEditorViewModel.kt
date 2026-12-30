package com.example.myjournal.ui.screens.special

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myjournal.domain.model.DefaultSpecialCategories
import com.example.myjournal.domain.model.SpecialMemory
import com.example.myjournal.domain.model.SpecialMemoryDateMode
import com.example.myjournal.domain.model.SpecialMemoryMedia
import com.example.myjournal.domain.usecase.SpecialMemoryUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SpecialMemoryEditorViewModel @Inject constructor(
    private val useCases: SpecialMemoryUseCases
) : ViewModel() {

    private val _currentMemory = MutableStateFlow<SpecialMemory?>(null)
    val currentMemory: StateFlow<SpecialMemory?> = _currentMemory.asStateFlow()

    val categories: StateFlow<List<String>> = useCases.categories.getCustomCategories()
        .map { custom ->
            (DefaultSpecialCategories.all + custom).distinctBy { it.lowercase() }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DefaultSpecialCategories.all
        )

    fun loadMemory(memoryId: Long) {
        viewModelScope.launch {
            _currentMemory.value = if (memoryId > 0L) {
                useCases.getMemoryById(memoryId).firstOrNull()
            } else {
                null
            }
        }
    }

    fun addCustomCategory(name: String) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            useCases.categories.addCategory(cleaned)
        }
    }

    fun saveMemory(
        title: String,
        content: String,
        coverImageUri: String?,
        category: String?,
        isFavorite: Boolean,
        dateMode: SpecialMemoryDateMode,
        startDateText: String?,
        endDateText: String?,
        mediaAttachments: List<SpecialMemoryMedia>,
        onSaved: (Long) -> Unit
    ) {
        val existing = _currentMemory.value
        val now = System.currentTimeMillis()
        val memory = SpecialMemory(
            id = existing?.id ?: 0L,
            title = title.trim(),
            content = content,
            coverImageUri = coverImageUri?.takeIf { it.isNotBlank() },
            category = category?.trim()?.takeIf { it.isNotBlank() },
            isFavorite = isFavorite,
            dateMode = dateMode,
            startDateText = if (dateMode == SpecialMemoryDateMode.NONE) null else startDateText?.trim(),
            endDateText = if (dateMode == SpecialMemoryDateMode.RANGE) endDateText?.trim() else null,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
            mediaAttachments = mediaAttachments
        )
        viewModelScope.launch {
            val savedId = useCases.saveMemory(memory)
            onSaved(savedId)
        }
    }
}
