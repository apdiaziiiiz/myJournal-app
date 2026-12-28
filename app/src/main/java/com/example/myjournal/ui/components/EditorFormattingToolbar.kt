package com.example.myjournal.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myjournal.ui.util.ActiveTypingStyle
import com.example.myjournal.ui.util.EditorFontFamily
import com.example.myjournal.ui.util.HeaderLevel
import com.example.myjournal.ui.util.RichTextCodec

private enum class ToolbarPanel {
    NONE,
    HIGHLIGHT,
    TEXT_COLOR,
    HEADERS,
    FONTS
}

/**
 * Reusable keyboard-attached rich-text formatting toolbar for the MyJournal editor.
 *
 * Uses inline expandable sub-panels instead of modal dialogs so selecting colors,
 * headers, or fonts never dismisses the system keyboard or drops cursor/selection focus.
 */
@Composable
fun EditorFormattingToolbar(
    activeStyle: ActiveTypingStyle,
    onToggleBold: () -> Unit,
    onToggleUnderline: () -> Unit,
    onSelectHighlight: (Long?) -> Unit,
    onSelectTextColor: (Long?) -> Unit,
    onSelectHeader: (HeaderLevel) -> Unit,
    onToggleBulletList: () -> Unit,
    onToggleChecklist: () -> Unit,
    onToggleCheckboxChecked: () -> Unit = {},
    isCurrentLineChecklist: Boolean = false,
    onSelectFontFamily: (EditorFontFamily) -> Unit,
    modifier: Modifier = Modifier
) {
    var activePanel by remember { mutableStateOf(ToolbarPanel.NONE) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .focusable(false)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Inline expandable picker row (sits directly above the toolbar row)
            AnimatedVisibility(
                visible = activePanel != ToolbarPanel.NONE,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .let {
                                if (activePanel == ToolbarPanel.TEXT_COLOR || activePanel == ToolbarPanel.FONTS) it
                                else it.horizontalScroll(rememberScrollState())
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (activePanel) {
                            ToolbarPanel.HIGHLIGHT -> {
                                ClearChip(
                                    label = "None",
                                    selected = activeStyle.highlightColor == null,
                                    onClick = { onSelectHighlight(null) }
                                )
                                RichTextCodec.highlightPalette.forEach { (name, argb) ->
                                    ColorSwatch(
                                        color = Color(argb.toInt()),
                                        label = "$name highlight",
                                        selected = activeStyle.highlightColor == argb,
                                        onClick = { onSelectHighlight(argb) }
                                    )
                                }
                            }
                            ToolbarPanel.TEXT_COLOR -> {
                                val colorPages = remember { RichTextCodec.textColorPalette.chunked(7) }
                                val pagerState = rememberPagerState(pageCount = { colorPages.size })
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        ClearChip(
                                            label = "Default",
                                            selected = activeStyle.textColor == null,
                                            onClick = { onSelectTextColor(null) }
                                        )
                                        HorizontalPager(
                                            state = pagerState,
                                            modifier = Modifier.weight(1f)
                                        ) { page ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                colorPages[page].forEach { (name, argb) ->
                                                    ColorSwatch(
                                                        color = Color(argb.toInt()),
                                                        label = "$name text color",
                                                        selected = activeStyle.textColor == argb,
                                                        onClick = { onSelectTextColor(argb) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    PagerDots(
                                        pageCount = colorPages.size,
                                        currentPage = pagerState.currentPage
                                    )
                                }
                            }
                            ToolbarPanel.HEADERS -> {
                                HeaderLevel.entries.forEach { level ->
                                    val selected = activeStyle.headerLevel == level
                                    ToolbarPill(
                                        label = level.label,
                                        selected = selected,
                                        fontWeight = when (level) {
                                            HeaderLevel.H1 -> FontWeight.Bold
                                            HeaderLevel.H2 -> FontWeight.SemiBold
                                            HeaderLevel.H3 -> FontWeight.Medium
                                            HeaderLevel.NONE -> FontWeight.Normal
                                        },
                                        onClick = { onSelectHeader(level) }
                                    )
                                }
                            }
                            ToolbarPanel.FONTS -> {
                                val currentFont = activeStyle.fontFamily ?: EditorFontFamily.DEFAULT
                                val fontPages = remember { EditorFontFamily.entries.chunked(4) }
                                val pagerState = rememberPagerState(pageCount = { fontPages.size })
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    HorizontalPager(
                                        state = pagerState,
                                        modifier = Modifier.fillMaxWidth()
                                    ) { page ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            fontPages[page].forEach { font ->
                                                ToolbarPill(
                                                    label = font.label,
                                                    selected = currentFont == font,
                                                    fontFamily = font.toComposeFontFamily(),
                                                    onClick = { onSelectFontFamily(font) }
                                                )
                                            }
                                        }
                                    }
                                    PagerDots(
                                        pageCount = fontPages.size,
                                        currentPage = pagerState.currentPage
                                    )
                                }
                            }
                            ToolbarPanel.NONE -> Unit
                        }

                        Spacer(modifier = Modifier.width(4.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(28.dp)
                                .focusable(false)
                                .clip(CircleShape)
                                .clickable { activePanel = ToolbarPanel.NONE }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close options",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Main horizontal compact formatting bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToolbarIconButton(
                    icon = Icons.Default.FormatBold,
                    contentDescription = "Bold",
                    selected = activeStyle.bold,
                    onClick = onToggleBold
                )
                ToolbarIconButton(
                    icon = Icons.Default.FormatUnderlined,
                    contentDescription = "Underline",
                    selected = activeStyle.underline,
                    onClick = onToggleUnderline
                )
                ToolbarIconButton(
                    icon = Icons.Default.Highlight,
                    contentDescription = "Highlight",
                    selected = activePanel == ToolbarPanel.HIGHLIGHT || activeStyle.highlightColor != null,
                    tintOverride = activeStyle.highlightColor?.let { Color(it.toInt()) },
                    onClick = {
                        activePanel = if (activePanel == ToolbarPanel.HIGHLIGHT) ToolbarPanel.NONE else ToolbarPanel.HIGHLIGHT
                    }
                )
                ToolbarIconButton(
                    icon = Icons.Default.FormatColorText,
                    contentDescription = "Text color",
                    selected = activePanel == ToolbarPanel.TEXT_COLOR || activeStyle.textColor != null,
                    tintOverride = activeStyle.textColor?.let { Color(it.toInt()) },
                    onClick = {
                        activePanel = if (activePanel == ToolbarPanel.TEXT_COLOR) ToolbarPanel.NONE else ToolbarPanel.TEXT_COLOR
                    }
                )

                ToolbarDivider()

                ToolbarIconButton(
                    icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                    contentDescription = "Bulleted list",
                    selected = false,
                    onClick = onToggleBulletList
                )
                ToolbarIconButton(
                    icon = Icons.Default.CheckBox,
                    contentDescription = "Checklist",
                    selected = isCurrentLineChecklist,
                    onClick = onToggleChecklist
                )
                if (isCurrentLineChecklist) {
                    ToolbarIconButton(
                        icon = Icons.Default.CheckBoxOutlineBlank,
                        contentDescription = "Check or uncheck item",
                        selected = false,
                        onClick = onToggleCheckboxChecked
                    )
                }

                ToolbarDivider()

                ToolbarTextBadgeButton(
                    label = if (activeStyle.headerLevel != HeaderLevel.NONE) activeStyle.headerLevel.label else "H",
                    icon = Icons.Default.Title,
                    contentDescription = "Headers",
                    selected = activePanel == ToolbarPanel.HEADERS || activeStyle.headerLevel != HeaderLevel.NONE,
                    onClick = {
                        activePanel = if (activePanel == ToolbarPanel.HEADERS) ToolbarPanel.NONE else ToolbarPanel.HEADERS
                    }
                )

                ToolbarPill(
                    label = (activeStyle.fontFamily ?: EditorFontFamily.DEFAULT).let {
                        if (it == EditorFontFamily.DEFAULT) "Aa" else it.label
                    },
                    selected = activePanel == ToolbarPanel.FONTS || (activeStyle.fontFamily != null && activeStyle.fontFamily != EditorFontFamily.DEFAULT),
                    fontFamily = (activeStyle.fontFamily ?: EditorFontFamily.DEFAULT).toComposeFontFamily(),
                    onClick = {
                        activePanel = if (activePanel == ToolbarPanel.FONTS) ToolbarPanel.NONE else ToolbarPanel.FONTS
                    }
                )
            }
        }
    }
}

@Composable
private fun ToolbarIconButton(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    tintOverride: Color? = null,
    onClick: () -> Unit
) {
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }
    val iconTint = tintOverride ?: if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(38.dp)
            .focusable(false)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ToolbarTextBadgeButton(
    label: String,
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val fgColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .height(38.dp)
            .focusable(false)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
            .semantics { this.contentDescription = contentDescription }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fgColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            color = fgColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ToolbarPill(
    label: String,
    selected: Boolean,
    fontWeight: FontWeight = FontWeight.Medium,
    fontFamily: androidx.compose.ui.text.font.FontFamily = androidx.compose.ui.text.font.FontFamily.Default,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(10.dp),
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier
            .height(32.dp)
            .focusable(false)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = fontWeight,
                fontFamily = fontFamily,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ClearChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    ToolbarPill(
        label = label,
        selected = selected,
        onClick = onClick
    )
}

@Composable
private fun ColorSwatch(
    color: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .focusable(false)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .semantics { contentDescription = label }
    )
}

@Composable
private fun PagerDots(
    pageCount: Int,
    currentPage: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (selected) 7.dp else 5.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
            )
        }
    }
}

@Composable
private fun ToolbarDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .width(1.dp)
            .height(22.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}
