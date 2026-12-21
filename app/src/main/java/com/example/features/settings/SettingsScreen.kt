package com.example.features.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.common.SUPPORTED_CHAT_MODELS
import com.example.core.common.SUPPORTED_VOICES
import com.example.core.diagnostics.DiagnosticsManager
import com.example.features.chat.NovaViewModel
import com.example.ui.theme.SolarOrange
import com.example.ui.theme.SurfaceDark1
import com.example.ui.theme.SurfaceDark2
import com.example.ui.theme.VoidObsidian

@Composable
fun SettingsScreen(
    viewModel: NovaViewModel,
    onSignOut: () -> Unit,
    onBack: () -> Unit = {},
    onOpenMobileControl: () -> Unit = {},
    onOpenProviders: () -> Unit = {},
    onOpenActivityConsole: () -> Unit = {},
    onOpenConnectors: () -> Unit = {},
    onOpenSkills: () -> Unit = {},
) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val local by viewModel.localSettings.collectAsStateWithLifecycle()
    val diagnostics by DiagnosticsManager.snapshot.collectAsStateWithLifecycle()

    var showVoiceDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showModelDialog by remember { mutableStateOf(false) }
    var showThinkingDialog by remember { mutableStateOf(false) }
    var showSafetyDialog by remember { mutableStateOf(false) }
    var showSysInstructionDialog by remember { mutableStateOf(false) }

    var selectedLanguage by remember { mutableStateOf("English + Filipino") }
    var selectedThinking by remember { mutableStateOf("Low") }

    var sysInstructionDraft by remember { mutableStateOf("") }
    LaunchedEffect(profile?.systemInstruction) {
        if (sysInstructionDraft.isBlank() && !profile?.systemInstruction.isNullOrBlank()) {
            sysInstructionDraft = profile?.systemInstruction.orEmpty()
        }
    }

    val currentVoiceName = SUPPORTED_VOICES.firstOrNull { it.id == (profile?.preferredVoice ?: "Bodi") }?.displayName
        ?: profile?.preferredVoice ?: "Fola"

    val currentModelLabel = SUPPORTED_CHAT_MODELS.firstOrNull { it.id == (profile?.preferredModel ?: "gemini-4-live") }?.label
        ?: "Gemini Live 1"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .statusBarsPadding()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 32.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Header: matching Screen 3 with back arrow and Settings title
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = profile?.email ?: profile?.displayName ?: "Google Workspace Account",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // SECTION: VOICE & LANGUAGE
            item {
                SettingsSectionHeader("VOICE & LANGUAGE")
                SettingsGroupCard {
                    SettingsRowItem(
                        icon = Icons.Rounded.Mic,
                        title = "Voice",
                        trailingText = currentVoiceName,
                        testTag = "settings_voice_row",
                        onClick = { showVoiceDialog = true }
                    )
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.Language,
                        title = "Language",
                        trailingText = selectedLanguage,
                        testTag = "settings_language_row",
                        onClick = { showLanguageDialog = true }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.ClosedCaption,
                        title = "Captions",
                        checked = profile?.liveCaptionsEnabled ?: true,
                        testTag = "settings_captions_toggle",
                        onCheckedChange = { viewModel.updateLiveCaptionsPref(it) }
                    )
                }
            }

            // SECTION: BRAIN
            item {
                SettingsSectionHeader("BRAIN")
                SettingsGroupCard {
                    SettingsRowItem(
                        icon = Icons.Rounded.Psychology,
                        title = "Model",
                        trailingText = currentModelLabel,
                        testTag = "settings_model_row",
                        onClick = { showModelDialog = true }
                    )
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.Lightbulb,
                        title = "Thinking",
                        trailingText = selectedThinking,
                        testTag = "settings_thinking_row",
                        onClick = { showThinkingDialog = true }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Search,
                        title = "Google Search Grounding",
                        checked = profile?.groundingEnabled ?: true,
                        testTag = "settings_grounding_toggle",
                        onCheckedChange = { viewModel.updateGroundingEnabled(it) }
                    )
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.EditNote,
                        title = "System Instruction",
                        trailingText = if (sysInstructionDraft.isBlank()) "Default" else "Custom",
                        testTag = "settings_instruction_row",
                        onClick = { showSysInstructionDialog = true }
                    )
                }
            }

            // SECTION: PHONE CONTROL
            item {
                SettingsSectionHeader("PHONE CONTROL")
                SettingsGroupCard {
                    SettingsRowItemWithStatusDot(
                        icon = Icons.Rounded.Smartphone,
                        title = "Screen reading",
                        statusText = "On",
                        dotColor = SolarOrange,
                        testTag = "settings_screen_reading_row",
                        onClick = onOpenMobileControl
                    )
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.Visibility,
                        title = "Look at screen",
                        trailingText = "On demand",
                        testTag = "settings_look_screen_row",
                        onClick = onOpenMobileControl
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.RadioButtonChecked,
                        title = "Floating orb",
                        checked = local.floatingOrbEnabled,
                        testTag = "settings_floating_orb_toggle",
                        onCheckedChange = { enable ->
                            if (enable && !Settings.canDrawOverlays(context)) {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            } else {
                                viewModel.setFloatingOrb(enable)
                            }
                        }
                    )
                }
            }

            // SECTION: SAFETY
            item {
                SettingsSectionHeader("SAFETY")
                SettingsGroupCard {
                    SettingsRowItem(
                        icon = Icons.Rounded.Security,
                        title = "Ask before send, pay, delete",
                        trailingText = "Always",
                        leadingTrailingIcon = Icons.Rounded.Lock,
                        testTag = "settings_safety_row",
                        onClick = { showSafetyDialog = true }
                    )
                }
            }

            // SECTION: EXTEND MAX
            item {
                SettingsSectionHeader("EXTEND MAX")
                SettingsGroupCard {
                    SettingsRowItem(
                        icon = Icons.Rounded.Hub,
                        title = "Connectors",
                        trailingText = "3 connected",
                        testTag = "settings_connectors_row",
                        onClick = onOpenConnectors
                    )
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Skills",
                        trailingText = "5 skills",
                        testTag = "settings_skills_row",
                        onClick = onOpenSkills
                    )
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.Psychology,
                        title = "AI Workers & Providers",
                        trailingText = "7 workers",
                        testTag = "settings_providers_row",
                        onClick = onOpenProviders
                    )
                    SettingsDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.Terminal,
                        title = "Activity & Dev Console",
                        trailingText = "Live logs",
                        testTag = "settings_dev_console_row",
                        onClick = onOpenActivityConsole
                    )
                }
            }

            // Diagnostics and Sign Out
            item {
                Spacer(Modifier.height(18.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val report = DiagnosticsManager.exportReport()
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, report)
                            }
                            context.startActivity(Intent.createChooser(intent, "Export Diagnostic Report"))
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("export_diagnostics_button")
                    ) {
                        Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Export Diagnostic Report")
                    }

                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF87171)),
                        modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sign out")
                    }
                }
            }
        }
    }

    // Voice Selection Dialog
    if (showVoiceDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceDialog = false },
            containerColor = SurfaceDark2,
            title = { Text("Select Live Voice", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SUPPORTED_VOICES.forEach { v ->
                        Surface(
                            onClick = {
                                viewModel.updatePreferredVoice(v.id)
                                showVoiceDialog = false
                            },
                            color = if (v.id == (profile?.preferredVoice ?: "Bodi")) SolarOrange.copy(alpha = 0.2f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(v.displayName, color = Color.White, fontWeight = FontWeight.Medium)
                                if (v.id == (profile?.preferredVoice ?: "Bodi")) {
                                    Text("Active", color = SolarOrange, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVoiceDialog = false }) { Text("Close", color = SolarOrange) }
            }
        )
    }

    // Language Selection Dialog
    if (showLanguageDialog) {
        val languages = listOf("English + Filipino", "English Only", "Filipino (Tagalog)", "Spanish", "Japanese")
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = SurfaceDark2,
            title = { Text("Language & Accent", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    languages.forEach { lang ->
                        Surface(
                            onClick = {
                                selectedLanguage = lang
                                showLanguageDialog = false
                            },
                            color = if (lang == selectedLanguage) SolarOrange.copy(alpha = 0.2f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(lang, color = Color.White, fontWeight = FontWeight.Medium)
                                if (lang == selectedLanguage) {
                                    Text("Active", color = SolarOrange, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Close", color = SolarOrange) }
            }
        )
    }

    // Model Selection Dialog
    if (showModelDialog) {
        AlertDialog(
            onDismissRequest = { showModelDialog = false },
            containerColor = SurfaceDark2,
            title = { Text("AI Model", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SUPPORTED_CHAT_MODELS.forEach { m ->
                        Surface(
                            onClick = {
                                viewModel.updatePreferredModel(m.id)
                                showModelDialog = false
                            },
                            color = if (m.id == (profile?.preferredModel ?: "gemini-4-live")) SolarOrange.copy(alpha = 0.2f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(m.label, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(m.id, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showModelDialog = false }) { Text("Close", color = SolarOrange) }
            }
        )
    }

    // Thinking Dialog
    if (showThinkingDialog) {
        val levels = listOf("Minimal", "Low", "Medium", "High")
        AlertDialog(
            onDismissRequest = { showThinkingDialog = false },
            containerColor = SurfaceDark2,
            title = { Text("Reasoning & Thinking Budget", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    levels.forEach { lvl ->
                        Surface(
                            onClick = {
                                selectedThinking = lvl
                                showThinkingDialog = false
                            },
                            color = if (lvl == selectedThinking) SolarOrange.copy(alpha = 0.2f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(lvl, color = Color.White, fontWeight = FontWeight.Medium)
                                if (lvl == selectedThinking) Text("Selected", color = SolarOrange, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThinkingDialog = false }) { Text("Close", color = SolarOrange) }
            }
        )
    }

    // Safety Dialog
    if (showSafetyDialog) {
        AlertDialog(
            onDismissRequest = { showSafetyDialog = false },
            containerColor = SurfaceDark2,
            title = { Text("Consequential Action Safeguards", color = Color.White) },
            text = {
                Text(
                    "Max always pauses and displays the 'NEEDS YOUR OK' confirmation prompt before executing consequential actions, including sending emails/messages, initiating payments, deleting data, or modifying device security.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = { showSafetyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = SolarOrange)
                ) {
                    Text("Understood", color = Color.White)
                }
            }
        )
    }

    // System Instruction Dialog
    if (showSysInstructionDialog) {
        AlertDialog(
            onDismissRequest = { showSysInstructionDialog = false },
            containerColor = SurfaceDark2,
            title = { Text("System Instruction", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Provide guidelines or behavioral context for Max.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = sysInstructionDraft,
                        onValueChange = { sysInstructionDraft = it },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateSystemInstruction(sysInstructionDraft)
                        showSysInstructionDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SolarOrange)
                ) {
                    Text("Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSysInstructionDialog = false }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Surface(
        color = SurfaceDark1,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = Color.White.copy(alpha = 0.05f),
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    trailingText: String,
    testTag: String,
    leadingTrailingIcon: ImageVector? = null,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, color = Color.White, modifier = Modifier.weight(1f))
            if (leadingTrailingIcon != null) {
                Icon(leadingTrailingIcon, contentDescription = null, tint = SolarOrange, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(trailingText, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SettingsRowItemWithStatusDot(
    icon: ImageVector,
    title: String,
    statusText: String,
    dotColor: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, color = Color.White, modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(6.dp))
            Text(statusText, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = Color.White, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SolarOrange,
                uncheckedThumbColor = Color(0xFF94A3B8),
                uncheckedTrackColor = Color(0xFF22232F)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
