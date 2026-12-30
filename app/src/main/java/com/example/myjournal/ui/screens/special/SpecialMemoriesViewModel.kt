package com.example.myjournal.ui.screens.special

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myjournal.domain.model.DefaultSpecialCategories
import com.example.myjournal.domain.model.SpecialMemory
import com.example.myjournal.domain.model.SpecialMemorySort
import com.example.myjournal.domain.usecase.SpecialMemoryUseCases
import com.example.myjournal.ui.util.RichTextCodec
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SpecialMemoriesUiState(
    val memories: List<SpecialMemory> = emptyList(),
    val totalCount: Int = 0,
    val favoriteCount: Int = 0,
    val categories: List<String> = DefaultSpecialCategories.all,
    val customCategories: List<String> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val favoritesOnly: Boolean = false,
    val sortOrder: SpecialMemorySort = SpecialMemorySort.RECENTLY_CREATED,
    val isLoading: Boolean = true
)

object SpecialMemoryFilter {
    fun filterAndSort(
        items: List<SpecialMemory>,
        searchQuery: String,
        selectedCategory: String?,
        favoritesOnly: Boolean,
        sortOrder: SpecialMemorySort
    ): List<SpecialMemory> {
        val query = searchQuery.trim().lowercase()
        val filtered = items.filter { memory ->
            val matchesFav = !favoritesOnly || memory.isFavorite
            val matchesCategory = selectedCategory == null ||
                memory.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                memory.title.lowercase().contains(query) ||
                RichTextCodec.toPlainText(memory.content).lowercase().contains(query) ||
                (memory.category?.lowercase()?.contains(query) == true)
            matchesFav && matchesCategory && matchesQuery
        }

        return when (sortOrder) {
            SpecialMemorySort.RECENTLY_CREATED -> filtered.sortedByDescending { it.createdAt }
            SpecialMemorySort.RECENTLY_UPDATED -> filtered.sortedByDescending { it.updatedAt }
            SpecialMemorySort.ALPHABETICAL -> filtered.sortedBy { it.title.lowercase() }
        }
    }
}

@HiltViewModel
class SpecialMemoriesViewModel @Inject constructor(
    private val useCases: SpecialMemoryUseCases
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<String?>(null)
    private val _favoritesOnly = MutableStateFlow(false)
    private val _sortOrder = MutableStateFlow(SpecialMemorySort.RECENTLY_CREATED)

    private val filters = combine(
        _searchQuery,
        _selectedCategory,
        _favoritesOnly,
        _sortOrder
    ) { query, category, favOnly, sort ->
        FilterParams(query, category, favOnly, sort)
    }

    val uiState: StateFlow<SpecialMemoriesUiState> = combine(
        useCases.getMemories(),
        useCases.categories.getCustomCategories(),
        filters
    ) { allMemories, customCats, params ->
        val mergedCategories = (DefaultSpecialCategories.all + customCats)
            .distinctBy { it.lowercase() }
        val filtered = SpecialMemoryFilter.filterAndSort(
            items = allMemories,
            searchQuery = params.query,
            selectedCategory = params.category,
            favoritesOnly = params.favOnly,
            sortOrder = params.sort
        )
        SpecialMemoriesUiState(
            memories = filtered,
            totalCount = allMemories.size,
            favoriteCount = allMemories.count { it.isFavorite },
            categories = mergedCategories,
            customCategories = customCats,
            searchQuery = params.query,
            selectedCategory = params.category,
            favoritesOnly = params.favOnly,
            sortOrder = params.sort,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SpecialMemoriesUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.value = !_favoritesOnly.value
    }

    fun setSortOrder(sortOrder: SpecialMemorySort) {
        _sortOrder.value = sortOrder
    }

    fun toggleFavorite(memory: SpecialMemory) {
        viewModelScope.launch {
            useCases.toggleFavorite(memory.id, !memory.isFavorite)
        }
    }

    fun deleteMemory(memory: SpecialMemory) {
        viewModelScope.launch {
            useCases.deleteMemory(memory)
        }
    }

    fun addCustomCategory(name: String) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            useCases.categories.addCategory(cleaned)
            _selectedCategory.value = cleaned
        }
    }

    private data class FilterParams(
        val query: String,
        val category: String?,
        val favOnly: Boolean,
        val sort: SpecialMemorySort
    )
}
