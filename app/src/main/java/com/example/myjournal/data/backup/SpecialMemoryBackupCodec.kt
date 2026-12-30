package com.example.myjournal.data.backup

import com.example.myjournal.domain.model.MediaType
import com.example.myjournal.domain.model.SpecialMemory
import com.example.myjournal.domain.model.SpecialMemoryDateMode
import com.example.myjournal.domain.model.SpecialMemoryMedia
import org.json.JSONArray
import org.json.JSONObject

object SpecialMemoryBackupCodec {

    fun encodeMemories(memories: List<SpecialMemory>): JSONArray {
        val arr = JSONArray()
        memories.forEach { memory ->
            val obj = JSONObject().apply {
                put("title", memory.title)
                put("content", memory.content)
                if (!memory.coverImageUri.isNullOrBlank()) {
                    put("coverImageUri", memory.coverImageUri)
                }
                if (!memory.category.isNullOrBlank()) {
                    put("category", memory.category)
                }
                put("isFavorite", memory.isFavorite)
                put("dateMode", memory.dateMode.name)
                if (!memory.startDateText.isNullOrBlank()) {
                    put("startDateText", memory.startDateText)
                }
                if (!memory.endDateText.isNullOrBlank()) {
                    put("endDateText", memory.endDateText)
                }
                put("createdAt", memory.createdAt)
                put("updatedAt", memory.updatedAt)

                val mediaArr = JSONArray()
                memory.mediaAttachments.forEach { media ->
                    mediaArr.put(
                        JSONObject().apply {
                            put("uri", media.uri)
                            put("type", media.type.name)
                            put("timestamp", media.timestamp)
                        }
                    )
                }
                put("mediaAttachments", mediaArr)
            }
            arr.put(obj)
        }
        return arr
    }

    fun decodeMemories(arr: JSONArray?): List<SpecialMemory> {
        if (arr == null) return emptyList()
        val result = mutableListOf<SpecialMemory>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val modeName = obj.optString("dateMode", SpecialMemoryDateMode.NONE.name)
            val dateMode = SpecialMemoryDateMode.entries.firstOrNull { it.name == modeName }
                ?: SpecialMemoryDateMode.NONE

            val mediaList = mutableListOf<SpecialMemoryMedia>()
            val mediaArr = obj.optJSONArray("mediaAttachments")
            if (mediaArr != null) {
                for (j in 0 until mediaArr.length()) {
                    val m = mediaArr.optJSONObject(j) ?: continue
                    val type = try {
                        MediaType.valueOf(m.optString("type", MediaType.IMAGE.name))
                    } catch (_: Exception) {
                        MediaType.IMAGE
                    }
                    val uri = m.optString("uri", "")
                    if (uri.isNotBlank()) {
                        mediaList.add(
                            SpecialMemoryMedia(
                                memoryId = 0L,
                                uri = uri,
                                type = type,
                                timestamp = m.optLong("timestamp", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }

            val title = obj.optString("title", "").trim().ifBlank { "Untitled Story" }
            val now = System.currentTimeMillis()
            result.add(
                SpecialMemory(
                    id = 0L,
                    title = title,
                    content = obj.optString("content", ""),
                    coverImageUri = obj.optString("coverImageUri", "").takeIf { it.isNotBlank() },
                    category = obj.optString("category", "").takeIf { it.isNotBlank() },
                    isFavorite = obj.optBoolean("isFavorite", false),
                    dateMode = dateMode,
                    startDateText = obj.optString("startDateText", "").takeIf { it.isNotBlank() },
                    endDateText = obj.optString("endDateText", "").takeIf { it.isNotBlank() },
                    createdAt = obj.optLong("createdAt", now),
                    updatedAt = obj.optLong("updatedAt", now),
                    mediaAttachments = mediaList
                )
            )
        }
        return result
    }

    fun encodeCategories(categories: List<String>): JSONArray {
        return JSONArray().apply {
            categories.forEach { put(it) }
        }
    }

    fun decodeCategories(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val name = arr.optString(i, "").trim()
            if (name.isNotEmpty()) list.add(name)
        }
        return list
    }
}
