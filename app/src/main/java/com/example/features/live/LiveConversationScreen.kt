package com.example.features.live

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.projection.MediaProjectionManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.ScreenShare
import androidx.compose.material.icons.rounded.StopScreenShare
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.common.ConnectionState
import com.example.features.chat.NovaViewModel
import com.example.ui.theme.MidnightCharcoal
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarOrange
import com.example.ui.theme.SurfaceDark1
import com.example.ui.theme.SurfaceDark2
import com.example.ui.theme.VoidObsidian
import java.util.concurrent.Executors

@Composable
fun LiveConversationScreen(
    viewModel: NovaViewModel,
    onMinimize: () -> Unit,
    onEnd: () -> Unit,
) {
    BackHandler { onMinimize() }

    val context = LocalContext.current
    val liveState by viewModel.liveState.collectAsStateWithLifecycle()
    val amplitude by viewModel.audioEngine.amplitude.collectAsStateWithLifecycle()
    val isMuted by viewModel.audioEngine.isMuted.collectAsStateWithLifecycle()
    val isSpeakerOn by viewModel.audioEngine.isSpeakerOn.collectAsStateWithLifecycle()
    val isCameraOn by viewModel.isCameraPreviewEnabled.collectAsStateWithLifecycle()
    val useFrontCamera by viewModel.cameraEngine.useFrontCamera.collectAsStateWithLifecycle()
    val isScreenSharing by viewModel.screenEngine.isSharing.collectAsStateWithLifecycle()
    val isCaptionsOn by viewModel.isCaptionsEnabled.collectAsStateWithLifecycle()

    val audioPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* audio engine will retry when unmuted / started */ }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.toggleLiveCamera()
    }

    val screenShareLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            viewModel.startScreenShare(result.resultCode, result.data!!)
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(VoidObsidian, MidnightCharcoal, VoidObsidian)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onMinimize,
                modifier = Modifier.testTag("live_minimize_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Minimize,
                    contentDescription = "Minimize live session",
                    tint = Color.White
                )
            }

            // Status pill matching Screen 1 "Gemini Live 1 · Ready"
            val statusColor = when (liveState.connectionState) {
                ConnectionState.LISTENING -> SolarOrange
                ConnectionState.SPEAKING -> SolarEmerald
                ConnectionState.PROCESSING, ConnectionState.EXECUTING_TOOL -> SolarOrange
                ConnectionState.ERROR -> Color(0xFFEF4444)
                else -> SolarOrange
            }
            Surface(
                color = SurfaceDark1.copy(alpha = 0.9f),
                shape = CircleShape,
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = liveState.activeToolName?.let { "Running $it…" }
                            ?: "Gemini Live 1 · ${liveState.connectionState.label}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }

            IconButton(
                onClick = onEnd,
                modifier = Modifier.testTag("live_end_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "End live session",
                    tint = Color.White
                )
            }
        }

        // CameraX live vision PiP when active
        AnimatedVisibility(
            visible = isCameraOn,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 64.dp, end = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 124.dp, height = 166.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, SolarOrange.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
            ) {
                LiveCameraPreview(
                    useFront = useFrontCamera,
                    onFrame = { bmp, rot -> viewModel.onLiveCameraFrame(bmp, rot) },
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { viewModel.cameraEngine.toggleCameraFacing() },
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cameraswitch,
                        contentDescription = "Switch camera",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Center animated glowing solar orb + captions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                onClick = { viewModel.liveSessionManager.interruptAssistant() },
                color = Color.Transparent,
                shape = CircleShape,
                modifier = Modifier.testTag("live_orb_interrupt")
            ) {
                NovaOrbCanvas(
                    state = liveState.connectionState,
                    amplitude = amplitude,
                    size = 250.dp
                )
            }

            Spacer(Modifier.height(14.dp))

            if (isScreenSharing) {
                Surface(
                    color = SolarEmerald.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.border(1.dp, SolarEmerald.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ScreenShare,
                            contentDescription = null,
                            tint = SolarEmerald,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Screen sharing active",
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarEmerald
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            if (isCaptionsOn) {
                if (liveState.inputCaption.isNotBlank()) {
                    Text(
                        text = liveState.inputCaption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                }
                val outText = liveState.outputCaption.ifBlank {
                    liveState.errorMessage ?: "Tap the orb anytime to interrupt"
                }
                Text(
                    text = outText,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (liveState.errorMessage != null) Color(0xFFEF4444) else Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Bottom control dock matching Screen 1 (Captions, Mute, Look)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Secondary quick controls row (Speaker & Screen share)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                IconButton(
                    onClick = { viewModel.audioEngine.setSpeakerEnabled(!isSpeakerOn) },
                    modifier = Modifier.testTag("live_speaker_button")
                ) {
                    Icon(
                        imageVector = if (isSpeakerOn) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = "Toggle speaker",
                        tint = if (isSpeakerOn) SolarOrange else Color(0xFF94A3B8),
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = {
                        if (isScreenSharing) {
                            viewModel.stopScreenShare()
                        } else {
                            val mgr = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                            screenShareLauncher.launch(mgr.createScreenCaptureIntent())
                        }
                    },
                    modifier = Modifier.testTag("live_screen_share_button")
                ) {
                    Icon(
                        imageVector = if (isScreenSharing) Icons.Rounded.StopScreenShare else Icons.Rounded.ScreenShare,
                        contentDescription = "Toggle screen share",
                        tint = if (isScreenSharing) SolarEmerald else Color(0xFF94A3B8),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Primary 3-icon dock matching Screen 1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Dock item 1: Captions
                DockItem(
                    icon = Icons.Rounded.ClosedCaption,
                    label = "Captions",
                    isActive = isCaptionsOn,
                    activeColor = SolarOrange,
                    testTag = "live_captions_toggle",
                    onClick = { viewModel.toggleLiveCaptions() }
                )

                // Dock item 2: Mute
                DockItem(
                    icon = if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    label = "Mute",
                    isActive = isMuted,
                    activeColor = Color(0xFFEF4444),
                    inactiveColor = Color(0xFF94A3B8),
                    testTag = "live_mic_button",
                    onClick = { viewModel.audioEngine.setMuted(!isMuted) }
                )

                // Dock item 3: Look
                DockItem(
                    icon = Icons.Rounded.Visibility,
                    label = "Look",
                    isActive = isCameraOn,
                    activeColor = SolarOrange,
                    testTag = "live_camera_button",
                    onClick = {
                        val hasCam = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasCam) viewModel.toggleLiveCamera()
                        else cameraPermLauncher.launch(Manifest.permission.CAMERA)
                    }
                )
            }
        }
    }
}

@Composable
private fun DockItem(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color = SolarOrange,
    inactiveColor: Color = Color(0xFF94A3B8),
    testTag: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isActive) activeColor.copy(alpha = 0.18f) else SurfaceDark1,
            modifier = Modifier
                .size(52.dp)
                .border(
                    width = 1.dp,
                    color = if (isActive) activeColor.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isActive) activeColor else inactiveColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isActive) activeColor else inactiveColor
        )
    }
}

@Composable
private fun LiveCameraPreview(
    useFront: Boolean,
    onFrame: (Bitmap, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        },
        update = { previewView ->
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({
                val provider = future.get()
                val preview = Preview.Builder().build().apply {
                    surfaceProvider = previewView.surfaceProvider
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .build()
                val exec = Executors.newSingleThreadExecutor()
                analysis.setAnalyzer(exec) { proxy ->
                    runCatching {
                        val bmp = proxy.toBitmap()
                        onFrame(bmp, proxy.imageInfo.rotationDegrees)
                    }
                    proxy.close()
                }
                val selector = if (useFront) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                runCatching {
                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                }
            }, ContextCompat.getMainExecutor(context))
        },
        modifier = modifier
    )
}
