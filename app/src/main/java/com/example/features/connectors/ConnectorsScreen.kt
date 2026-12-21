package com.example.features.connectors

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarOrange
import com.example.ui.theme.SurfaceDark1
import com.example.ui.theme.SurfaceDark2
import com.example.ui.theme.VoidObsidian

data class ConnectorItem(
    val id: String,
    val name: String,
    val description: String,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    var isConnected: Boolean,
    val isGoogleWorkspace: Boolean = false,
)

@Composable
fun ConnectorsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddMcpDialog by remember { mutableStateOf(false) }
    var mcpServerUrl by remember { mutableStateOf("") }
    var mcpServerName by remember { mutableStateOf("") }

    val connectedList = remember {
        mutableStateListOf(
            ConnectorItem(
                id = "gmail",
                name = "Gmail",
                description = "Connected",
                icon = Icons.Rounded.Mail,
                iconBg = Color(0xFFEA4335).copy(alpha = 0.2f),
                iconTint = Color(0xFFEA4335),
                isConnected = true,
                isGoogleWorkspace = true
            ),
            ConnectorItem(
                id = "calendar",
                name = "Google Calendar",
                description = "Connected",
                icon = Icons.Rounded.CalendarMonth,
                iconBg = Color(0xFF4285F4).copy(alpha = 0.2f),
                iconTint = Color(0xFF4285F4),
                isConnected = true,
                isGoogleWorkspace = true
            ),
            ConnectorItem(
                id = "drive",
                name = "Google Drive",
                description = "Connected",
                icon = Icons.Rounded.Cloud,
                iconBg = Color(0xFF34A853).copy(alpha = 0.2f),
                iconTint = Color(0xFF34A853),
                isConnected = true,
                isGoogleWorkspace = true
            )
        )
    }

    val availableList = remember {
        mutableStateListOf(
            ConnectorItem(
                id = "notion",
                name = "Notion",
                description = "Workspace pages & databases",
                icon = Icons.Rounded.Terminal,
                iconBg = Color(0xFF222222),
                iconTint = Color.White,
                isConnected = false
            ),
            ConnectorItem(
                id = "spotify",
                name = "Spotify",
                description = "Playlists & playback control",
                icon = Icons.Rounded.MusicNote,
                iconBg = Color(0xFF1DB954).copy(alpha = 0.2f),
                iconTint = Color(0xFF1DB954),
                isConnected = false
            ),
            ConnectorItem(
                id = "home_assistant",
                name = "Home Assistant",
                description = "Smart home lights & switches",
                icon = Icons.Rounded.Home,
                iconBg = Color(0xFF03A9F4).copy(alpha = 0.2f),
                iconTint = Color(0xFF03A9F4),
                isConnected = false
            ),
            ConnectorItem(
                id = "github",
                name = "GitHub",
                description = "Repositories & notifications",
                icon = Icons.Rounded.Terminal,
                iconBg = Color(0xFF24292E),
                iconTint = Color(0xFFF0F6FC),
                isConnected = false
            )
        )
    }

    val filteredConnected = connectedList.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.description.contains(searchQuery, ignoreCase = true)
    }

    val filteredAvailable = availableList.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.description.contains(searchQuery, ignoreCase = true)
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
                        modifier = Modifier.testTag("connectors_back_button")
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
                            text = "Connectors",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Let Max use your accounts directly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "Search connectors...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceDark1,
                        unfocusedContainerColor = SurfaceDark1,
                        focusedBorderColor = SolarOrange.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("search_connectors_input")
                )
            }

            // Section: CONNECTED · N
            if (filteredConnected.isNotEmpty()) {
                item {
                    Text(
                        text = "CONNECTED · ${filteredConnected.size}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp)
                    )
                }

                items(filteredConnected, key = { it.id }) { item ->
                    ConnectedConnectorCard(
                        connector = item,
                        onDisconnect = {
                            connectedList.remove(item)
                            availableList.add(item.copy(isConnected = false))
                        }
                    )
                }
            }

            // Section: AVAILABLE
            if (filteredAvailable.isNotEmpty()) {
                item {
                    Text(
                        text = "AVAILABLE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 8.dp)
                    )
                }

                items(filteredAvailable, key = { it.id }) { item ->
                    AvailableConnectorCard(
                        connector = item,
                        onConnect = {
                            availableList.remove(item)
                            connectedList.add(item.copy(isConnected = true, description = "Connected"))
                        }
                    )
                }
            }

            // Add MCP server button
            item {
                Spacer(Modifier.height(20.dp))
                Surface(
                    onClick = { showAddMcpDialog = true },
                    color = SurfaceDark1,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                        .testTag("add_mcp_server_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp, horizontal = 18.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Add an MCP server",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    if (showAddMcpDialog) {
        AlertDialog(
            onDismissRequest = { showAddMcpDialog = false },
            containerColor = SurfaceDark2,
            title = {
                Text(
                    "Add Model Context Protocol (MCP) Server",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Connect external tools, databases, or local services via standardized MCP endpoints.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = mcpServerName,
                        onValueChange = { mcpServerName = it },
                        label = { Text("Server Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = mcpServerUrl,
                        onValueChange = { mcpServerUrl = it },
                        label = { Text("Server URL or Command") },
                        placeholder = { Text("https://mcp.local:8080/sse") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mcpServerName.isNotBlank()) {
                            connectedList.add(
                                ConnectorItem(
                                    id = "mcp_${System.currentTimeMillis()}",
                                    name = mcpServerName,
                                    description = mcpServerUrl.ifBlank { "Custom MCP Server" },
                                    icon = Icons.Rounded.Terminal,
                                    iconBg = SolarOrange.copy(alpha = 0.2f),
                                    iconTint = SolarOrange,
                                    isConnected = true
                                )
                            )
                        }
                        showAddMcpDialog = false
                        mcpServerName = ""
                        mcpServerUrl = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SolarOrange)
                ) {
                    Text("Add Server", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMcpDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun ConnectedConnectorCard(
    connector: ConnectorItem,
    onDisconnect: () -> Unit,
) {
    Surface(
        color = SurfaceDark1,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(connector.iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = connector.icon,
                    contentDescription = null,
                    tint = connector.iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = connector.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = connector.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Glowing status dot on right matching screenshot
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(SolarOrange)
            )
        }
    }
}

@Composable
private fun AvailableConnectorCard(
    connector: ConnectorItem,
    onConnect: () -> Unit,
) {
    Surface(
        color = SurfaceDark1,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(connector.iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = connector.icon,
                    contentDescription = null,
                    tint = connector.iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = connector.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = connector.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            OutlinedButton(
                onClick = onConnect,
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                modifier = Modifier.testTag("connect_${connector.id}_button")
            ) {
                Text(
                    text = "Connect",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
