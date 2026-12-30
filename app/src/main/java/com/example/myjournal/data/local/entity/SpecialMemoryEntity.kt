package com.example.myjournal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "special_memories")
data class SpecialMemoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val coverImageUri: String?,
    val category: String?,
    val isFavorite: Boolean,
    val dateMode: String,
    val startDateText: String?,
    val endDateText: String?,
    val createdAt: Long,
    val updatedAt: Long
)
