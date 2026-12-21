package com.example.features.shell

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.features.chat.ChatScreen
import com.example.features.chat.NovaViewModel
import com.example.features.history.HistoryScreen
import com.example.features.live.LiveConversationScreen
import com.example.features.settings.SettingsScreen
import com.example.features.tools.ToolsMemoryScreen

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    CHAT("Chat", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    HISTORY("History", Icons.Rounded.Forum, Icons.Outlined.Forum),
    TOOLS("Tools", Icons.Rounded.Build, Icons.Outlined.Build),
    SETTINGS("Settings", Icons.Rounded.Settings, Icons.Outlined.Settings),
}

@Composable
fun NovaAppShell(
    viewModel: NovaViewModel,
    onSignOut: () -> Unit,
) {
    var currentTab by remember { mutableStateOf(AppTab.CHAT) }
    val isLiveOpen by viewModel.isLiveScreenOpen.collectAsStateWithLifecycle()

    if (currentTab != AppTab.CHAT && !isLiveOpen) {
        BackHandler { currentTab = AppTab.CHAT }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail {
                    AppTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    if (currentTab == tab) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
                VerticalDivider()

                when (currentTab) {
                    AppTab.CHAT -> {
                        // Canonical List-Detail on Expanded tablets/foldables
                        Box(modifier = Modifier.width(300.dp)) {
                            HistoryScreen(
                                viewModel = viewModel,
                                onConversationSelected = { id ->
                                    viewModel.selectConversation(id)
                                },
                                onNewChat = { viewModel.startNewConversation() }
                            )
                        }
                        VerticalDivider()
                        Box(modifier = Modifier.weight(1f)) {
                            ChatScreen(
                                viewModel = viewModel,
                                onOpenHistory = {},
                                onOpenLive = { viewModel.openLiveConversation() },
                                showMenuButton = false
                            )
                        }
                    }
                    AppTab.HISTORY -> HistoryScreen(
                        viewModel = viewModel,
                        onConversationSelected = { id ->
                            viewModel.selectConversation(id)
                            currentTab = AppTab.CHAT
                        },
                        onNewChat = {
                            viewModel.startNewConversation()
                            currentTab = AppTab.CHAT
                        }
                    )
                    AppTab.TOOLS -> ToolsMemoryScreen(viewModel)
                    AppTab.SETTINGS -> SettingsScreen(viewModel, onSignOut)
                }
            }
        } else {
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        if (currentTab == tab) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(bottom = innerPadding.calculateBottomPadding())) {
                    when (currentTab) {
                        AppTab.CHAT -> ChatScreen(
                            viewModel = viewModel,
                            onOpenHistory = { currentTab = AppTab.HISTORY },
                            onOpenLive = { viewModel.openLiveConversation() },
                            showMenuButton = true
                        )
                        AppTab.HISTORY -> HistoryScreen(
                            viewModel = viewModel,
                            onConversationSelected = { id ->
                                viewModel.selectConversation(id)
                                currentTab = AppTab.CHAT
                            },
                            onNewChat = {
                                viewModel.startNewConversation()
                                currentTab = AppTab.CHAT
                            }
                        )
                        AppTab.TOOLS -> ToolsMemoryScreen(viewModel)
                        AppTab.SETTINGS -> SettingsScreen(viewModel, onSignOut)
                    }
                }
            }
        }

        // Fullscreen animated Live Voice modal overlay
        AnimatedVisibility(
            visible = isLiveOpen,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            LiveConversationScreen(
                viewModel = viewModel,
                onMinimize = { viewModel.minimizeLiveConversation() },
                onEnd = { viewModel.endLiveConversation() }
            )
        }
    }
}
