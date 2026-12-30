package com.example.myjournal.domain.model

enum class SpecialMemoryDateMode {
    NONE,
    SINGLE,
    RANGE
}

enum class SpecialMemorySort(val label: String) {
    RECENTLY_CREATED("Recently created"),
    RECENTLY_UPDATED("Recently updated"),
    ALPHABETICAL("Alphabetical")
}

data class SpecialMemory(
    val id: Long = 0,
    val title: String,
    val content: String = "",
    val coverImageUri: String? = null,
    val category: String? = null,
    val isFavorite: Boolean = false,
    val dateMode: SpecialMemoryDateMode = SpecialMemoryDateMode.NONE,
    val startDateText: String? = null,
    val endDateText: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val mediaAttachments: List<SpecialMemoryMedia> = emptyList()
) {
    val displayTimeframe: String?
        get() = when (dateMode) {
            SpecialMemoryDateMode.NONE -> null
            SpecialMemoryDateMode.SINGLE -> startDateText?.takeIf { it.isNotBlank() }
            SpecialMemoryDateMode.RANGE -> {
                val start = startDateText?.takeIf { it.isNotBlank() }
                val end = endDateText?.takeIf { it.isNotBlank() }
                when {
                    start != null && end != null -> "$start – $end"
                    start != null -> start
                    end != null -> end
                    else -> null
                }
            }
        }
}

data class SpecialMemoryMedia(
    val id: Long = 0,
    val memoryId: Long = 0,
    val uri: String,
    val type: MediaType,
    val timestamp: Long = System.currentTimeMillis()
)

object DefaultSpecialCategories {
    val all: List<String> = listOf(
        "Family",
        "Friends",
        "Childhood",
        "Achievements",
        "Travel",
        "Life Lessons",
        "Dreams",
        "Other"
    )
}
