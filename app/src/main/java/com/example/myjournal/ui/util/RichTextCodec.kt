package com.example.myjournal.ui.util

import android.graphics.Typeface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

enum class HeaderLevel(val label: String, val fontSizeSp: Float?, val weight: FontWeight?) {
    NONE("Normal", null, null),
    H1("H1", 24f, FontWeight.Bold),
    H2("H2", 20f, FontWeight.SemiBold),
    H3("H3", 18f, FontWeight.Medium)
}

enum class EditorFontFamily(val label: String) {
    // Group 1: Classic
    DEFAULT("Default"),
    SERIF("Serif"),
    SANS_SERIF("Sans"),
    MONOSPACE("Mono"),
    // Group 2: Modern weights
    LIGHT("Light"),
    THIN("Thin"),
    CONDENSED("Condensed"),
    MEDIUM("Medium"),
    // Group 3: Expressive
    BLACK("Black"),
    CURSIVE("Cursive"),
    CASUAL("Casual"),
    SERIF_MONO("Slab");

    fun toComposeFontFamily(): FontFamily = when (this) {
        DEFAULT -> FontFamily.Default
        SERIF -> FontFamily.Serif
        SANS_SERIF -> FontFamily.SansSerif
        MONOSPACE -> FontFamily.Monospace
        LIGHT -> FontFamily(Typeface.create("sans-serif-light", Typeface.NORMAL))
        THIN -> FontFamily(Typeface.create("sans-serif-thin", Typeface.NORMAL))
        CONDENSED -> FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL))
        MEDIUM -> FontFamily(Typeface.create("sans-serif-medium", Typeface.NORMAL))
        BLACK -> FontFamily(Typeface.create("sans-serif-black", Typeface.NORMAL))
        CURSIVE -> FontFamily.Cursive
        CASUAL -> FontFamily(Typeface.create("casual", Typeface.NORMAL))
        SERIF_MONO -> FontFamily(Typeface.create("serif-monospace", Typeface.NORMAL))
    }
}

/**
 * Styling applied to a half-open range [start, end) inside [RichTextDocument.text].
 */
data class RichSpan(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val underline: Boolean = false,
    val highlightColor: Long? = null,
    val textColor: Long? = null,
    val fontFamily: EditorFontFamily? = null,
    val headerLevel: HeaderLevel = HeaderLevel.NONE
) {
    val hasAnyStyle: Boolean
        get() = bold || underline || highlightColor != null || textColor != null ||
            fontFamily != null || headerLevel != HeaderLevel.NONE
}

/**
 * Represents the active typing style at the cursor when no text is selected.
 */
data class ActiveTypingStyle(
    val bold: Boolean = false,
    val underline: Boolean = false,
    val highlightColor: Long? = null,
    val textColor: Long? = null,
    val fontFamily: EditorFontFamily? = null,
    val headerLevel: HeaderLevel = HeaderLevel.NONE
) {
    val hasAnyStyle: Boolean
        get() = bold || underline || highlightColor != null || textColor != null ||
            fontFamily != null || headerLevel != HeaderLevel.NONE
}

data class RichTextDocument(
    val text: String = "",
    val spans: List<RichSpan> = emptyList()
)

object RichTextCodec {
    private const val PREFIX = "mjrich:v1:"

    const val BULLET_PREFIX = "• "
    const val CHECK_UNCHECKED_PREFIX = "☐ "
    const val CHECK_CHECKED_PREFIX = "☑ "

    val highlightPalette: List<Pair<String, Long>> = listOf(
        "Yellow" to 0xFFFFF176,
        "Mint" to 0xFFB9F6CA,
        "Sky" to 0xFF81D4FA,
        "Pink" to 0xFFF8BBD0,
        "Lavender" to 0xFFD1C4E9,
        "Peach" to 0xFFFFCCBC
    )

    val textColorPalette: List<Pair<String, Long>> = listOf(
        // Page 1 (7 colors)
        "Red" to 0xFFD64550,
        "Coral" to 0xFFE57373,
        "Orange" to 0xFFD9822B,
        "Amber" to 0xFFF5A623,
        "Gold" to 0xFFB8872B,
        "Green" to 0xFF2E9E6B,
        "Mint" to 0xFF26A69A,
        // Page 2 (7 colors)
        "Teal" to 0xFF00838F,
        "Sky" to 0xFF29B6F6,
        "Blue" to 0xFF3F6EB4,
        "Indigo" to 0xFF5C6BC0,
        "Purple" to 0xFF7B5EA7,
        "Violet" to 0xFFAB47BC,
        "Magenta" to 0xFFC2185B,
        // Page 3 (7 colors)
        "Rose" to 0xFFEC407A,
        "Brown" to 0xFF795548,
        "Olive" to 0xFF689F38,
        "Forest" to 0xFF1B5E20,
        "Navy" to 0xFF1A237E,
        "Slate" to 0xFF546E7A,
        "Charcoal" to 0xFF37474F
    )

    /**
     * Serializes a [RichTextDocument] for persistence inside the existing String content field.
     * Plain documents without spans are stored as raw text for full backwards compatibility.
     */
    fun encode(doc: RichTextDocument): String {
        val cleanSpans = normalizeSpans(doc.spans, doc.text.length)
        if (cleanSpans.isEmpty()) return doc.text

        val root = JSONObject()
        root.put("text", doc.text)
        val arr = JSONArray()
        cleanSpans.forEach { span ->
            val obj = JSONObject()
            obj.put("s", span.start)
            obj.put("e", span.end)
            if (span.bold) obj.put("b", true)
            if (span.underline) obj.put("u", true)
            span.highlightColor?.let { obj.put("bg", it) }
            span.textColor?.let { obj.put("fg", it) }
            span.fontFamily?.let { obj.put("f", it.name) }
            if (span.headerLevel != HeaderLevel.NONE) obj.put("h", span.headerLevel.name)
            arr.put(obj)
        }
        root.put("spans", arr)
        return "$PREFIX$root"
    }

    /**
     * Decodes either a rich-text encoded string or legacy plain text.
     */
    fun decode(raw: String): RichTextDocument {
        if (!raw.startsWith(PREFIX)) {
            return RichTextDocument(text = raw, spans = emptyList())
        }
        return try {
            val json = JSONObject(raw.removePrefix(PREFIX))
            val text = json.optString("text", "")
            val arr = json.optJSONArray("spans") ?: JSONArray()
            val spans = mutableListOf<RichSpan>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val fontName = obj.optString("f", "")
                val font = EditorFontFamily.entries.firstOrNull { it.name == fontName }
                val headerName = obj.optString("h", "")
                val header = HeaderLevel.entries.firstOrNull { it.name == headerName } ?: HeaderLevel.NONE
                val bg = if (obj.has("bg")) obj.getLong("bg") else null
                val fg = if (obj.has("fg")) obj.getLong("fg") else null
                spans.add(
                    RichSpan(
                        start = obj.optInt("s", 0),
                        end = obj.optInt("e", 0),
                        bold = obj.optBoolean("b", false),
                        underline = obj.optBoolean("u", false),
                        highlightColor = bg,
                        textColor = fg,
                        fontFamily = font,
                        headerLevel = header
                    )
                )
            }
            RichTextDocument(text = text, spans = normalizeSpans(spans, text.length))
        } catch (_: Exception) {
            RichTextDocument(text = raw, spans = emptyList())
        }
    }

    /**
     * Returns plain text without rich-text envelope metadata (for previews, search, and .txt export).
     */
    fun toPlainText(raw: String): String = decode(raw).text

    fun toAnnotatedString(doc: RichTextDocument, defaultColor: Color): AnnotatedString {
        return buildAnnotatedString {
            append(doc.text)
            doc.spans.forEach { span ->
                val start = span.start.coerceIn(0, doc.text.length)
                val end = span.end.coerceIn(0, doc.text.length)
                if (end <= start) return@forEach

                val header = span.headerLevel
                val style = SpanStyle(
                    fontWeight = when {
                        span.bold -> FontWeight.Bold
                        header.weight != null -> header.weight
                        else -> null
                    },
                    textDecoration = if (span.underline) TextDecoration.Underline else null,
                    background = span.highlightColor?.let { Color(it.toInt()) } ?: Color.Unspecified,
                    color = span.textColor?.let { Color(it.toInt()) } ?: Color.Unspecified,
                    fontFamily = span.fontFamily?.toComposeFontFamily(),
                    fontSize = header.fontSizeSp?.sp ?: androidx.compose.ui.unit.TextUnit.Unspecified
                )
                addStyle(style, start, end)
            }
        }
    }

    fun visualTransformation(doc: RichTextDocument, defaultColor: Color): VisualTransformation {
        return VisualTransformation {
            TransformedText(
                text = toAnnotatedString(doc, defaultColor),
                offsetMapping = OffsetMapping.Identity
            )
        }
    }

    /**
     * Adjusts existing spans when [oldText] changes to [newText], and applies [typingStyle]
     * to newly inserted characters.
     */
    fun onTextChanged(
        oldDoc: RichTextDocument,
        newText: String,
        typingStyle: ActiveTypingStyle
    ): RichTextDocument {
        val oldText = oldDoc.text
        if (oldText == newText) return oldDoc

        val minLen = minOf(oldText.length, newText.length)
        var prefix = 0
        while (prefix < minLen && oldText[prefix] == newText[prefix]) {
            prefix++
        }

        var suffix = 0
        while (
            suffix < (minLen - prefix) &&
            oldText[oldText.length - 1 - suffix] == newText[newText.length - 1 - suffix]
        ) {
            suffix++
        }

        val oldChangedEnd = oldText.length - suffix
        val newChangedEnd = newText.length - suffix
        val delta = newText.length - oldText.length

        val isPureInsertWithStyle = delta > 0 && oldChangedEnd == prefix && typingStyle.hasAnyStyle

        val adjusted = mutableListOf<RichSpan>()
        oldDoc.spans.forEach { span ->
            when {
                span.end <= prefix -> adjusted.add(span)
                span.start >= oldChangedEnd -> {
                    val s = (span.start + delta).coerceIn(0, newText.length)
                    val e = (span.end + delta).coerceIn(0, newText.length)
                    if (e > s && span.hasAnyStyle) adjusted.add(span.copy(start = s, end = e))
                }
                isPureInsertWithStyle && span.start < prefix && span.end > prefix -> {
                    // Split the existing span around the newly inserted characters so the user
                    // can switch font, color, or style even in the middle of the same word.
                    adjusted.add(span.copy(end = prefix))
                    val rightStart = newChangedEnd.coerceIn(0, newText.length)
                    val rightEnd = (span.end + delta).coerceIn(0, newText.length)
                    if (rightEnd > rightStart) {
                        adjusted.add(span.copy(start = rightStart, end = rightEnd))
                    }
                }
                else -> {
                    val newStart = minOf(span.start, prefix).coerceIn(0, newText.length)
                    val newEnd = (if (span.end >= oldChangedEnd) span.end + delta else newChangedEnd)
                        .coerceIn(0, newText.length)
                    if (newEnd > newStart && span.hasAnyStyle) {
                        adjusted.add(span.copy(start = newStart, end = newEnd))
                    }
                }
            }
        }

        if (delta > 0 && newChangedEnd > prefix && typingStyle.hasAnyStyle) {
            adjusted.add(
                RichSpan(
                    start = prefix,
                    end = newChangedEnd,
                    bold = typingStyle.bold,
                    underline = typingStyle.underline,
                    highlightColor = typingStyle.highlightColor,
                    textColor = typingStyle.textColor,
                    fontFamily = typingStyle.fontFamily,
                    headerLevel = typingStyle.headerLevel
                )
            )
        }

        return RichTextDocument(text = newText, spans = normalizeSpans(adjusted, newText.length))
    }

    /**
     * Reads the effective style at [selection] so toolbar buttons reflect active formatting.
     */
    fun styleAtSelection(
        doc: RichTextDocument,
        selection: TextRange,
        fallback: ActiveTypingStyle
    ): ActiveTypingStyle {
        val start = minOf(selection.start, selection.end)
        val end = maxOf(selection.start, selection.end)
        if (start == end) {
            return fallback
        }
        val probe = doc.spans.filter { it.start <= start && it.end >= end }
            .ifEmpty { doc.spans.filter { it.start < end && it.end > start } }
        if (probe.isEmpty()) return ActiveTypingStyle()

        return ActiveTypingStyle(
            bold = probe.any { it.bold },
            underline = probe.any { it.underline },
            highlightColor = probe.lastOrNull { it.highlightColor != null }?.highlightColor,
            textColor = probe.lastOrNull { it.textColor != null }?.textColor,
            fontFamily = probe.lastOrNull { it.fontFamily != null }?.fontFamily,
            headerLevel = probe.lastOrNull { it.headerLevel != HeaderLevel.NONE }?.headerLevel ?: HeaderLevel.NONE
        )
    }

    fun applySpanStyle(
        doc: RichTextDocument,
        start: Int,
        end: Int,
        transform: (RichSpan) -> RichSpan
    ): RichTextDocument {
        val s = start.coerceIn(0, doc.text.length)
        val e = end.coerceIn(0, doc.text.length)
        if (e <= s) return doc

        val result = mutableListOf<RichSpan>()
        var covered = false

        doc.spans.forEach { span ->
            if (span.end <= s || span.start >= e) {
                result.add(span)
            } else {
                if (span.start < s) {
                    result.add(span.copy(end = s))
                }
                val midStart = maxOf(span.start, s)
                val midEnd = minOf(span.end, e)
                if (midEnd > midStart) {
                    val updated = transform(span.copy(start = midStart, end = midEnd))
                    if (updated.hasAnyStyle) result.add(updated)
                    covered = true
                }
                if (span.end > e) {
                    result.add(span.copy(start = e))
                }
            }
        }

        // Apply to any gaps not already covered by an existing span
        if (!covered) {
            val fresh = transform(RichSpan(start = s, end = e))
            if (fresh.hasAnyStyle) result.add(fresh)
        } else {
            val uncovered = findUncoveredSegments(doc.spans, s, e)
            uncovered.forEach { (segStart, segEnd) ->
                val fresh = transform(RichSpan(start = segStart, end = segEnd))
                if (fresh.hasAnyStyle) result.add(fresh)
            }
        }

        return doc.copy(spans = normalizeSpans(result, doc.text.length))
    }

    fun lineBoundsForSelection(text: String, selection: TextRange): Pair<Int, Int> {
        val selStart = minOf(selection.start, selection.end).coerceIn(0, text.length)
        val selEnd = maxOf(selection.start, selection.end).coerceIn(0, text.length)
        val lineStart = text.lastIndexOf('\n', (selStart - 1).coerceAtLeast(0))
            .let { if (selStart == 0 || it == -1) 0 else it + 1 }
        val lineEnd = text.indexOf('\n', selEnd).let { if (it == -1) text.length else it }
        return lineStart to lineEnd
    }

    /**
     * Toggles a line prefix (bullet or checklist) on every line covered by [value.selection],
     * keeping both spans and cursor/selection accurately aligned.
     */
    fun toggleLinePrefix(
        value: TextFieldValue,
        doc: RichTextDocument,
        prefixToToggle: String,
        otherPrefixes: List<String> = emptyList()
    ): Pair<TextFieldValue, RichTextDocument> {
        val text = value.text
        val (blockStart, blockEnd) = lineBoundsForSelection(text, value.selection)
        val blockText = text.substring(blockStart, blockEnd)
        val lines = blockText.split('\n')

        val allHavePrefix = lines.all { it.startsWith(prefixToToggle) }
        val transformedLines = lines.map { line ->
            if (allHavePrefix) {
                line.removePrefix(prefixToToggle)
            } else {
                val stripped = otherPrefixes.firstOrNull { line.startsWith(it) }?.let {
                    line.removePrefix(it)
                } ?: line
                if (stripped.startsWith(prefixToToggle)) stripped else "$prefixToToggle$stripped"
            }
        }

        val newBlock = transformedLines.joinToString("\n")
        val newText = text.replaceRange(blockStart, blockEnd, newBlock)
        val updatedDoc = onTextChanged(doc, newText, ActiveTypingStyle())

        val delta = newBlock.length - blockText.length
        val newSelStart = (value.selection.start + if (value.selection.start >= blockStart) delta else 0)
            .coerceIn(0, newText.length)
        val newSelEnd = (value.selection.end + if (value.selection.end >= blockStart) delta else 0)
            .coerceIn(0, newText.length)

        return value.copy(
            text = newText,
            selection = TextRange(newSelStart, newSelEnd)
        ) to updatedDoc
    }

    /**
     * Toggles a checkbox line between unchecked ("☐ ") and checked ("☑ ") in Edit mode,
     * preserving the cursor/selection and existing rich-text spans.
     */
    fun toggleCheckboxAtSelection(
        value: TextFieldValue,
        doc: RichTextDocument
    ): Pair<TextFieldValue, RichTextDocument> {
        val text = value.text
        val (blockStart, blockEnd) = lineBoundsForSelection(text, value.selection)
        val blockText = text.substring(blockStart, blockEnd)
        val lines = blockText.split('\n')

        val transformedLines = lines.map { line ->
            when {
                line.startsWith(CHECK_UNCHECKED_PREFIX) ->
                    CHECK_CHECKED_PREFIX + line.removePrefix(CHECK_UNCHECKED_PREFIX)
                line.startsWith(CHECK_CHECKED_PREFIX) ->
                    CHECK_UNCHECKED_PREFIX + line.removePrefix(CHECK_CHECKED_PREFIX)
                else -> line
            }
        }
        val newBlock = transformedLines.joinToString("\n")
        if (newBlock == blockText) return value to doc

        val newText = text.replaceRange(blockStart, blockEnd, newBlock)
        val updatedDoc = onTextChanged(doc, newText, ActiveTypingStyle())
        return value.copy(text = newText) to updatedDoc
    }

    /**
     * Toggles a checkbox on the specified 0-based [lineIndex] (used in View mode).
     */
    fun toggleCheckboxAtLine(doc: RichTextDocument, lineIndex: Int): RichTextDocument {
        val lines = doc.text.split('\n').toMutableList()
        if (lineIndex !in lines.indices) return doc
        val line = lines[lineIndex]
        val updatedLine = when {
            line.startsWith(CHECK_UNCHECKED_PREFIX) ->
                CHECK_CHECKED_PREFIX + line.removePrefix(CHECK_UNCHECKED_PREFIX)
            line.startsWith(CHECK_CHECKED_PREFIX) ->
                CHECK_UNCHECKED_PREFIX + line.removePrefix(CHECK_CHECKED_PREFIX)
            else -> return doc
        }
        lines[lineIndex] = updatedLine
        val newText = lines.joinToString("\n")
        return onTextChanged(doc, newText, ActiveTypingStyle())
    }

    fun isChecklistLine(line: String): Boolean =
        line.startsWith(CHECK_UNCHECKED_PREFIX) || line.startsWith(CHECK_CHECKED_PREFIX)

    private fun findUncoveredSegments(
        spans: List<RichSpan>,
        start: Int,
        end: Int
    ): List<Pair<Int, Int>> {
        val overlapping = spans
            .filter { it.end > start && it.start < end }
            .sortedBy { it.start }
        val gaps = mutableListOf<Pair<Int, Int>>()
        var cursor = start
        for (span in overlapping) {
            if (span.start > cursor) {
                gaps.add(cursor to minOf(span.start, end))
            }
            cursor = maxOf(cursor, span.end)
            if (cursor >= end) break
        }
        if (cursor < end) {
            gaps.add(cursor to end)
        }
        return gaps
    }

    private fun normalizeSpans(spans: List<RichSpan>, maxLen: Int): List<RichSpan> {
        return spans
            .mapNotNull { span ->
                val s = span.start.coerceIn(0, maxLen)
                val e = span.end.coerceIn(0, maxLen)
                if (e > s && span.hasAnyStyle) span.copy(start = s, end = e) else null
            }
            .sortedWith(compareBy({ it.start }, { it.end }))
    }
}
