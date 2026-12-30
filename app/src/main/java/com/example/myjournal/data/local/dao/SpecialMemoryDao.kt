package com.example.myjournal.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myjournal.data.local.entity.SpecialMemoryCategoryEntity
import com.example.myjournal.data.local.entity.SpecialMemoryEntity
import com.example.myjournal.data.local.entity.SpecialMemoryMediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SpecialMemoryDao {

    @Query("SELECT * FROM special_memories ORDER BY createdAt DESC")
    fun getAllMemories(): Flow<List<SpecialMemoryEntity>>

    @Query("SELECT * FROM special_memories WHERE id = :id")
    fun getMemoryById(id: Long): Flow<SpecialMemoryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: SpecialMemoryEntity): Long

    @Update
    suspend fun updateMemory(memory: SpecialMemoryEntity)

    @Delete
    suspend fun deleteMemory(memory: SpecialMemoryEntity)

    @Query("UPDATE special_memories SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun toggleFavorite(id: Long, isFavorite: Boolean, updatedAt: Long)

    @Query("SELECT * FROM special_memory_media")
    suspend fun getAllMedia(): List<SpecialMemoryMediaEntity>

    @Query("SELECT * FROM special_memory_media WHERE memoryId = :memoryId")
    suspend fun getMediaForMemory(memoryId: Long): List<SpecialMemoryMediaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: SpecialMemoryMediaEntity)

    @Query("DELETE FROM special_memory_media WHERE memoryId = :memoryId")
    suspend fun deleteMediaForMemory(memoryId: Long)

    @Query("SELECT * FROM special_memory_categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<SpecialMemoryCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: SpecialMemoryCategoryEntity)

    @Query("DELETE FROM special_memory_categories WHERE name = :name")
    suspend fun deleteCategoryByName(name: String)
}
