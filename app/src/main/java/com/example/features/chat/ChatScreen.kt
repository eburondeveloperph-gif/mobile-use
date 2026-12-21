package com.example.features.chat

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.common.ConnectionState
import com.example.core.common.GroundingSource
import com.example.core.common.SUPPORTED_CHAT_MODELS
import com.example.core.common.UiState
import com.example.core.database.ChatMessage
import com.example.ui.theme.NovaCyan
import com.example.ui.theme.NovaIndigo
import com.example.ui.theme.NovaMint
import com.example.ui.theme.NovaRose

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    viewModel: NovaViewModel,
    onOpenHistory: () -> Unit,
    onOpenLive: () -> Unit,
    showMenuButton: Boolean = true,
) {
    val context = LocalContext.current
    val composer by viewModel.composer.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val liveState by viewModel.liveState.collectAsStateWithLifecycle()
    val activeModelId = profile?.preferredModel ?: "gemini-4-hydrogen"
    val activeModel = SUPPORTED_CHAT_MODELS.firstOrNull { it.id == activeModelId } ?: SUPPORTED_CHAT_MODELS.first()

    val listState = rememberLazyListState()
    var showModelMenu by remember { mutableStateOf(false) }
    var showAttachMenu by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> uri?.let { viewModel.attachImageUri(it) } }

    // Camera capture preview (no storage permission needed)
    val cameraCapture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bmp: Bitmap? -> bmp?.let { viewModel.attachBitmap(it) } }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) cameraCapture.launch(null) }

    // SAF Document picker
    val docPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? -> uri?.let { viewModel.attachDocumentUri(it) } }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) viewModel.toggleVoiceRecording() }

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()

    LaunchedEffect(messages.size, composer.streamingText.length) {
        val total = messages.size + (if (composer.isGenerating) 1 else 0)
        if (total > 0) listState.animateScrollToItem(total - 1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Minimal top header matching user theme
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showMenuButton) {
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.testTag("open_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Open conversation history"
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = if (showMenuButton) 0.dp else 12.dp)
                ) {
                    Text(
                        text = "nova",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "✦",
                        style = MaterialTheme.typography.titleSmall,
                        color = com.example.ui.theme.SolarOrange,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }
            }

            Box {
                Surface(
                    onClick = { showModelMenu = true },
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = CircleShape,
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .testTag("model_selector_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(com.example.ui.theme.SolarOrange)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${activeModel.label.removePrefix("Gemini ")} · Ready",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Select model",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                    DropdownMenu(
                        expanded = showModelMenu,
                        onDismissRequest = { showModelMenu = false }
                    ) {
                        SUPPORTED_CHAT_MODELS.forEach { m ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(m.label, style = MaterialTheme.typography.titleSmall)
                                            Spacer(Modifier.width(6.dp))
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = m.badge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = m.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    showModelMenu = false
                                    if (m.id == "gemini-4-live") onOpenLive()
                                    else viewModel.updatePreferredModel(m.id)
                                }
                            )
                        }
                    }
                }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            val md = viewModel.exportConversationMarkdown()
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, md)
                            }
                            context.startActivity(Intent.createChooser(send, "Export conversation"))
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Export conversation",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(
                    onClick = { viewModel.startNewConversation() },
                    modifier = Modifier.testTag("new_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New conversation"
                    )
                }
            }
        }

        // Active minimized live call pill
        AnimatedVisibility(visible = liveState.connectionState != ConnectionState.DISCONNECTED && liveState.connectionState != ConnectionState.ERROR) {
            Surface(
                onClick = onOpenLive,
                color = NovaCyan.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.GraphicEq, null, tint = NovaCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Live session active • ${liveState.connectionState.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NovaCyan
                        )
                    }
                    Text("Return", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Active delegated specialist worker banner (STEPS Card matching user theme)
        val agentTasks by viewModel.taskManager.tasks.collectAsStateWithLifecycle()
        val runningTask = agentTasks.firstOrNull {
            it.status == com.example.execution.AgentTaskStatus.RUNNING ||
                it.status == com.example.execution.AgentTaskStatus.PAUSED ||
                it.status == com.example.execution.AgentTaskStatus.AWAITING_CONFIRMATION
        }
        AnimatedVisibility(visible = runningTask != null) {
            runningTask?.let { task ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = com.example.ui.theme.SolarOrange.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Working in ${task.objective.take(24)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = com.example.ui.theme.SolarOrange,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.orchestrator.emergencyStop() },
                                modifier = Modifier.testTag("chat_banner_stop_task")
                            ) {
                                Icon(Icons.Rounded.Stop, "Emergency stop task", tint = com.example.ui.theme.SolarRose, modifier = Modifier.size(20.dp))
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "STEPS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))

                        val history = task.stepHistory
                        if (history.isNotEmpty()) {
                            history.takeLast(3).forEach { st ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Text("✓", color = com.example.ui.theme.SolarEmerald, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 8.dp))
                                    Text(st, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            if (task.status == com.example.execution.AgentTaskStatus.AWAITING_CONFIRMATION) {
                                Text("○", color = com.example.ui.theme.SolarOrange, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 8.dp))
                                Text(
                                    text = "${task.currentStep} [needs your OK]",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = com.example.ui.theme.SolarOrange,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    strokeWidth = 2.dp,
                                    color = com.example.ui.theme.SolarOrange
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = task.currentStep,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Error banner
        composer.errorBanner?.let { err ->
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.dismissError() }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss error",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Messages list or Welcome empty state
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (messagesState) {
                is UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is UiState.Error -> {
                    Text(
                        text = (messagesState as UiState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp)
                    )
                }
                is UiState.Success -> {
                    if (messages.isEmpty() && !composer.isGenerating) {
                        WelcomeEmptyState(
                            onPromptSelected = { prompt, useSearch ->
                                if (useSearch) viewModel.updatePreferredModel("gemini-helium")
                                viewModel.sendMessage(prompt)
                            },
                            onStartLive = onOpenLive
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                ChatMessageBubble(message = msg)
                            }
                            if (composer.isGenerating) {
                                item(key = "streaming_indicator") {
                                    StreamingAssistantBubble(
                                        partialText = composer.streamingText,
                                        toolName = composer.activeToolStatus
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Attachments preview strip
        if (composer.selectedImages.isNotEmpty() || composer.attachedDocument != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                composer.selectedImages.forEachIndexed { idx, bmp ->
                    Box(modifier = Modifier.size(64.dp)) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Selected image ${idx + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))
                        )
                        IconButton(
                            onClick = { viewModel.removeImageAt(idx) },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.65f),
                                shape = CircleShape,
                                modifier = Modifier.size(22.dp)
                            ) {
                                Icon(Icons.Rounded.Close, "Remove image", tint = Color.White, modifier = Modifier.padding(3.dp))
                            }
                        }
                    }
                }
                composer.attachedDocument?.let { doc ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AttachFile, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = doc.fileName,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 160.dp)
                            )
                            IconButton(onClick = { viewModel.clearAttachment() }) {
                                Icon(Icons.Rounded.Close, "Remove file", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Persistent Bottom Composer
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box {
                    IconButton(
                        onClick = { showAttachMenu = true },
                        modifier = Modifier.testTag("attach_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Attach media or file"
                        )
                    }
                    DropdownMenu(
                        expanded = showAttachMenu,
                        onDismissRequest = { showAttachMenu = false }
                    ) {
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.Image, null) },
                            text = { Text("Photo gallery") },
                            onClick = {
                                showAttachMenu = false
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.CameraAlt, null) },
                            text = { Text("Take photo") },
                            onClick = {
                                showAttachMenu = false
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    cameraCapture.launch(null)
                                } else {
                                    cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                }
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.AttachFile, null) },
                            text = { Text("Attach document") },
                            onClick = {
                                showAttachMenu = false
                                docPicker.launch(arrayOf("text/*", "application/pdf", "application/json"))
                            }
                        )
                    }
                }

                TextField(
                    value = composer.text,
                    onValueChange = { viewModel.updateComposerText(it) },
                    placeholder = {
                        Text(
                            text = if (composer.isRecordingVoice) "Recording… tap mic to send" else "Ask Nova anything…",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    maxLines = 5,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("message_input")
                )

                Spacer(Modifier.width(4.dp))

                IconButton(
                    onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                            viewModel.toggleVoiceRecording()
                        } else {
                            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.testTag("voice_record_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = if (composer.isRecordingVoice) "Stop recording and send" else "Record voice message",
                        tint = if (composer.isRecordingVoice) NovaRose else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                when {
                    composer.isGenerating -> {
                        Surface(
                            onClick = { viewModel.stopGeneration() },
                            shape = CircleShape,
                            color = NovaRose,
                            modifier = Modifier.size(48.dp).testTag("stop_generation_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Stop, "Stop generation", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                    }

                    composer.text.isNotBlank() || composer.selectedImages.isNotEmpty() || composer.attachedDocument != null -> {
                        Surface(
                            onClick = { viewModel.sendMessage() },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp).testTag("send_message_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Send,
                                    "Send message",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    else -> {
                        Surface(
                            onClick = onOpenLive,
                            shape = CircleShape,
                            color = Color.Transparent,
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    Brush.linearGradient(listOf(NovaCyan, NovaIndigo)),
                                    CircleShape
                                )
                                .testTag("open_live_voice_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.GraphicEq, "Start live voice conversation", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeEmptyState(
    onPromptSelected: (String, Boolean) -> Unit,
    onStartLive: () -> Unit,
) {
    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val greeting = remember(hour) {
        when {
            hour in 5..11 -> "Magandang umaga."
            hour in 12..17 -> "Magandang hapon."
            else -> "Magandang gabi."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = greeting,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Tap the orb and just talk.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))

        // Center clickable Solar Orb
        Surface(
            onClick = onStartLive,
            color = Color.Transparent,
            shape = CircleShape,
            modifier = Modifier.testTag("empty_start_live_button")
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                com.example.features.live.NovaOrbCanvas(
                    state = ConnectionState.DISCONNECTED,
                    amplitude = 0.08f,
                    size = 210.dp
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Tap to talk",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = com.example.ui.theme.SolarOrangeGlow
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // TRY SAYING section matching user screenshot Screen 1
        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "TRY SAYING",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SuggestionChipCard("I-on ang Wi-Fi", "I-on ang Wi-Fi", false, onPromptSelected)
                SuggestionChipCard("Search YouTube for lofi", "Search YouTube for lofi", true, onPromptSelected)
                SuggestionChipCard("Text Kim: pauwi na ako", "Text Kim: pauwi na ako", false, onPromptSelected)
                SuggestionChipCard("Morning brief", "Give me my morning brief: battery, time, and tech news.", false, onPromptSelected)
            }
        }
    }
}

@Composable
private fun SuggestionChipCard(
    title: String,
    prompt: String,
    useSearch: Boolean,
    onClick: (String, Boolean) -> Unit,
) {
    Surface(
        onClick = { onClick(prompt, useSearch) },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatMessageBubble(message: ChatMessage) {
    val context = LocalContext.current
    val isUser = message.role == "user"
    val sources = remember(message.sources) { message.parsedSources() }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier.widthIn(max = 320.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Surface(
                color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (isUser) 20.dp else 6.dp,
                    bottomEnd = if (isUser) 6.dp else 20.dp
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    if (isUser) {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        MarkdownMessageText(
                            markdown = message.text,
                            textColor = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Grounding source pills
            if (sources.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sources.take(5).forEach { src ->
                        SourceCitationChip(src) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(src.url)))
                            }
                        }
                    }
                }
            }

            if (!isUser) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    if (!message.toolCallName.isNullOrBlank()) {
                        Icon(Icons.Rounded.Build, null, tint = NovaMint, modifier = Modifier.size(12.dp))
                        Text(message.toolCallName, style = MaterialTheme.typography.labelSmall, color = NovaMint)
                    }
                    if (!message.modelName.isNullOrBlank()) {
                        Text(
                            text = message.modelName.removePrefix("gemini-"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (message.latencyMs != null && message.latencyMs > 0) {
                        Text(
                            text = "${message.latencyMs}ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Nova reply", message.text))
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy response",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceCitationChip(source: GroundingSource, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Public, null, tint = NovaCyan, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = source.title,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 150.dp)
            )
            Spacer(Modifier.width(3.dp))
            Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(11.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StreamingAssistantBubble(partialText: String, toolName: String?) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp),
        modifier = Modifier.widthIn(max = 320.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            if (!toolName.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = if (partialText.isNotBlank()) 6.dp else 0.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(13.dp), strokeWidth = 2.dp, color = NovaMint)
                    Spacer(Modifier.width(8.dp))
                    Text("Running $toolName…", style = MaterialTheme.typography.labelMedium, color = NovaMint)
                }
            }
            if (partialText.isNotBlank()) {
                MarkdownMessageText(markdown = partialText)
            } else if (toolName.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Thinking…", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
