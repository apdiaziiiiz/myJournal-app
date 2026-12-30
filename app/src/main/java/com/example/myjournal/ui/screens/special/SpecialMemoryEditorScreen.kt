package com.example.myjournal.ui.screens.special

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.myjournal.domain.model.MediaType
import com.example.myjournal.domain.model.SpecialMemory
import com.example.myjournal.domain.model.SpecialMemoryDateMode
import com.example.myjournal.domain.model.SpecialMemoryMedia
import com.example.myjournal.ui.components.EditorFormattingToolbar
import com.example.myjournal.ui.components.SpecialAudioMediaCard
import com.example.myjournal.ui.components.SpecialMediaViewerDialog
import com.example.myjournal.ui.components.SpecialVisualMediaCard
import com.example.myjournal.ui.components.formatDurationMs
import com.example.myjournal.ui.util.ActiveTypingStyle
import com.example.myjournal.ui.util.EditorFontFamily
import com.example.myjournal.ui.util.HeaderLevel
import com.example.myjournal.ui.util.LocalMediaStorage
import com.example.myjournal.ui.util.RichTextCodec
import com.example.myjournal.ui.util.RichTextDocument
import com.example.myjournal.ui.util.rememberLocalImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private const val SPECIAL_MEDIA_FOLDER = "special_memories"

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class
)
@Composable
fun SpecialMemoryEditorScreen(
    memory: SpecialMemory?,
    categories: List<String>,
    onAddCustomCategory: (String) -> Unit,
    onSave: (
        title: String,
        content: String,
        coverImageUri: String?,
        category: String?,
        isFavorite: Boolean,
        dateMode: SpecialMemoryDateMode,
        startDateText: String?,
        endDateText: String?,
        mediaAttachments: List<SpecialMemoryMedia>
    ) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember(memory?.id) { mutableStateOf(memory?.title ?: "") }
    var titleError by remember { mutableStateOf(false) }
    var coverImageUri by remember(memory?.id) { mutableStateOf(memory?.coverImageUri) }
    var selectedCategory by remember(memory?.id) { mutableStateOf(memory?.category) }
    var isFavorite by remember(memory?.id) { mutableStateOf(memory?.isFavorite ?: false) }
    var dateMode by remember(memory?.id) {
        mutableStateOf(memory?.dateMode ?: SpecialMemoryDateMode.NONE)
    }
    var startDateText by remember(memory?.id) { mutableStateOf(memory?.startDateText ?: "") }
    var endDateText by remember(memory?.id) { mutableStateOf(memory?.endDateText ?: "") }
    var mediaAttachments by remember(memory?.id) {
        mutableStateOf(memory?.mediaAttachments ?: emptyList())
    }

    var richDoc by remember(memory?.id) {
        mutableStateOf(RichTextCodec.decode(memory?.content ?: ""))
    }
    var bodyField by remember(memory?.id) {
        mutableStateOf(TextFieldValue(richDoc.text, TextRange(richDoc.text.length)))
    }
    var activeTypingStyle by remember { mutableStateOf(ActiveTypingStyle()) }
    var isBodyFocused by remember { mutableStateOf(false) }
    var bodyTextLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val bodyBringIntoView = remember { BringIntoViewRequester() }

    var showCustomCategoryRow by remember { mutableStateOf(false) }
    var customCategoryInput by remember { mutableStateOf("") }
    var showAttachSheet by remember { mutableStateOf(false) }
    var viewingMedia by remember { mutableStateOf<SpecialMemoryMedia?>(null) }

    // Camera / video temp files
    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }
    var pendingVideoFile by remember { mutableStateOf<File?>(null) }

    // Audio recorder state
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordingFile by remember { mutableStateOf<File?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingElapsedMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            val start = System.currentTimeMillis()
            while (isRecording) {
                recordingElapsedMs = System.currentTimeMillis() - start
                delay(250)
            }
        } else {
            recordingElapsedMs = 0L
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaRecorder?.release()
            } catch (_: Exception) {
            }
            mediaRecorder = null
        }
    }

    fun stopAndAttachRecording() {
        val file = recordingFile
        try {
            mediaRecorder?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaRecorder?.release()
        } catch (_: Exception) {
        }
        mediaRecorder = null
        isRecording = false
        recordingFile = null
        if (file != null && file.exists() && file.length() > 0L) {
            mediaAttachments = mediaAttachments + SpecialMemoryMedia(
                uri = file.absolutePath,
                type = MediaType.AUDIO
            )
        }
    }

    fun startAudioRecording() {
        try {
            val dir = File(context.filesDir, SPECIAL_MEDIA_FOLDER).apply { mkdirs() }
            val file = File(dir, "story_audio_${UUID.randomUUID()}.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recordingFile = file
            mediaRecorder = recorder
            isRecording = true
        } catch (_: Exception) {
            Toast.makeText(context, "Could not start recording", Toast.LENGTH_SHORT).show()
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startAudioRecording()
        else Toast.makeText(context, "Microphone permission is needed to record audio", Toast.LENGTH_SHORT).show()
    }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    LocalMediaStorage.copyUriToInternalStorage(context, uri, SPECIAL_MEDIA_FOLDER)
                }
                if (savedPath != null) {
                    coverImageUri = savedPath
                } else {
                    Toast.makeText(context, "Could not load cover image", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val added = withContext(Dispatchers.IO) {
                    uris.mapNotNull { uri ->
                        LocalMediaStorage.copyUriToInternalStorage(context, uri, SPECIAL_MEDIA_FOLDER)
                            ?.let { path -> SpecialMemoryMedia(uri = path, type = MediaType.IMAGE) }
                    }
                }
                mediaAttachments = mediaAttachments + added
            }
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val added = withContext(Dispatchers.IO) {
                    uris.mapNotNull { uri ->
                        LocalMediaStorage.copyUriToInternalStorage(context, uri, SPECIAL_MEDIA_FOLDER)
                            ?.let { path -> SpecialMemoryMedia(uri = path, type = MediaType.VIDEO) }
                    }
                }
                mediaAttachments = mediaAttachments + added
            }
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = withContext(Dispatchers.IO) {
                    LocalMediaStorage.copyUriToInternalStorage(context, uri, SPECIAL_MEDIA_FOLDER)
                }
                if (path != null) {
                    mediaAttachments = mediaAttachments + SpecialMemoryMedia(
                        uri = path,
                        type = MediaType.AUDIO
                    )
                }
            }
        }
    }

    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingPhotoFile
        pendingPhotoFile = null
        if (success && file != null && file.exists()) {
            mediaAttachments = mediaAttachments + SpecialMemoryMedia(
                uri = file.absolutePath,
                type = MediaType.IMAGE
            )
        }
    }

    val recordVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        val file = pendingVideoFile
        pendingVideoFile = null
        if (success && file != null && file.exists()) {
            mediaAttachments = mediaAttachments + SpecialMemoryMedia(
                uri = file.absolutePath,
                type = MediaType.VIDEO
            )
        }
    }

    fun launchCameraPhoto() {
        try {
            val dir = File(context.filesDir, SPECIAL_MEDIA_FOLDER).apply { mkdirs() }
            val file = File(dir, "story_photo_${UUID.randomUUID()}.jpg")
            pendingPhotoFile = file
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            takePhotoLauncher.launch(uri)
        } catch (_: Exception) {
            Toast.makeText(context, "Could not open camera", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchCameraVideo() {
        try {
            val dir = File(context.filesDir, SPECIAL_MEDIA_FOLDER).apply { mkdirs() }
            val file = File(dir, "story_video_${UUID.randomUUID()}.mp4")
            pendingVideoFile = file
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            recordVideoLauncher.launch(uri)
        } catch (_: Exception) {
            Toast.makeText(context, "Could not open video camera", Toast.LENGTH_SHORT).show()
        }
    }

    fun applyStyle(
        toggleBold: Boolean = false,
        toggleUnderline: Boolean = false,
        highlightColor: Long? = activeTypingStyle.highlightColor,
        changeHighlight: Boolean = false,
        textColor: Long? = activeTypingStyle.textColor,
        changeTextColor: Boolean = false,
        headerLevel: HeaderLevel = activeTypingStyle.headerLevel,
        changeHeader: Boolean = false,
        fontFamily: EditorFontFamily? = activeTypingStyle.fontFamily,
        changeFont: Boolean = false
    ) {
        val sel = bodyField.selection
        val start = minOf(sel.start, sel.end)
        val end = maxOf(sel.start, sel.end)

        if (end > start) {
            richDoc = RichTextCodec.applySpanStyle(richDoc, start, end) { span ->
                span.copy(
                    bold = if (toggleBold) !activeTypingStyle.bold else span.bold,
                    underline = if (toggleUnderline) !activeTypingStyle.underline else span.underline,
                    highlightColor = if (changeHighlight) highlightColor else span.highlightColor,
                    textColor = if (changeTextColor) textColor else span.textColor,
                    headerLevel = if (changeHeader) headerLevel else span.headerLevel,
                    fontFamily = if (changeFont) fontFamily else span.fontFamily
                )
            }
            activeTypingStyle = RichTextCodec.styleAtSelection(richDoc, sel, activeTypingStyle)
        } else {
            activeTypingStyle = activeTypingStyle.copy(
                bold = if (toggleBold) !activeTypingStyle.bold else activeTypingStyle.bold,
                underline = if (toggleUnderline) !activeTypingStyle.underline else activeTypingStyle.underline,
                highlightColor = if (changeHighlight) highlightColor else activeTypingStyle.highlightColor,
                textColor = if (changeTextColor) textColor else activeTypingStyle.textColor,
                headerLevel = if (changeHeader) headerLevel else activeTypingStyle.headerLevel,
                fontFamily = if (changeFont) fontFamily else activeTypingStyle.fontFamily
            )
        }
    }

    val coverBitmap = rememberLocalImageBitmap(coverImageUri, maxSizePx = 1000)
    val defaultTextColor = MaterialTheme.colorScheme.onSurface
    val visualMedia = remember(mediaAttachments) {
        mediaAttachments.filter { it.type == MediaType.IMAGE || it.type == MediaType.VIDEO }
    }
    val audioMedia = remember(mediaAttachments) {
        mediaAttachments.filter { it.type == MediaType.AUDIO }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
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
                                IconButton(onClick = {
                                    if (isRecording) stopAndAttachRecording()
                                    onBack()
                                }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = if (memory == null) "New Story" else "Special Memory",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isFavorite) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                IconButton(onClick = { isFavorite = !isFavorite }) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Toggle favorite",
                                        tint = if (isFavorite) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    if (isRecording) stopAndAttachRecording()
                                    val cleanTitle = title.trim()
                                    if (cleanTitle.isEmpty()) {
                                        titleError = true
                                        Toast.makeText(context, "Please enter a story title", Toast.LENGTH_SHORT).show()
                                    } else {
                                        onSave(
                                            cleanTitle,
                                            RichTextCodec.encode(richDoc),
                                            coverImageUri,
                                            selectedCategory,
                                            isFavorite,
                                            dateMode,
                                            startDateText,
                                            endDateText,
                                            mediaAttachments
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "Save story",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Live recording bar
                    AnimatedVisibility(visible = isRecording) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.errorContainer)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Recording ${formatDurationMs(recordingElapsedMs)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Surface(
                                onClick = { stopAndAttachRecording() },
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.error
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Stop,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onError,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Stop",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onError
                                    )
                                }
                            }
                        }
                    }

                    // Existing reusable rich-text toolbar
                    EditorFormattingToolbar(
                        activeStyle = activeTypingStyle,
                        onToggleBold = { applyStyle(toggleBold = true) },
                        onToggleUnderline = { applyStyle(toggleUnderline = true) },
                        onSelectHighlight = { color ->
                            applyStyle(highlightColor = color, changeHighlight = true)
                        },
                        onSelectTextColor = { color ->
                            applyStyle(textColor = color, changeTextColor = true)
                        },
                        onSelectHeader = { level ->
                            applyStyle(headerLevel = level, changeHeader = true)
                        },
                        onToggleBulletList = {
                            val (newVal, newDoc) = RichTextCodec.toggleLinePrefix(
                                value = bodyField,
                                doc = richDoc,
                                prefixToToggle = RichTextCodec.BULLET_PREFIX,
                                otherPrefixes = listOf(
                                    RichTextCodec.CHECK_UNCHECKED_PREFIX,
                                    RichTextCodec.CHECK_CHECKED_PREFIX
                                )
                            )
                            bodyField = newVal
                            richDoc = newDoc
                        },
                        onToggleChecklist = {
                            val (newVal, newDoc) = RichTextCodec.toggleLinePrefix(
                                value = bodyField,
                                doc = richDoc,
                                prefixToToggle = RichTextCodec.CHECK_UNCHECKED_PREFIX,
                                otherPrefixes = listOf(
                                    RichTextCodec.BULLET_PREFIX,
                                    RichTextCodec.CHECK_CHECKED_PREFIX
                                )
                            )
                            bodyField = newVal
                            richDoc = newDoc
                        },
                        onSelectFontFamily = { font ->
                            applyStyle(fontFamily = font, changeFont = true)
                        }
                    )

                    // Media attachment action row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(onClick = { showAttachSheet = true }) {
                                    Icon(
                                        imageVector = Icons.Default.AttachFile,
                                        contentDescription = "Attach media",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            IconButton(onClick = { launchCameraPhoto() }) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = "Take photo",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = "Choose photos",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                if (isRecording) {
                                    stopAndAttachRecording()
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) startAudioRecording()
                                    else recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isRecording) "Stop" else "Record",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingVals ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Optional Cover Image
            if (coverBitmap != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    ) {
                        Image(
                            bitmap = coverBitmap,
                            contentDescription = "Story cover preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    coverPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoCamera,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Change cover",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { coverImageUri = null }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove cover image",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Surface(
                    onClick = {
                        coverPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Add optional cover image",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Title (required) & Rich-Text Story Content (optional)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BasicTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (titleError && it.isNotBlank()) titleError = false
                    },
                    textStyle = MaterialTheme.typography.headlineLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        Box {
                            if (title.isEmpty()) {
                                Text(
                                    text = "Story title (required)",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = if (titleError) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    }
                                )
                            }
                            inner()
                        }
                    }
                )
                if (titleError) {
                    Text(
                        text = "Title is required to save your story.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                BasicTextField(
                    value = bodyField,
                    onValueChange = { next ->
                        val updatedDoc = RichTextCodec.onTextChanged(
                            oldDoc = richDoc,
                            newText = next.text,
                            typingStyle = activeTypingStyle
                        )
                        richDoc = updatedDoc
                        bodyField = next
                        activeTypingStyle = RichTextCodec.styleAtSelection(
                            doc = updatedDoc,
                            selection = next.selection,
                            fallback = activeTypingStyle
                        )
                        bodyTextLayout?.let { layout ->
                            val offset = next.selection.end.coerceIn(0, layout.layoutInput.text.length)
                            val rect = layout.getCursorRect(offset)
                            scope.launch {
                                bodyBringIntoView.bringIntoView(rect)
                            }
                        }
                    },
                    onTextLayout = { bodyTextLayout = it },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = defaultTextColor
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    visualTransformation = RichTextCodec.visualTransformation(richDoc, defaultTextColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewRequester(bodyBringIntoView)
                        .onFocusChanged { isBodyFocused = it.isFocused },
                    decorationBox = { inner ->
                        Box(modifier = Modifier.padding(bottom = 16.dp)) {
                            if (bodyField.text.isEmpty()) {
                                Text(
                                    text = "Write your story here (optional)...",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                )
                            }
                            inner()
                        }
                    }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Optional Category Picker
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Category (optional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showCustomCategoryRow = !showCustomCategoryRow }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Custom",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        val selected = selectedCategory.equals(category, ignoreCase = true)
                        Surface(
                            onClick = {
                                selectedCategory = if (selected) null else category
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = if (selected) {
                                null
                            } else {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            }
                        ) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showCustomCategoryRow) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customCategoryInput,
                            onValueChange = { customCategoryInput = it },
                            placeholder = { Text("New category name") },
                            singleLine = true,
                            shape = RoundedCornerShape(999.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = {
                                val cleaned = customCategoryInput.trim()
                                if (cleaned.isNotEmpty()) {
                                    onAddCustomCategory(cleaned)
                                    selectedCategory = cleaned
                                    customCategoryInput = ""
                                    showCustomCategoryRow = false
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "Add",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Optional Date or Date Range
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Timeframe (optional • not required)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            SpecialMemoryDateMode.NONE to "No date",
                            SpecialMemoryDateMode.SINGLE to "Single date",
                            SpecialMemoryDateMode.RANGE to "Date range"
                        ).forEach { (mode, label) ->
                            val active = dateMode == mode
                            Surface(
                                onClick = { dateMode = mode },
                                shape = RoundedCornerShape(999.dp),
                                color = if (active) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    Color.Transparent
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (active) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = dateMode != SpecialMemoryDateMode.NONE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = startDateText,
                            onValueChange = { startDateText = it },
                            placeholder = {
                                Text(
                                    if (dateMode == SpecialMemoryDateMode.RANGE) "e.g. Summer 1998"
                                    else "e.g. June 2015"
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        if (dateMode == SpecialMemoryDateMode.RANGE) {
                            OutlinedTextField(
                                value = endDateText,
                                onValueChange = { endDateText = it },
                                placeholder = { Text("e.g. 2004") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Attached media previews
            if (visualMedia.isNotEmpty() || audioMedia.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Attached media",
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
                                    showRemove = true,
                                    onClick = { viewingMedia = item },
                                    onRemove = {
                                        mediaAttachments = mediaAttachments.filterNot { it === item }
                                    },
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
                            showRemove = true,
                            onRemove = {
                                mediaAttachments = mediaAttachments.filterNot { it === item }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Attachment bottom sheet
    if (showAttachSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAttachSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Add to story",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SpecialAttachSheetAction(
                        icon = Icons.Default.PhotoCamera,
                        label = "Take Photo",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = {
                            showAttachSheet = false
                            launchCameraPhoto()
                        }
                    )
                    SpecialAttachSheetAction(
                        icon = Icons.Default.Videocam,
                        label = "Record Video",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = {
                            showAttachSheet = false
                            launchCameraVideo()
                        }
                    )
                    SpecialAttachSheetAction(
                        icon = Icons.Default.PhotoLibrary,
                        label = "Choose Photos",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = {
                            showAttachSheet = false
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SpecialAttachSheetAction(
                        icon = Icons.Default.VideoLibrary,
                        label = "Choose Videos",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = {
                            showAttachSheet = false
                            videoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                    )
                    SpecialAttachSheetAction(
                        icon = Icons.Default.Mic,
                        label = "Record Audio",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        onClick = {
                            showAttachSheet = false
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) startAudioRecording()
                            else recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    )
                    SpecialAttachSheetAction(
                        icon = Icons.Default.AudioFile,
                        label = "Choose Audio",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        onClick = {
                            showAttachSheet = false
                            audioPickerLauncher.launch(arrayOf("audio/*"))
                        }
                    )
                }
            }
        }
    }

    viewingMedia?.let { media ->
        SpecialMediaViewerDialog(
            media = media,
            onDismiss = { viewingMedia = null }
        )
    }
}

@Composable
private fun SpecialAttachSheetAction(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = containerColor,
            modifier = Modifier.size(50.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
