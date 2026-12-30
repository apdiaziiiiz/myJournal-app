package com.example.myjournal

import com.example.myjournal.data.backup.SpecialMemoryBackupCodec
import com.example.myjournal.domain.model.DefaultSpecialCategories
import com.example.myjournal.domain.model.MediaType
import com.example.myjournal.domain.model.SpecialMemory
import com.example.myjournal.domain.model.SpecialMemoryDateMode
import com.example.myjournal.domain.model.SpecialMemoryMedia
import com.example.myjournal.domain.model.SpecialMemorySort
import com.example.myjournal.ui.screens.special.SpecialMemoryFilter
import com.example.myjournal.ui.util.EditorFontFamily
import com.example.myjournal.ui.util.HeaderLevel
import com.example.myjournal.ui.util.RichSpan
import com.example.myjournal.ui.util.RichTextCodec
import com.example.myjournal.ui.util.RichTextDocument
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpecialMemoriesUnitTest {

    @Test
    fun displayTimeframe_handlesNoneSingleAndRange() {
        val undated = SpecialMemory(
            title = "Story without date",
            dateMode = SpecialMemoryDateMode.NONE,
            startDateText = "2001",
            endDateText = "2005"
        )
        assertNull(undated.displayTimeframe)

        val single = SpecialMemory(
            title = "Graduation",
            dateMode = SpecialMemoryDateMode.SINGLE,
            startDateText = "June 2018"
        )
        assertEquals("June 2018", single.displayTimeframe)

        val range = SpecialMemory(
            title = "Grandpa's Garden",
            dateMode = SpecialMemoryDateMode.RANGE,
            startDateText = "Summer 1998",
            endDateText = "2004"
        )
        assertEquals("Summer 1998 – 2004", range.displayTimeframe)
    }

    @Test
    fun defaultCategories_includeAllExpectedItems() {
        val expected = listOf(
            "Family", "Friends", "Childhood", "Achievements",
            "Travel", "Life Lessons", "Dreams", "Other"
        )
        assertEquals(expected, DefaultSpecialCategories.all)
    }

    @Test
    fun filterAndSort_supportsSearchCategoryFavoritesAndSorting() {
        val encodedBody = RichTextCodec.encode(
            RichTextDocument(
                text = "Jasmine garden after rain",
                spans = listOf(RichSpan(0, 7, bold = true))
            )
        )
        val a = SpecialMemory(
            id = 1,
            title = "Beta Story",
            content = encodedBody,
            category = "Family",
            isFavorite = true,
            createdAt = 100L,
            updatedAt = 300L
        )
        val b = SpecialMemory(
            id = 2,
            title = "Alpha Trip",
            content = "Mountain sunrise",
            category = "Travel",
            isFavorite = false,
            createdAt = 200L,
            updatedAt = 250L
        )
        val c = SpecialMemory(
            id = 3,
            title = "Childhood Bike",
            content = "Riding down the hill",
            category = "Childhood",
            isFavorite = true,
            createdAt = 150L,
            updatedAt = 400L
        )
        val items = listOf(a, b, c)

        // Search inside rich-text content
        val searchResult = SpecialMemoryFilter.filterAndSort(
            items, "jasmine", null, false, SpecialMemorySort.RECENTLY_CREATED
        )
        assertEquals(listOf(a), searchResult)

        // Filter by category
        val travelOnly = SpecialMemoryFilter.filterAndSort(
            items, "", "Travel", false, SpecialMemorySort.RECENTLY_CREATED
        )
        assertEquals(listOf(b), travelOnly)

        // Filter by favorites
        val favOnly = SpecialMemoryFilter.filterAndSort(
            items, "", null, true, SpecialMemorySort.RECENTLY_CREATED
        )
        assertEquals(listOf(c, a), favOnly)

        // Sort recently updated
        val byUpdated = SpecialMemoryFilter.filterAndSort(
            items, "", null, false, SpecialMemorySort.RECENTLY_UPDATED
        )
        assertEquals(listOf(c, a, b), byUpdated)

        // Sort alphabetical
        val byAlpha = SpecialMemoryFilter.filterAndSort(
            items, "", null, false, SpecialMemorySort.ALPHABETICAL
        )
        assertEquals(listOf(b, a, c), byAlpha)
    }

    @Test
    fun richTextCodec_preservesFormattingAndTogglesChecklist() {
        val doc = RichTextDocument(
            text = "Header\n☐ Scan garden map",
            spans = listOf(
                RichSpan(
                    start = 0,
                    end = 6,
                    bold = true,
                    underline = true,
                    highlightColor = 0xFFFFF176,
                    textColor = 0xFF1B5E20,
                    fontFamily = EditorFontFamily.SERIF,
                    headerLevel = HeaderLevel.H1
                )
            )
        )
        val encoded = RichTextCodec.encode(doc)
        val decoded = RichTextCodec.decode(encoded)
        assertEquals(doc.text, decoded.text)
        assertEquals(1, decoded.spans.size)
        assertTrue(decoded.spans[0].bold)
        assertTrue(decoded.spans[0].underline)
        assertEquals(EditorFontFamily.SERIF, decoded.spans[0].fontFamily)
        assertEquals(HeaderLevel.H1, decoded.spans[0].headerLevel)

        val toggled = RichTextCodec.toggleCheckboxAtLine(decoded, 1)
        assertTrue(toggled.text.contains("☑ Scan garden map"))
    }

    @Test
    fun backupCodec_roundTripsSpecialMemoriesAndMedia() {
        val original = listOf(
            SpecialMemory(
                id = 10L,
                title = "Sundays in Grandpa's Garden",
                content = "Warm jasmine story",
                coverImageUri = "/files/special_memories/cover.jpg",
                category = "Family",
                isFavorite = true,
                dateMode = SpecialMemoryDateMode.RANGE,
                startDateText = "Summer 1998",
                endDateText = "2004",
                createdAt = 1000L,
                updatedAt = 2000L,
                mediaAttachments = listOf(
                    SpecialMemoryMedia(uri = "/files/special_memories/p1.jpg", type = MediaType.IMAGE, timestamp = 10L),
                    SpecialMemoryMedia(uri = "/files/special_memories/v1.mp4", type = MediaType.VIDEO, timestamp = 20L),
                    SpecialMemoryMedia(uri = "/files/special_memories/a1.m4a", type = MediaType.AUDIO, timestamp = 30L)
                )
            ),
            SpecialMemory(
                id = 11L,
                title = "Undated Dream",
                dateMode = SpecialMemoryDateMode.NONE
            )
        )

        val encoded = SpecialMemoryBackupCodec.encodeMemories(original)
        val restored = SpecialMemoryBackupCodec.decodeMemories(encoded)

        assertEquals(2, restored.size)
        val first = restored[0]
        assertEquals("Sundays in Grandpa's Garden", first.title)
        assertEquals("/files/special_memories/cover.jpg", first.coverImageUri)
        assertEquals("Family", first.category)
        assertTrue(first.isFavorite)
        assertEquals(SpecialMemoryDateMode.RANGE, first.dateMode)
        assertEquals("Summer 1998 – 2004", first.displayTimeframe)
        assertEquals(3, first.mediaAttachments.size)
        assertEquals(MediaType.IMAGE, first.mediaAttachments[0].type)
        assertEquals(MediaType.VIDEO, first.mediaAttachments[1].type)
        assertEquals(MediaType.AUDIO, first.mediaAttachments[2].type)

        val second = restored[1]
        assertEquals("Undated Dream", second.title)
        assertEquals(SpecialMemoryDateMode.NONE, second.dateMode)
        assertNull(second.displayTimeframe)
        assertNotNull(second.mediaAttachments)

        val encodedCats = SpecialMemoryBackupCodec.encodeCategories(listOf("Letters", "Milestones"))
        val restoredCats = SpecialMemoryBackupCodec.decodeCategories(encodedCats)
        assertEquals(listOf("Letters", "Milestones"), restoredCats)
    }
}
