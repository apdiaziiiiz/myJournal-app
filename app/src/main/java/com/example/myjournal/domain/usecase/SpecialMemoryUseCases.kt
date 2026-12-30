package com.example.myjournal.domain.usecase

import com.example.myjournal.domain.model.SpecialMemory
import com.example.myjournal.domain.repository.SpecialMemoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSpecialMemoriesUseCase @Inject constructor(
    private val repository: SpecialMemoryRepository
) {
    operator fun invoke(): Flow<List<SpecialMemory>> = repository.getAllMemories()
}

class GetSpecialMemoryByIdUseCase @Inject constructor(
    private val repository: SpecialMemoryRepository
) {
    operator fun invoke(id: Long): Flow<SpecialMemory?> = repository.getMemoryById(id)
}

class SaveSpecialMemoryUseCase @Inject constructor(
    private val repository: SpecialMemoryRepository
) {
    suspend operator fun invoke(memory: SpecialMemory): Long {
        return if (memory.id == 0L) {
            repository.insertMemory(memory)
        } else {
            repository.updateMemory(memory)
            memory.id
        }
    }
}

class DeleteSpecialMemoryUseCase @Inject constructor(
    private val repository: SpecialMemoryRepository
) {
    suspend operator fun invoke(memory: SpecialMemory) = repository.deleteMemory(memory)
}

class ToggleSpecialMemoryFavoriteUseCase @Inject constructor(
    private val repository: SpecialMemoryRepository
) {
    suspend operator fun invoke(id: Long, isFavorite: Boolean) =
        repository.toggleFavorite(id, isFavorite)
}

class ManageSpecialMemoryCategoriesUseCase @Inject constructor(
    private val repository: SpecialMemoryRepository
) {
    fun getCustomCategories(): Flow<List<String>> = repository.getCustomCategories()
    suspend fun addCategory(name: String) = repository.addCustomCategory(name)
    suspend fun deleteCategory(name: String) = repository.deleteCustomCategory(name)
}

data class SpecialMemoryUseCases(
    val getMemories: GetSpecialMemoriesUseCase,
    val getMemoryById: GetSpecialMemoryByIdUseCase,
    val saveMemory: SaveSpecialMemoryUseCase,
    val deleteMemory: DeleteSpecialMemoryUseCase,
    val toggleFavorite: ToggleSpecialMemoryFavoriteUseCase,
    val categories: ManageSpecialMemoryCategoriesUseCase
)
