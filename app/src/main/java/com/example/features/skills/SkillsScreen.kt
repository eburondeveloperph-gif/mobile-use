package com.example.features.skills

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SolarOrange
import com.example.ui.theme.SurfaceDark1
import com.example.ui.theme.SurfaceDark2
import com.example.ui.theme.VoidObsidian

data class RoutineSkill(
    val id: String,
    val name: String,
    val triggerPhrase: String,
    val flowSteps: String,
    val note: String? = null,
    val requiresApproval: Boolean = false,
    var isEnabled: Boolean = true,
)

@Composable
fun SkillsScreen(
    onBack: () -> Unit,
    onStartRecordingFlow: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showDescribeDialog by remember { mutableStateOf(false) }
    var skillNameInput by remember { mutableStateOf("") }
    var skillTriggerInput by remember { mutableStateOf("") }
    var skillStepsInput by remember { mutableStateOf("") }

    val skillsList = remember {
        mutableStateListOf(
            RoutineSkill(
                id = "pauwi_na_ako",
                name = "Pauwi na ako",
                triggerPhrase = "\"pauwi na ako\"",
                flowSteps = "WhatsApp → Kim → Send",
                note = "4 steps · asks before sending",
                requiresApproval = true,
                isEnabled = true
            ),
            RoutineSkill(
                id = "morning_brief",
                name = "Morning brief",
                triggerPhrase = "\"good morning, Max\"",
                flowSteps = "Calendar → Gmail → Read aloud",
                note = "3 steps · daily agenda",
                requiresApproval = false,
                isEnabled = true
            ),
            RoutineSkill(
                id = "focus_mode",
                name = "Focus mode",
                triggerPhrase = "\"focus mode\"",
                flowSteps = "Do Not Disturb → Brightness 40%",
                note = "2 steps · device settings",
                requiresApproval = false,
                isEnabled = true
            ),
            RoutineSkill(
                id = "lofi_break",
                name = "Lofi break",
                triggerPhrase = "\"lofi break\"",
                flowSteps = "YouTube → Timer 15 min",
                note = "2 steps · relaxation music",
                requiresApproval = false,
                isEnabled = true
            ),
            RoutineSkill(
                id = "pay_electric_bill",
                name = "Pay electric bill",
                triggerPhrase = "\"pay electric bill\"",
                flowSteps = "Meralco app → Amount due → GCash",
                note = "Financial transaction",
                requiresApproval = true,
                isEnabled = false
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .statusBarsPadding()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 32.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("skills_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Settings",
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Skills",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Routines Max runs on one phrase.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Banner: Teach a new skill
            item {
                Surface(
                    color = SurfaceDark1,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .border(1.dp, SolarOrange.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Teach a new skill",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = onStartRecordingFlow,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SolarOrange,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("teach_show_me_once_button")
                            ) {
                                Text(
                                    text = "Show me once",
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            OutlinedButton(
                                onClick = { showDescribeDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("teach_describe_it_button")
                            ) {
                                Text(
                                    text = "Describe it",
                                    fontWeight = FontWeight.Medium,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            // Routine skills list
            items(skillsList, key = { it.id }) { skill ->
                SkillCard(
                    skill = skill,
                    onToggle = { isChecked ->
                        val index = skillsList.indexOf(skill)
                        if (index != -1) {
                            skillsList[index] = skill.copy(isEnabled = isChecked)
                        }
                    }
                )
            }
        }
    }

    if (showDescribeDialog) {
        AlertDialog(
            onDismissRequest = { showDescribeDialog = false },
            containerColor = SurfaceDark2,
            title = {
                Text(
                    "Describe a Skill",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Describe what phrase triggers the skill and what apps or actions Max should take.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = skillNameInput,
                        onValueChange = { skillNameInput = it },
                        label = { Text("Skill Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = skillTriggerInput,
                        onValueChange = { skillTriggerInput = it },
                        label = { Text("Trigger phrase (e.g., 'night routine')") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = skillStepsInput,
                        onValueChange = { skillStepsInput = it },
                        label = { Text("Actions / Steps") },
                        placeholder = { Text("Turn off lights, set alarm for 7am, lock front door") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (skillNameInput.isNotBlank()) {
                            skillsList.add(
                                RoutineSkill(
                                    id = "custom_${System.currentTimeMillis()}",
                                    name = skillNameInput,
                                    triggerPhrase = "\"${skillTriggerInput.ifBlank { skillNameInput }}\"",
                                    flowSteps = skillStepsInput.ifBlank { "Custom Action" },
                                    note = "Custom skill",
                                    isEnabled = true
                                )
                            )
                        }
                        showDescribeDialog = false
                        skillNameInput = ""
                        skillTriggerInput = ""
                        skillStepsInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SolarOrange)
                ) {
                    Text("Save Skill", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDescribeDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun SkillCard(
    skill: RoutineSkill,
    onToggle: (Boolean) -> Unit,
) {
    Surface(
        color = SurfaceDark1,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = skill.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )

                    if (skill.requiresApproval) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = SolarOrange.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.border(1.dp, SolarOrange.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = SolarOrange,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "needs Approve tap",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolarOrange,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                Text(
                    text = skill.triggerPhrase,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = skill.flowSteps,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )

                skill.note?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Switch(
                checked = skill.isEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SolarOrange,
                    uncheckedThumbColor = Color(0xFF94A3B8),
                    uncheckedTrackColor = Color(0xFF22232F)
                ),
                modifier = Modifier.testTag("skill_toggle_${skill.id}")
            )
        }
    }
}
