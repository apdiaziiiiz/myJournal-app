package com.example.myjournal.domain.repository

import com.example.myjournal.domain.model.SpecialMemory
import kotlinx.coroutines.flow.Flow

interface SpecialMemoryRepository {
    fun getAllMemories(): Flow<List<SpecialMemory>>
    fun getMemoryById(id: Long): Flow<SpecialMemory?>
    suspend fun insertMemory(memory: SpecialMemory): Long
    suspend fun updateMemory(memory: SpecialMemory)
    suspend fun deleteMemory(memory: SpecialMemory)
    suspend fun toggleFavorite(id: Long, isFavorite: Boolean)
    fun getCustomCategories(): Flow<List<String>>
    suspend fun addCustomCategory(name: String)
    suspend fun deleteCustomCategory(name: String)
}
