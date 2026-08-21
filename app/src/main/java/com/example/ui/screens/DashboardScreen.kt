package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VpnConfig
import com.example.model.VpnMetrics
import com.example.model.VpnServer
import com.example.model.VpnState
import com.example.ui.components.GlassCard
import com.example.ui.components.RealtimeStatusBadge
import com.example.ui.components.TrafficGraph
import com.example.ui.components.VpnPowerButton
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.SleekCardBorder
import com.example.ui.theme.SleekCardSurface
import com.example.ui.theme.SleekEmerald
import com.example.ui.theme.SleekEmeraldLight
import com.example.ui.theme.SleekGlassBorder
import com.example.ui.theme.SleekGlassCard
import com.example.ui.theme.SleekIndigo
import com.example.ui.theme.SleekIndigoLight
import com.example.ui.theme.SleekPillBg
import com.example.ui.theme.SleekPillBorder

@Composable
fun DashboardScreen(
    vpnState: VpnState,
    metrics: VpnMetrics,
    selectedServer: VpnServer,
    currentPublicIp: String,
    originalPhysicalIp: String,
    vpnConfig: VpnConfig,
    downloadHistory: List<Long>,
    uploadHistory: List<Long>,
    onToggleVpn: () -> Unit,
    onNavigateToServers: () -> Unit,
    onNavigateToSpeedTest: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onSelectFastest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Header: Brand Icon + Title + Settings Quick Action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Sleek Gradient Squircle Logo
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(SleekIndigo, SleekEmerald)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "App Logo",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "SuperVPN",
                        color = Slate100,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = "Secure Mesh • v2.4",
                        color = Slate500,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Quick Settings Shortcut Button (rounded-full bg-slate-800/50 border border-slate-700/50)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0x801E293B))
                    .border(1.dp, Color(0x80334155), CircleShape)
                    .clickable(onClick = onNavigateToSettings)
                    .testTag("settings_shortcut_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Settings",
                    tint = Slate400,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Connection State Pill & Time Info
        val connectionPillBg = when (vpnState) {
            VpnState.CONNECTED -> SleekPillBg
            VpnState.CONNECTING, VpnState.PAUSED -> Color(0x1AF59E0B)
            VpnState.DISCONNECTED -> Color(0x1A64748B)
        }
        val connectionPillBorder = when (vpnState) {
            VpnState.CONNECTED -> SleekPillBorder
            VpnState.CONNECTING, VpnState.PAUSED -> Color(0x33F59E0B)
            VpnState.DISCONNECTED -> Color(0x3364748B)
        }
        val connectionPillText = when (vpnState) {
            VpnState.CONNECTED -> SleekEmeraldLight
            VpnState.CONNECTING, VpnState.PAUSED -> AmberWarning
            VpnState.DISCONNECTED -> Slate400
        }
        val connectionLabel = when (vpnState) {
            VpnState.CONNECTED -> "SECURE CONNECTION"
            VpnState.CONNECTING -> "ESTABLISHING TUNNEL"
            VpnState.PAUSED -> "PROTECTION PAUSED"
            VpnState.DISCONNECTED -> "DISCONNECTED"
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(connectionPillBg)
                .border(1.dp, connectionPillBorder, RoundedCornerShape(50.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = connectionLabel,
                color = connectionPillText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (vpnState.isConnected) {
            Text(
                text = "Connected for ${metrics.formattedDuration}",
                color = Slate400,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        } else {
            Text(
                text = "Tap button to secure connection",
                color = Slate500,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hero VPN Power Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            VpnPowerButton(
                vpnState = vpnState,
                onToggle = onToggleVpn
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Live Session Stats Card (Sleek Interface 3-column stats)
        RealtimeStatusBadge(
            vpnState = vpnState,
            metrics = metrics,
            modifier = Modifier.padding(bottom = 14.dp)
        )

        // Current Server Selection Card (Sleek Interface: bg-slate-800/40 border border-slate-700/50 rounded-2xl p-4)
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("selected_server_card"),
            backgroundColor = SleekCardSurface,
            borderColor = SleekCardBorder,
            shape = RoundedCornerShape(18.dp),
            onClick = onNavigateToServers
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Flag squircle badge
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x660F172A))
                        .border(1.dp, Color(0x33334155), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = selectedServer.flagEmoji,
                        fontSize = 22.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CURRENT SERVER",
                        color = Slate500,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = "${selectedServer.country} • ${selectedServer.city}",
                        color = Slate100,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (selectedServer.pingMs < 40) SleekEmerald else SleekIndigoLight)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${selectedServer.pingMs} ms  •  ${selectedServer.loadPercentage}% load",
                            color = SleekEmeraldLight,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Chevron icon
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Change Server",
                    tint = Slate400,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Virtual IP & Geo-Location Shielding Status Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ip_shield_card"),
            backgroundColor = SleekCardSurface,
            borderColor = if (vpnState.isConnected) Color(0x3310B981) else SleekCardBorder,
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "IP Shield",
                            tint = if (vpnState.isConnected) SleekEmerald else AmberWarning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PUBLIC IP & GEO SHIELD",
                            color = Slate500,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (vpnState.isConnected) Color(0x1A10B981) else Color(0x1AF59E0B))
                            .border(
                                1.dp,
                                if (vpnState.isConnected) Color(0x3310B981) else Color(0x33F59E0B),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (vpnState.isConnected) "CLOAKED & PROTECTED" else "ISP EXPOSED",
                            color = if (vpnState.isConnected) SleekEmeraldLight else AmberWarning,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x400F172A))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (vpnState.isConnected) "Assigned Server IP" else "Visible Physical IP",
                            color = Slate500,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = currentPublicIp,
                            color = if (vpnState.isConnected) SleekEmeraldLight else Slate100,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Geo Location",
                            color = Slate500,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = if (vpnState.isConnected) "${selectedServer.flagEmoji} ${selectedServer.city}, ${selectedServer.country}" else "Local ISP (Unencrypted)",
                            color = Slate100,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (vpnState.isConnected) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tunnel: tun0 (10.8.0.2/24)",
                            color = Slate500,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Cipher: 256-bit ChaCha20",
                            color = SleekIndigoLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Live Traffic Graph (When Connected)
        if (vpnState.isConnected) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LIVE BANDWIDTH MONITOR",
                        color = Slate500,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(SleekIndigoLight))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "DL", color = SleekIndigoLight, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(SleekEmerald))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "UL", color = SleekEmerald, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                TrafficGraph(
                    downloadHistory = downloadHistory,
                    uploadHistory = uploadHistory
                )
            }
        }

        // Security & Telemetry Quick Cards Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Kill Switch status card
            GlassCard(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                backgroundColor = SleekCardSurface,
                borderColor = SleekCardBorder,
                onClick = onNavigateToSettings
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Kill Switch",
                        tint = if (vpnConfig.killSwitchEnabled) SleekEmerald else Slate500,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(text = "Kill Switch", color = Slate400, fontSize = 10.sp)
                        Text(
                            text = if (vpnConfig.killSwitchEnabled) "Active" else "Disabled",
                            color = if (vpnConfig.killSwitchEnabled) SleekEmeraldLight else Slate500,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // DNS status card
            GlassCard(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                backgroundColor = SleekCardSurface,
                borderColor = SleekCardBorder,
                onClick = onNavigateToSettings
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Dns,
                        contentDescription = "DNS",
                        tint = SleekIndigoLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(text = "DNS Shield", color = Slate400, fontSize = 10.sp)
                        Text(
                            text = vpnConfig.dnsProvider.primaryDns,
                            color = SleekIndigoLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Speed Test Quick Action
            GlassCard(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                backgroundColor = SleekCardSurface,
                borderColor = SleekCardBorder,
                onClick = onNavigateToSpeedTest
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = "Speed Test",
                        tint = SleekEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(text = "Speed Test", color = Slate400, fontSize = 10.sp)
                        Text(
                            text = "Check Ping",
                            color = SleekEmeraldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

