package com.example.myjournal.data.repository

import com.example.myjournal.data.local.dao.SpecialMemoryDao
import com.example.myjournal.data.local.entity.SpecialMemoryCategoryEntity
import com.example.myjournal.data.local.entity.SpecialMemoryEntity
import com.example.myjournal.data.local.entity.SpecialMemoryMediaEntity
import com.example.myjournal.domain.model.MediaType
import com.example.myjournal.domain.model.SpecialMemory
import com.example.myjournal.domain.model.SpecialMemoryDateMode
import com.example.myjournal.domain.model.SpecialMemoryMedia
import com.example.myjournal.domain.repository.SpecialMemoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject

class SpecialMemoryRepositoryImpl @Inject constructor(
    private val dao: SpecialMemoryDao
) : SpecialMemoryRepository {

    override fun getAllMemories(): Flow<List<SpecialMemory>> {
        return dao.getAllMemories().map { entities ->
            val allMedia = dao.getAllMedia()
            entities.map { entity ->
                val mediaList = allMedia
                    .filter { it.memoryId == entity.id }
                    .map { it.toDomain() }
                entity.toDomain(mediaList)
            }
        }
    }

    override fun getMemoryById(id: Long): Flow<SpecialMemory?> {
        return dao.getMemoryById(id).map { entity ->
            if (entity == null) return@map null
            val mediaList = dao.getMediaForMemory(id).map { it.toDomain() }
            entity.toDomain(mediaList)
        }
    }

    override suspend fun insertMemory(memory: SpecialMemory): Long {
        val now = System.currentTimeMillis()
        val entity = memory.toEntity(
            id = 0L,
            createdAt = if (memory.createdAt > 0L) memory.createdAt else now,
            updatedAt = if (memory.updatedAt > 0L) memory.updatedAt else now
        )
        val id = dao.insertMemory(entity)
        memory.mediaAttachments.forEach { media ->
            dao.insertMedia(
                SpecialMemoryMediaEntity(
                    memoryId = id,
                    uri = media.uri,
                    type = media.type.name,
                    timestamp = media.timestamp
                )
            )
        }
        return id
    }

    override suspend fun updateMemory(memory: SpecialMemory) {
        val existingMedia = dao.getMediaForMemory(memory.id).map { it.uri }.toSet()
        val newMediaUris = memory.mediaAttachments.map { it.uri }.toSet()

        val entity = memory.toEntity(
            id = memory.id,
            createdAt = memory.createdAt,
            updatedAt = System.currentTimeMillis()
        )
        dao.updateMemory(entity)
        dao.deleteMediaForMemory(memory.id)
        memory.mediaAttachments.forEach { media ->
            dao.insertMedia(
                SpecialMemoryMediaEntity(
                    memoryId = memory.id,
                    uri = media.uri,
                    type = media.type.name,
                    timestamp = media.timestamp
                )
            )
        }

        // Safely delete removed local media files that belong to special memories
        val removedUris = existingMedia - newMediaUris
        removedUris.forEach { deleteLocalFileIfManaged(it) }
    }

    override suspend fun deleteMemory(memory: SpecialMemory) {
        val mediaUris = dao.getMediaForMemory(memory.id).map { it.uri }
        dao.deleteMediaForMemory(memory.id)
        dao.deleteMemory(memory.toEntity(memory.id, memory.createdAt, memory.updatedAt))

        deleteLocalFileIfManaged(memory.coverImageUri)
        mediaUris.forEach { deleteLocalFileIfManaged(it) }
    }

    override suspend fun toggleFavorite(id: Long, isFavorite: Boolean) {
        dao.toggleFavorite(id, isFavorite, System.currentTimeMillis())
    }

    override fun getCustomCategories(): Flow<List<String>> {
        return dao.getAllCategories().map { list -> list.map { it.name } }
    }

    override suspend fun addCustomCategory(name: String) {
        val cleaned = name.trim()
        if (cleaned.isNotEmpty()) {
            dao.insertCategory(SpecialMemoryCategoryEntity(name = cleaned))
        }
    }

    override suspend fun deleteCustomCategory(name: String) {
        dao.deleteCategoryByName(name.trim())
    }

    private fun deleteLocalFileIfManaged(pathOrUri: String?) {
        if (pathOrUri.isNullOrBlank()) return
        try {
            val file = File(pathOrUri)
            if (file.exists() && file.path.contains("special_memories")) {
                file.delete()
            }
        } catch (_: Exception) {
            // Keep deletion resilient even if a file is already gone
        }
    }

    private fun SpecialMemoryEntity.toDomain(media: List<SpecialMemoryMedia>): SpecialMemory {
        val mode = SpecialMemoryDateMode.entries.firstOrNull { it.name == dateMode }
            ?: SpecialMemoryDateMode.NONE
        return SpecialMemory(
            id = id,
            title = title,
            content = content,
            coverImageUri = coverImageUri,
            category = category,
            isFavorite = isFavorite,
            dateMode = mode,
            startDateText = startDateText,
            endDateText = endDateText,
            createdAt = createdAt,
            updatedAt = updatedAt,
            mediaAttachments = media
        )
    }

    private fun SpecialMemory.toEntity(id: Long, createdAt: Long, updatedAt: Long): SpecialMemoryEntity {
        return SpecialMemoryEntity(
            id = id,
            title = title.trim(),
            content = content,
            coverImageUri = coverImageUri?.takeIf { it.isNotBlank() },
            category = category?.trim()?.takeIf { it.isNotBlank() },
            isFavorite = isFavorite,
            dateMode = dateMode.name,
            startDateText = startDateText?.trim()?.takeIf { it.isNotBlank() },
            endDateText = endDateText?.trim()?.takeIf { it.isNotBlank() },
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun SpecialMemoryMediaEntity.toDomain(): SpecialMemoryMedia {
        val mediaType = try {
            MediaType.valueOf(type)
        } catch (_: Exception) {
            MediaType.IMAGE
        }
        return SpecialMemoryMedia(
            id = id,
            memoryId = memoryId,
            uri = uri,
            type = mediaType,
            timestamp = timestamp
        )
    }
}
