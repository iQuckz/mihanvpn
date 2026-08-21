package com.example.ui

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ServerCategory
import com.example.ui.screens.ConnectionLogsDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpeedTestScreen
import com.example.ui.screens.SplitTunnelingDialog
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonMint
import com.example.ui.theme.SlateDark950
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

enum class NavTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("VPN", Icons.Filled.Shield, Icons.Outlined.Shield),
    SERVERS("Locations", Icons.Filled.Public, Icons.Outlined.Public),
    SPEED("Speed", Icons.Filled.Speed, Icons.Outlined.Speed),
    SETTINGS("Settings", Icons.Filled.Tune, Icons.Outlined.Tune)
}

@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(NavTab.DASHBOARD) }

    var showSplitTunnelingDialog by remember { mutableStateOf(false) }
    var showLogsDialog by remember { mutableStateOf(false) }

    // Observe ViewModel states
    val vpnState by viewModel.vpnState.collectAsState()
    val metrics by viewModel.metrics.collectAsState()
    val selectedServer by viewModel.selectedServer.collectAsState()
    val currentPublicIp by viewModel.currentPublicIp.collectAsState()
    val originalPhysicalIp by viewModel.originalPhysicalIp.collectAsState()
    val filteredServers by viewModel.filteredServers.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val vpnConfig by viewModel.vpnConfig.collectAsState()
    val downloadHistory by viewModel.downloadHistory.collectAsState()
    val uploadHistory by viewModel.uploadHistory.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    val logs by viewModel.logs.collectAsState()

    // Speed test states
    val isSpeedTesting by viewModel.isSpeedTesting.collectAsState()
    val currentGaugeSpeed by viewModel.currentGaugeSpeed.collectAsState()
    val finalDownloadMbps by viewModel.finalDownloadMbps.collectAsState()
    val finalUploadMbps by viewModel.finalUploadMbps.collectAsState()
    val testedPingMs by viewModel.testedPingMs.collectAsState()
    val testedJitterMs by viewModel.testedJitterMs.collectAsState()

    // VPN Permission Launcher
    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.startVpnDirect(context)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark950),
        containerColor = SlateDark950,
        bottomBar = {
            GlassBottomNavigationBar(
                currentTab = currentTab,
                onTabSelected = { currentTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_transition"
            ) { tab ->
                when (tab) {
                    NavTab.DASHBOARD -> {
                        DashboardScreen(
                            vpnState = vpnState,
                            metrics = metrics,
                            selectedServer = selectedServer,
                            currentPublicIp = currentPublicIp,
                            originalPhysicalIp = originalPhysicalIp,
                            vpnConfig = vpnConfig,
                            downloadHistory = downloadHistory,
                            uploadHistory = uploadHistory,
                            onToggleVpn = {
                                viewModel.toggleVpn(context) {
                                    val vpnIntent = VpnService.prepare(context)
                                    if (vpnIntent != null) {
                                        vpnPermissionLauncher.launch(vpnIntent)
                                    }
                                }
                            },
                            onNavigateToServers = { currentTab = NavTab.SERVERS },
                            onNavigateToSpeedTest = { currentTab = NavTab.SPEED },
                            onNavigateToSettings = { currentTab = NavTab.SETTINGS },
                            onSelectFastest = {
                                viewModel.selectQuickFastest()
                                if (vpnState.isConnected) {
                                    viewModel.startVpnDirect(context)
                                }
                            }
                        )
                    }

                    NavTab.SERVERS -> {
                        ServersScreen(
                            servers = filteredServers,
                            selectedServer = selectedServer,
                            selectedCategory = selectedCategory,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            onSelectCategory = { viewModel.selectCategory(it) },
                            onSelectServer = { server ->
                                viewModel.selectServer(server)
                                if (vpnState.isConnected) {
                                    viewModel.startVpnDirect(context)
                                }
                                currentTab = NavTab.DASHBOARD
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onSelectFastest = {
                                viewModel.selectQuickFastest()
                                if (vpnState.isConnected) {
                                    viewModel.startVpnDirect(context)
                                }
                                currentTab = NavTab.DASHBOARD
                            }
                        )
                    }

                    NavTab.SPEED -> {
                        SpeedTestScreen(
                            currentSpeedMbps = currentGaugeSpeed,
                            downloadMbps = finalDownloadMbps,
                            uploadMbps = finalUploadMbps,
                            pingMs = testedPingMs,
                            jitterMs = testedJitterMs,
                            isTesting = isSpeedTesting,
                            selectedServer = selectedServer,
                            vpnState = vpnState,
                            onRunSpeedTest = { viewModel.runSpeedTest() }
                        )
                    }

                    NavTab.SETTINGS -> {
                        SettingsScreen(
                            vpnConfig = vpnConfig,
                            onProtocolChange = { viewModel.setProtocol(it) },
                            onDnsChange = { viewModel.setDnsProvider(it) },
                            onKillSwitchToggle = { viewModel.setKillSwitch(it) },
                            onSplitTunnelingToggle = { viewModel.setSplitTunneling(it) },
                            onAutoConnectToggle = { viewModel.setAutoConnectOnWifi(it) },
                            onBlockMalwareToggle = { viewModel.setBlockMalware(it) },
                            onOpenSplitTunneling = { showSplitTunnelingDialog = true },
                            onOpenLogs = { showLogsDialog = true }
                        )
                    }
                }
            }

            // Dialogs
            if (showSplitTunnelingDialog) {
                SplitTunnelingDialog(
                    installedApps = installedApps,
                    onToggleAppBypass = { viewModel.toggleAppBypass(it) },
                    onDismiss = { showSplitTunnelingDialog = false }
                )
            }

            if (showLogsDialog) {
                ConnectionLogsDialog(
                    logs = logs,
                    onClearLogs = { viewModel.clearLogs() },
                    onDismiss = { showLogsDialog = false }
                )
            }
        }
    }
}

@Composable
fun GlassBottomNavigationBar(
    currentTab: NavTab,
    onTabSelected: (NavTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xE60F172A)) // bg-slate-900/90
                .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(24.dp)) // border-white/10
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavTab.values().forEach { tab ->
                    val isSelected = tab == currentTab
                    val icon = if (isSelected) tab.selectedIcon else tab.unselectedIcon
                    val tint = if (isSelected) com.example.ui.theme.SleekEmeraldLight else com.example.ui.theme.Slate500

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) Color(0x2610B981) else Color.Transparent)
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.title,
                                tint = tint,
                                modifier = Modifier.size(20.dp)
                            )
                            if (isSelected) {
                                Text(
                                    text = "  ${tab.title}",
                                    color = com.example.ui.theme.SleekEmeraldLight,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
