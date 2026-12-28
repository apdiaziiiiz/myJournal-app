package com.example.myjournal.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.myjournal.domain.model.JournalEntry
import com.example.myjournal.domain.model.MediaAttachment
import com.example.myjournal.domain.model.MediaType
import com.example.myjournal.domain.model.Mood
import com.example.myjournal.ui.components.EditorFormattingToolbar
import com.example.myjournal.ui.util.ActiveTypingStyle
import com.example.myjournal.ui.util.EditorFontFamily
import com.example.myjournal.ui.util.HeaderLevel
import com.example.myjournal.ui.util.LocalMediaStorage
import com.example.myjournal.ui.util.RichTextCodec
import com.example.myjournal.ui.util.accentColor
import com.example.myjournal.ui.util.icon
import com.example.myjournal.ui.util.rememberLocalImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun JournalEditorScreen(
    entry: JournalEntry?,
    onSave: (
        title: String,
        content: String,
        mood: Mood,
        isFavorite: Boolean,
        mediaAttachments: List<MediaAttachment>
    ) -> Unit,
    onBack: () -> Unit,
    onToggleFavoriteDirect: ((Boolean) -> Unit)? = null,
    onUpdateContentDirect: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Separate Viewing vs Editing: existing memories open in View mode, new memories open in Edit mode
    var isEditing by remember(entry?.id) { mutableStateOf(entry == null) }

    var title by remember(entry?.id) { mutableStateOf(entry?.title ?: "") }
    var richDoc by remember(entry?.id) { mutableStateOf(RichTextCodec.decode(entry?.content ?: "")) }
    var contentValue by remember(entry?.id) {
        val initialText = richDoc.text
        mutableStateOf(TextFieldValue(text = initialText, selection = TextRange(initialText.length)))
    }
    var typingStyle by remember(entry?.id) { mutableStateOf(ActiveTypingStyle()) }
    var isContentFocused by remember { mutableStateOf(false) }
    val isImeVisible = WindowInsets.isImeVisible
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    LaunchedEffect(contentValue.text, contentValue.selection, isImeVisible, isContentFocused) {
        if (isEditing && isContentFocused && isImeVisible) {
            val layout = textLayoutResult ?: return@LaunchedEffect
            val cursorOffset = contentValue.selection.end.coerceIn(0, layout.layoutInput.text.length)
            val rect = layout.getCursorRect(cursorOffset)
            // Add small breathing room below the cursor so the active line sits clearly above the toolbar
            val paddedRect = rect.copy(bottom = rect.bottom + 48f)
            bringIntoViewRequester.bringIntoView(paddedRect)
        }
    }
    val activeStyle = remember(richDoc, contentValue.selection, typingStyle) {
        RichTextCodec.styleAtSelection(richDoc, contentValue.selection, typingStyle)
    }

    var selectedMood by remember(entry?.id) { mutableStateOf(entry?.mood ?: Mood.CALM) }
    var isFavorite by remember(entry?.id) { mutableStateOf(entry?.isFavorite ?: false) }
    var mediaList by remember(entry?.id) { mutableStateOf(entry?.mediaAttachments ?: emptyList()) }

    // Sync state when an existing entry finishes loading asynchronously
    LaunchedEffect(entry) {
        if (entry != null && !isEditing) {
            title = entry.title
            val decoded = RichTextCodec.decode(entry.content)
            richDoc = decoded
            contentValue = TextFieldValue(text = decoded.text, selection = TextRange(decoded.text.length))
            selectedMood = entry.mood
            isFavorite = entry.isFavorite
            mediaList = entry.mediaAttachments
        }
    }

    var showAttachSheet by remember { mutableStateOf(false) }
    var showAudioRecordDialog by remember { mutableStateOf(false) }
    var isRecordingAudio by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var audioRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var currentAudioFile by remember { mutableStateOf<File?>(null) }
    var pendingCaptureFile by remember { mutableStateOf<File?>(null) }
    var pendingCameraAction by remember { mutableStateOf<String?>(null) } // "photo" or "video"

    var previewImagePath by remember { mutableStateOf<String?>(null) }
    var playingAudioUri by remember { mutableStateOf<String?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var audioPositionMs by remember { mutableIntStateOf(0) }
    var audioDurationMs by remember { mutableIntStateOf(0) }

    LaunchedEffect(playingAudioUri, mediaPlayer) {
        val player = mediaPlayer
        if (playingAudioUri != null && player != null) {
            while (playingAudioUri != null && mediaPlayer === player) {
                try {
                    if (player.isPlaying) {
                        audioPositionMs = player.currentPosition.coerceAtLeast(0)
                        if (player.duration > 0) {
                            audioDurationMs = player.duration
                        }
                    }
                } catch (_: Exception) {
                    break
                }
                delay(100)
            }
        }
    }

    LaunchedEffect(isRecordingAudio) {
        if (isRecordingAudio) {
            recordingSeconds = 0
            while (isRecordingAudio) {
                delay(1000)
                recordingSeconds++
            }
        }
    }

    fun stopAndReleaseRecorder() {
        try {
            audioRecorder?.stop()
        } catch (_: Exception) {
        }
        try {
            audioRecorder?.release()
        } catch (_: Exception) {
        }
        audioRecorder = null
        isRecordingAudio = false
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer?.release()
            } catch (_: Exception) {
            }
            mediaPlayer = null
            stopAndReleaseRecorder()
        }
    }

    fun createMediaFile(extension: String): File {
        val dir = File(context.filesDir, "memory_media").apply { mkdirs() }
        return File(dir, "${UUID.randomUUID()}.$extension")
    }

    fun fileToContentUri(file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun addMediaPath(path: String, type: MediaType) {
        mediaList = mediaList + MediaAttachment(
            entryId = entry?.id ?: 0L,
            uri = path,
            type = type,
            timestamp = System.currentTimeMillis()
        )
    }

    fun addMediaFromUri(uri: Uri, type: MediaType) {
        scope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                LocalMediaStorage.copyUriToInternalStorage(context, uri, folder = "memory_media")
            }
            addMediaPath(savedPath ?: uri.toString(), type)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) addMediaFromUri(uri, MediaType.IMAGE)
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) addMediaFromUri(uri, MediaType.VIDEO)
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) addMediaFromUri(uri, MediaType.AUDIO)
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCaptureFile
        pendingCaptureFile = null
        if (success && file != null && file.exists()) {
            addMediaPath(file.absolutePath, MediaType.IMAGE)
        } else {
            file?.delete()
        }
    }

    val captureVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        val file = pendingCaptureFile
        pendingCaptureFile = null
        if (success && file != null && file.exists()) {
            addMediaPath(file.absolutePath, MediaType.VIDEO)
        } else {
            file?.delete()
        }
    }

    fun launchCameraPhoto() {
        try {
            val file = createMediaFile("jpg")
            pendingCaptureFile = file
            takePictureLauncher.launch(fileToContentUri(file))
        } catch (_: Exception) {
            pendingCaptureFile = null
            Toast.makeText(context, "Unable to open camera", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchCameraVideo() {
        try {
            val file = createMediaFile("mp4")
            pendingCaptureFile = file
            captureVideoLauncher.launch(fileToContentUri(file))
        } catch (_: Exception) {
            pendingCaptureFile = null
            Toast.makeText(context, "Unable to open video recorder", Toast.LENGTH_SHORT).show()
        }
    }

    fun startAudioRecording() {
        try {
            val file = createMediaFile("m4a")
            currentAudioFile = file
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
                setAudioEncodingBitRate(96000)
                setAudioSamplingRate(44100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            audioRecorder = recorder
            isRecordingAudio = true
            showAudioRecordDialog = true
        } catch (_: Exception) {
            currentAudioFile?.delete()
            currentAudioFile = null
            stopAndReleaseRecorder()
            Toast.makeText(context, "Unable to start microphone recording", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingCameraAction
        pendingCameraAction = null
        if (granted) {
            if (action == "photo") launchCameraPhoto() else if (action == "video") launchCameraVideo()
        } else {
            Toast.makeText(context, "Camera permission is required to capture media", Toast.LENGTH_SHORT).show()
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startAudioRecording()
        } else {
            Toast.makeText(context, "Microphone permission is required to record voice", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestCameraAndLaunch(action: String) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        if (granted) {
            if (action == "photo") launchCameraPhoto() else launchCameraVideo()
        } else {
            pendingCameraAction = action
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun requestAudioAndRecord() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        if (granted) {
            startAudioRecording()
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun toggleAudioPlayback(path: String) {
        if (playingAudioUri == path) {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            } catch (_: Exception) {
            }
            mediaPlayer = null
            playingAudioUri = null
            audioPositionMs = 0
            audioDurationMs = 0
            return
        }
        try {
            mediaPlayer?.release()
            val player = MediaPlayer().apply {
                val file = File(path)
                if (file.exists()) {
                    setDataSource(file.absolutePath)
                } else {
                    setDataSource(context, Uri.parse(path))
                }
                prepare()
                start()
                setOnCompletionListener {
                    playingAudioUri = null
                    audioPositionMs = 0
                    try {
                        release()
                    } catch (_: Exception) {
                    }
                    mediaPlayer = null
                }
            }
            audioDurationMs = player.duration.coerceAtLeast(0)
            audioPositionMs = 0
            mediaPlayer = player
            playingAudioUri = path
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to play audio clip", Toast.LENGTH_SHORT).show()
            playingAudioUri = null
            audioPositionMs = 0
            audioDurationMs = 0
        }
    }

    fun openVideo(path: String) {
        try {
            val file = File(path)
            val uri = if (file.exists()) fileToContentUri(file) else Uri.parse(path)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "video/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No video player found", Toast.LENGTH_SHORT).show()
        }
    }

    val displayTimestamp = entry?.timestamp ?: System.currentTimeMillis()
    val formattedDate = remember(displayTimestamp) {
        SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault()).format(Date(displayTimestamp))
    }
    val wordCount = remember(richDoc.text) {
        richDoc.text.split("\\s+".toRegex()).count { it.isNotBlank() }
    }
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    fun applyFormattingToSelection(
        updateTyping: (ActiveTypingStyle) -> ActiveTypingStyle,
        updateSpan: (com.example.myjournal.ui.util.RichSpan) -> com.example.myjournal.ui.util.RichSpan
    ) {
        val selStart = minOf(contentValue.selection.start, contentValue.selection.end)
        val selEnd = maxOf(contentValue.selection.start, contentValue.selection.end)
        if (selStart < selEnd) {
            richDoc = RichTextCodec.applySpanStyle(richDoc, selStart, selEnd, updateSpan)
        } else {
            typingStyle = updateTyping(typingStyle)
        }
    }

    fun applyHeaderToCurrentLines(level: HeaderLevel) {
        val (lineStart, lineEnd) = RichTextCodec.lineBoundsForSelection(contentValue.text, contentValue.selection)
        if (lineEnd > lineStart) {
            richDoc = RichTextCodec.applySpanStyle(richDoc, lineStart, lineEnd) { span ->
                span.copy(headerLevel = level)
            }
        }
        typingStyle = typingStyle.copy(headerLevel = level)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 0.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable { onBack() }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    !isEditing -> "Memory"
                                    entry == null -> "New memory"
                                    else -> "Editing memory"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (isFavorite) MaterialTheme.colorScheme.tertiaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        val next = !isFavorite
                                        isFavorite = next
                                        if (!isEditing) {
                                            onToggleFavoriteDirect?.invoke(next)
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Default.Favorite
                                        else Icons.Default.FavoriteBorder,
                                        contentDescription = "Toggle favorite",
                                        tint = if (isFavorite) Color(0xFFD64550)
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (isEditing) {
                                Button(
                                    onClick = {
                                        val encodedContent = RichTextCodec.encode(richDoc)
                                        onSave(title, encodedContent, selectedMood, isFavorite, mediaList)
                                    },
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text("Save memory", style = MaterialTheme.typography.labelLarge)
                                }
                            } else {
                                Button(
                                    onClick = { isEditing = true },
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Edit", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        },
        bottomBar = {
            if (isEditing) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.navigationBarsPadding().imePadding()
                ) {
                    Column {
                        // Keyboard-attached formatting toolbar: shown only when content editor is focused and IME is visible
                        AnimatedVisibility(
                            visible = isContentFocused && isImeVisible,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            EditorFormattingToolbar(
                                activeStyle = activeStyle,
                                onToggleBold = {
                                    val nextBold = !activeStyle.bold
                                    applyFormattingToSelection(
                                        updateTyping = { it.copy(bold = nextBold) },
                                        updateSpan = { it.copy(bold = nextBold) }
                                    )
                                },
                                onToggleUnderline = {
                                    val nextUnderline = !activeStyle.underline
                                    applyFormattingToSelection(
                                        updateTyping = { it.copy(underline = nextUnderline) },
                                        updateSpan = { it.copy(underline = nextUnderline) }
                                    )
                                },
                                onSelectHighlight = { colorArgb ->
                                    applyFormattingToSelection(
                                        updateTyping = { it.copy(highlightColor = colorArgb) },
                                        updateSpan = { it.copy(highlightColor = colorArgb) }
                                    )
                                },
                                onSelectTextColor = { colorArgb ->
                                    applyFormattingToSelection(
                                        updateTyping = { it.copy(textColor = colorArgb) },
                                        updateSpan = { it.copy(textColor = colorArgb) }
                                    )
                                },
                                onSelectHeader = { level ->
                                    applyHeaderToCurrentLines(level)
                                },
                                onToggleBulletList = {
                                    val (updatedValue, updatedDoc) = RichTextCodec.toggleLinePrefix(
                                        value = contentValue,
                                        doc = richDoc,
                                        prefixToToggle = RichTextCodec.BULLET_PREFIX,
                                        otherPrefixes = listOf(
                                            RichTextCodec.CHECK_UNCHECKED_PREFIX,
                                            RichTextCodec.CHECK_CHECKED_PREFIX
                                        )
                                    )
                                    contentValue = updatedValue
                                    richDoc = updatedDoc
                                },
                                onToggleChecklist = {
                                    val (updatedValue, updatedDoc) = RichTextCodec.toggleLinePrefix(
                                        value = contentValue,
                                        doc = richDoc,
                                        prefixToToggle = RichTextCodec.CHECK_UNCHECKED_PREFIX,
                                        otherPrefixes = listOf(
                                            RichTextCodec.BULLET_PREFIX,
                                            RichTextCodec.CHECK_CHECKED_PREFIX
                                        )
                                    )
                                    contentValue = updatedValue
                                    richDoc = updatedDoc
                                },
                                onSelectFontFamily = { font ->
                                    val storedFont = if (font == EditorFontFamily.DEFAULT) null else font
                                    applyFormattingToSelection(
                                        updateTyping = { it.copy(fontFamily = storedFont) },
                                        updateSpan = { it.copy(fontFamily = storedFont) }
                                    )
                                }
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Insert / Upload from phone
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable { showAttachSheet = true }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AttachFile,
                                        contentDescription = "Upload from phone",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            // 3 live capture controls: Camera Photo, Record Video, Record Voice
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { requestCameraAndLaunch("photo") }) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoCamera,
                                        contentDescription = "Take photo",
                                        tint = Color(0xFF2E9E6B)
                                    )
                                }
                                IconButton(onClick = { requestCameraAndLaunch("video") }) {
                                    Icon(
                                        imageVector = Icons.Default.Videocam,
                                        contentDescription = "Record video",
                                        tint = Color(0xFF4A78B8)
                                    )
                                }
                                Button(
                                    onClick = { requestAudioAndRecord() },
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Record", style = MaterialTheme.typography.labelMedium)
                                }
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
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Date & Time Metadata
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "$wordCount words",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isEditing) {
                // EDIT MODE: Borderless editorial writing surface
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BasicTextField(
                        value = title,
                        onValueChange = { title = it },
                        textStyle = TextStyle(
                            fontSize = 28.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { innerTextField ->
                            Box {
                                if (title.isEmpty()) {
                                    Text(
                                        text = "Memory title",
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontSize = 28.sp,
                                            lineHeight = 34.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    BasicTextField(
                        value = contentValue,
                        onValueChange = { newValue ->
                            val textChanged = newValue.text != contentValue.text
                            if (textChanged) {
                                richDoc = RichTextCodec.onTextChanged(richDoc, newValue.text, typingStyle)
                                contentValue = newValue
                            } else if (
                                newValue.selection.collapsed &&
                                newValue.selection != contentValue.selection
                            ) {
                                // Toggle checkbox directly when tapping the box glyph ("☐" / "☑") in the text
                                val cursor = newValue.selection.start
                                val (lineStart, lineEnd) = RichTextCodec.lineBoundsForSelection(
                                    newValue.text,
                                    newValue.selection
                                )
                                val lineText = newValue.text.substring(lineStart, lineEnd)
                                val tappedBox = RichTextCodec.isChecklistLine(lineText) &&
                                    (cursor == lineStart || cursor == lineStart + 1)
                                if (tappedBox) {
                                    val (toggledValue, toggledDoc) = RichTextCodec.toggleCheckboxAtSelection(
                                        value = newValue,
                                        doc = richDoc
                                    )
                                    val afterBox = (lineStart + 2).coerceAtMost(toggledValue.text.length)
                                    richDoc = toggledDoc
                                    contentValue = toggledValue.copy(selection = TextRange(afterBox))
                                } else {
                                    contentValue = newValue
                                }
                            } else {
                                contentValue = newValue
                            }
                        },
                        visualTransformation = remember(richDoc, onSurfaceColor) {
                            RichTextCodec.visualTransformation(richDoc, onSurfaceColor)
                        },
                        onTextLayout = { layout ->
                            textLayoutResult = layout
                        },
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 26.sp,
                            color = onSurfaceColor
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 160.dp)
                            .bringIntoViewRequester(bringIntoViewRequester)
                            .onFocusChanged { focusState ->
                                isContentFocused = focusState.isFocused
                            },
                        decorationBox = { innerTextField ->
                            Box {
                                if (contentValue.text.isEmpty()) {
                                    Text(
                                        text = "Write your thoughts and reflections...",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }

                // Mood selector (all 8 moods with colorful icons)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "How are you feeling?",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Mood.entries.forEach { mood ->
                            val isSelected = selectedMood == mood
                            val moodColor = mood.accentColor()
                            Surface(
                                color = if (isSelected) moodColor.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = CircleShape,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) moodColor
                                    else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { selectedMood = mood }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = mood.icon(),
                                        contentDescription = null,
                                        tint = moodColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = mood.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) moodColor
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // VIEW MODE: Clean dedicated reading view
                val moodColor = selectedMood.accentColor()
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(
                        color = moodColor.copy(alpha = 0.14f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, moodColor.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = selectedMood.icon(),
                                contentDescription = null,
                                tint = moodColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = selectedMood.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = moodColor
                            )
                        }
                    }

                    Text(
                        text = title.ifBlank { "Untitled Memory" },
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 30.sp,
                            lineHeight = 36.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (richDoc.text.isBlank()) {
                        Text(
                            text = "No text recorded for this memory.",
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val lines = remember(richDoc.text) { richDoc.text.split('\n') }
                        val hasChecklist = remember(lines) { lines.any { RichTextCodec.isChecklistLine(it) } }
                        if (!hasChecklist) {
                            val rendered = remember(richDoc, onSurfaceColor) {
                                RichTextCodec.toAnnotatedString(richDoc, onSurfaceColor)
                            }
                            Text(
                                text = rendered,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                                color = onSurfaceColor
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                lines.forEachIndexed { index, line ->
                                    when {
                                        line.startsWith(RichTextCodec.CHECK_UNCHECKED_PREFIX) ||
                                            line.startsWith(RichTextCodec.CHECK_CHECKED_PREFIX) -> {
                                            val isChecked = line.startsWith(RichTextCodec.CHECK_CHECKED_PREFIX)
                                            val itemText = line
                                                .removePrefix(RichTextCodec.CHECK_UNCHECKED_PREFIX)
                                                .removePrefix(RichTextCodec.CHECK_CHECKED_PREFIX)
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        val updated = RichTextCodec.toggleCheckboxAtLine(richDoc, index)
                                                        richDoc = updated
                                                        contentValue = TextFieldValue(
                                                            text = updated.text,
                                                            selection = TextRange(updated.text.length)
                                                        )
                                                        onUpdateContentDirect?.invoke(RichTextCodec.encode(updated))
                                                    }
                                                    .padding(vertical = 2.dp)
                                            ) {
                                                Checkbox(
                                                    checked = isChecked,
                                                    onCheckedChange = {
                                                        val updated = RichTextCodec.toggleCheckboxAtLine(richDoc, index)
                                                        richDoc = updated
                                                        contentValue = TextFieldValue(
                                                            text = updated.text,
                                                            selection = TextRange(updated.text.length)
                                                        )
                                                        onUpdateContentDirect?.invoke(RichTextCodec.encode(updated))
                                                    }
                                                )
                                                Text(
                                                    text = itemText,
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        lineHeight = 26.sp,
                                                        textDecoration = if (isChecked) TextDecoration.LineThrough else null
                                                    ),
                                                    color = if (isChecked) {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    } else {
                                                        onSurfaceColor
                                                    }
                                                )
                                            }
                                        }
                                        else -> {
                                            Text(
                                                text = line,
                                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                                                color = onSurfaceColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // WhatsApp-style Attached Media Previews (Images, Videos, Audio)
            if (mediaList.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Attached media (${mediaList.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val visualMedia = mediaList.filter { it.type == MediaType.IMAGE || it.type == MediaType.VIDEO }
                    val audioMedia = mediaList.filter { it.type == MediaType.AUDIO }

                    if (visualMedia.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            visualMedia.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { item ->
                                        VisualMediaCard(
                                            media = item,
                                            isEditing = isEditing,
                                            onOpen = {
                                                if (item.type == MediaType.IMAGE) {
                                                    previewImagePath = item.uri
                                                } else {
                                                    openVideo(item.uri)
                                                }
                                            },
                                            onRemove = {
                                                mediaList = mediaList.filterNot { it === item }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    audioMedia.forEach { item ->
                        val isThisPlaying = playingAudioUri == item.uri
                        AudioMediaCard(
                            media = item,
                            isPlaying = isThisPlaying,
                            positionMs = if (isThisPlaying) audioPositionMs else 0,
                            durationMs = if (isThisPlaying) audioDurationMs else 0,
                            isEditing = isEditing,
                            onPlayPause = { toggleAudioPlayback(item.uri) },
                            onRemove = {
                                if (playingAudioUri == item.uri) toggleAudioPlayback(item.uri)
                                mediaList = mediaList.filterNot { it === item }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // WhatsApp-style Attachment Bottom Sheet
    if (showAttachSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAttachSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = "Attach to memory",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AttachSheetAction(
                        label = "Choose Photo",
                        icon = Icons.Default.PhotoLibrary,
                        containerColor = Color(0xFFD9F2E4),
                        iconTint = Color(0xFF1E7E53),
                        onClick = {
                            showAttachSheet = false
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    AttachSheetAction(
                        label = "Choose Video",
                        icon = Icons.Default.VideoLibrary,
                        containerColor = Color(0xFFDDEAF9),
                        iconTint = Color(0xFF2D62A8),
                        onClick = {
                            showAttachSheet = false
                            videoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                    )
                    AttachSheetAction(
                        label = "Choose Audio",
                        icon = Icons.Default.AudioFile,
                        containerColor = Color(0xFFFFEFD3),
                        iconTint = Color(0xFF9D6C12),
                        onClick = {
                            showAttachSheet = false
                            audioPicker.launch("audio/*")
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Voice Reflection Recording Dialog
    if (showAudioRecordDialog) {
        val mm = recordingSeconds / 60
        val ss = recordingSeconds % 60
        val timerText = String.format(Locale.getDefault(), "%02d:%02d", mm, ss)

        Dialog(
            onDismissRequest = {
                stopAndReleaseRecorder()
                currentAudioFile?.delete()
                currentAudioFile = null
                showAudioRecordDialog = false
            }
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Voice reflection",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = timerText,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = FontFamily.Monospace
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Simple waveform bars
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.height(48.dp)
                    ) {
                        val baseHeights = listOf(16, 30, 42, 22, 46, 28, 38, 20, 40, 18)
                        baseHeights.forEachIndexed { idx, h ->
                            val pulse = if (isRecordingAudio && (recordingSeconds + idx) % 2 == 0) 6 else 0
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height((h - pulse).coerceAtLeast(10).dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx % 2 == 0) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.primary
                                    )
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    stopAndReleaseRecorder()
                                    currentAudioFile?.delete()
                                    currentAudioFile = null
                                    showAudioRecordDialog = false
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Discard recording",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val savedFile = currentAudioFile
                                    stopAndReleaseRecorder()
                                    currentAudioFile = null
                                    showAudioRecordDialog = false
                                    if (savedFile != null && savedFile.exists() && savedFile.length() > 0) {
                                        addMediaPath(savedFile.absolutePath, MediaType.AUDIO)
                                    } else {
                                        savedFile?.delete()
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Save voice note",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Full-screen Image Preview Dialog
    if (previewImagePath != null) {
        val fullBitmap = rememberLocalImageBitmap(previewImagePath, maxSizePx = 1280)
        Dialog(
            onDismissRequest = { previewImagePath = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { previewImagePath = null },
                contentAlignment = Alignment.Center
            ) {
                if (fullBitmap != null) {
                    Image(
                        bitmap = fullBitmap,
                        contentDescription = "Memory photo preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }
                IconButton(
                    onClick = { previewImagePath = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close preview",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun VisualMediaCard(
    media: MediaAttachment,
    isEditing: Boolean,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bitmap = if (media.type == MediaType.IMAGE) {
        rememberLocalImageBitmap(media.uri, maxSizePx = 512)
    } else null

    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Attached photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (media.type == MediaType.VIDEO) Color(0xFF1F3647)
                            else MaterialTheme.colorScheme.surfaceContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (media.type == MediaType.VIDEO) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.9f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play video",
                                tint = Color(0xFF245B45),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            if (isEditing) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC26332C))
                        .clickable(onClick = onRemove),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove attachment",
                        tint = Color(0xFFFFFDF8),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Surface(
                color = Color(0xBF26332C),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (media.type == MediaType.VIDEO) Icons.Default.Videocam
                        else Icons.Default.Image,
                        contentDescription = null,
                        tint = Color(0xFFFFFDF8),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (media.type == MediaType.VIDEO) "Video" else "Photo",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFFDF8)
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioMediaCard(
    media: MediaAttachment,
    isPlaying: Boolean,
    positionMs: Int,
    durationMs: Int,
    isEditing: Boolean,
    onPlayPause: () -> Unit,
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    val staticDurationMs = remember(media.uri) {
        val retriever = MediaMetadataRetriever()
        try {
            val file = File(media.uri)
            if (file.exists()) {
                retriever.setDataSource(file.absolutePath)
            } else {
                retriever.setDataSource(context, Uri.parse(media.uri))
            }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toIntOrNull() ?: 0
        } catch (_: Exception) {
            0
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    val totalMs = if (durationMs > 0) durationMs else staticDurationMs
    val currentMs = if (isPlaying) positionMs.coerceIn(0, totalMs.coerceAtLeast(1)) else 0
    val remainingMs = (totalMs - currentMs).coerceAtLeast(0)
    val progress = if (isPlaying && totalMs > 0) {
        (currentMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val remainingSec = (remainingMs + 500) / 1000
    val timeText = String.format(
        Locale.getDefault(),
        "%02d:%02d",
        remainingSec / 60,
        remainingSec % 60
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onPlayPause)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause audio" else "Play audio",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Voice note",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            }

            if (isEditing) {
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove audio",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachSheetAction(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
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
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}
