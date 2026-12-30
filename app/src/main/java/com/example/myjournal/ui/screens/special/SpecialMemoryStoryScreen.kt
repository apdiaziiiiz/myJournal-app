package com.example.myjournal.ui.screens.special

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.myjournal.domain.model.MediaType
import com.example.myjournal.domain.model.SpecialMemory
import com.example.myjournal.domain.model.SpecialMemoryMedia
import com.example.myjournal.ui.components.SpecialAudioMediaCard
import com.example.myjournal.ui.components.SpecialMediaViewerDialog
import com.example.myjournal.ui.components.SpecialVisualMediaCard
import com.example.myjournal.ui.util.RichTextCodec
import com.example.myjournal.ui.util.rememberLocalImageBitmap

@Composable
fun SpecialMemoryStoryScreen(
    memory: SpecialMemory?,
    isLoading: Boolean,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onToggleFavorite: () -> Unit,
    onUpdateContentDirect: (String) -> Unit,
    onDeleteConfirm: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var viewingMedia by remember { mutableStateOf<SpecialMemoryMedia?>(null) }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(onClick = onBack) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back to Special Memories"
                                    )
                                }
                            }
                            Text(
                                text = "Special Memory",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (memory != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (memory.isFavorite) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    IconButton(onClick = onToggleFavorite) {
                                        Icon(
                                            imageVector = if (memory.isFavorite) {
                                                Icons.Default.Favorite
                                            } else {
                                                Icons.Default.FavoriteBorder
                                            },
                                            contentDescription = "Toggle favorite",
                                            tint = if (memory.isFavorite) {
                                                MaterialTheme.colorScheme.tertiary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { onEdit(memory.id) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Edit",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    IconButton(onClick = { showDeleteDialog = true }) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete special memory",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    ) { paddingVals ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingVals),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            memory == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingVals)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Story not found.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                val coverBitmap = rememberLocalImageBitmap(memory.coverImageUri, maxSizePx = 1200)
                val richDoc = remember(memory.content) { RichTextCodec.decode(memory.content) }
                val visualMedia = remember(memory.mediaAttachments) {
                    memory.mediaAttachments.filter { it.type == MediaType.IMAGE || it.type == MediaType.VIDEO }
                }
                val audioMedia = remember(memory.mediaAttachments) {
                    memory.mediaAttachments.filter { it.type == MediaType.AUDIO }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingVals)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Prominent cover image
                    if (coverBitmap != null) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                bitmap = coverBitmap,
                                contentDescription = memory.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                            )
                        }
                    }

                    // Category, optional date/range, and story title
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val timeframe = memory.displayTimeframe
                        if (!memory.category.isNullOrBlank() || timeframe != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!memory.category.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = memory.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }

                                if (timeframe != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = timeframe,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = memory.title,
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Formatted rich-text story body with interactive checklists
                    if (richDoc.text.isNotBlank()) {
                        val defaultColor = MaterialTheme.colorScheme.onSurface
                        val annotated = remember(richDoc, defaultColor) {
                            RichTextCodec.toAnnotatedString(richDoc, defaultColor)
                        }
                        val lines = remember(richDoc.text) { richDoc.text.split('\n') }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            var offset = 0
                            lines.forEachIndexed { lineIndex, line ->
                                val lineStart = offset
                                val lineEnd = (offset + line.length).coerceAtMost(annotated.length)
                                offset += line.length + 1

                                if (RichTextCodec.isChecklistLine(line)) {
                                    val isChecked = line.startsWith(RichTextCodec.CHECK_CHECKED_PREFIX)
                                    val prefixLen = RichTextCodec.CHECK_UNCHECKED_PREFIX.length
                                    val contentStart = (lineStart + prefixLen).coerceAtMost(lineEnd)
                                    val itemText = if (contentStart <= lineEnd) {
                                        annotated.subSequence(contentStart, lineEnd)
                                    } else {
                                        AnnotatedString("")
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                val updated = RichTextCodec.toggleCheckboxAtLine(richDoc, lineIndex)
                                                onUpdateContentDirect(RichTextCodec.encode(updated))
                                            }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isChecked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                            contentDescription = if (isChecked) "Checked" else "Unchecked",
                                            tint = if (isChecked) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outline
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = itemText,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                                            ),
                                            color = if (isChecked) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                } else if (line.isBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                } else {
                                    val lineAnnotated = annotated.subSequence(lineStart, lineEnd)
                                    Text(
                                        text = lineAnnotated,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "No story text yet. Tap Edit to add more details.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Attached photos, videos, and audio
                    if (visualMedia.isNotEmpty() || audioMedia.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Attached memories",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            visualMedia.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    pair.forEach { item ->
                                        SpecialVisualMediaCard(
                                            media = item,
                                            showRemove = false,
                                            onClick = { viewingMedia = item },
                                            onRemove = {},
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            audioMedia.forEach { item ->
                                SpecialAudioMediaCard(
                                    media = item,
                                    showRemove = false,
                                    onRemove = {}
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete this story?") },
            text = {
                Text("This special memory and its attached media will be permanently removed from your device.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirm()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    viewingMedia?.let { media ->
        SpecialMediaViewerDialog(
            media = media,
            onDismiss = { viewingMedia = null }
        )
    }
}
