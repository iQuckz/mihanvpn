package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DnsProvider
import com.example.model.VpnConfig
import com.example.model.VpnProtocol
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.SleekCardBorder
import com.example.ui.theme.SleekCardSurface
import com.example.ui.theme.SleekEmerald
import com.example.ui.theme.SleekEmeraldLight
import com.example.ui.theme.SleekIndigoLight

@Composable
fun SettingsScreen(
    vpnConfig: VpnConfig,
    onProtocolChange: (VpnProtocol) -> Unit,
    onDnsChange: (DnsProvider) -> Unit,
    onKillSwitchToggle: (Boolean) -> Unit,
    onSplitTunnelingToggle: (Boolean) -> Unit,
    onAutoConnectToggle: (Boolean) -> Unit,
    onBlockMalwareToggle: (Boolean) -> Unit,
    onOpenSplitTunneling: () -> Unit,
    onOpenLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Screen Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Security & Settings",
                    color = Slate100,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Protocols, leak protection & encryption rules",
                    color = Slate500,
                    fontSize = 11.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0x661E293B))
                    .border(1.dp, Color(0x66334155), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Settings",
                    tint = SleekIndigoLight,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // 1. VPN PROTOCOL SELECTION SECTION
        Text(
            text = "TUNNELING PROTOCOL",
            color = Slate500,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SleekCardSurface,
            borderColor = SleekCardBorder,
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                VpnProtocol.values().forEachIndexed { index, protocol ->
                    val isSelected = protocol == vpnConfig.selectedProtocol
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0x2610B981) else Color.Transparent)
                            .border(
                                width = if (isSelected) 1.dp else 0.dp,
                                color = if (isSelected) SleekEmerald else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onProtocolChange(protocol) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("protocol_option_${protocol.name}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = protocol.displayName,
                                    color = if (isSelected) SleekEmeraldLight else Slate100,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (protocol == VpnProtocol.WIREGUARD) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0x3310B981))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "RECOMMENDED",
                                            color = SleekEmeraldLight,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = protocol.shortDesc,
                                color = Slate500,
                                fontSize = 11.sp
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Active",
                                tint = SleekEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (index < VpnProtocol.values().size - 1) {
                        HorizontalDivider(
                            color = Color(0x33334155),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. ADVANCED PRIVACY & SECURITY TOGGLES
        Text(
            text = "PRIVACY & LEAK PROTECTION",
            color = Slate500,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SleekCardSurface,
            borderColor = SleekCardBorder,
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Kill Switch
                SettingToggleRow(
                    icon = Icons.Default.Security,
                    iconTint = SleekEmeraldLight,
                    title = "Kill Switch",
                    description = "Block all internet traffic if VPN connection unexpectedly drops",
                    checked = vpnConfig.killSwitchEnabled,
                    onCheckedChange = onKillSwitchToggle,
                    testTag = "kill_switch_toggle"
                )

                HorizontalDivider(color = Color(0x33334155), modifier = Modifier.padding(vertical = 8.dp))

                // Split Tunneling
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenSplitTunneling)
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("split_tunneling_row"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0x336366F1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AltRoute,
                            contentDescription = "Split Tunneling",
                            tint = SleekIndigoLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Split Tunneling",
                            color = Slate100,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (vpnConfig.bypassedPackages.isEmpty()) {
                                "Choose apps to bypass VPN encryption"
                            } else {
                                "${vpnConfig.bypassedPackages.size} apps bypassing VPN"
                            },
                            color = Slate500,
                            fontSize = 11.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Manage Apps",
                        tint = Slate400,
                        modifier = Modifier.size(20.dp)
                    )
                }

                HorizontalDivider(color = Color(0x33334155), modifier = Modifier.padding(vertical = 8.dp))

                // Auto-Connect on Untrusted Wi-Fi
                SettingToggleRow(
                    icon = Icons.Default.Wifi,
                    iconTint = SleekIndigoLight,
                    title = "Auto-Connect on Wi-Fi",
                    description = "Automatically secure traffic when connecting to public networks",
                    checked = vpnConfig.autoConnectOnWifi,
                    onCheckedChange = onAutoConnectToggle,
                    testTag = "auto_connect_toggle"
                )

                HorizontalDivider(color = Color(0x33334155), modifier = Modifier.padding(vertical = 8.dp))

                // Block Malware & Trackers
                SettingToggleRow(
                    icon = Icons.Default.Block,
                    iconTint = AmberWarning,
                    title = "CyberSec Threat Filter",
                    description = "Intercept malicious domains, telemetry beacons, and intrusive ads",
                    checked = vpnConfig.blockMalwareAndAds,
                    onCheckedChange = onBlockMalwareToggle,
                    testTag = "malware_block_toggle"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. DNS RESOLVER PICKER
        Text(
            text = "ENCRYPTED DNS PROVIDER",
            color = Slate500,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SleekCardSurface,
            borderColor = SleekCardBorder,
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                DnsProvider.values().forEachIndexed { index, provider ->
                    val isDnsSelected = provider == vpnConfig.dnsProvider
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDnsSelected) Color(0x266366F1) else Color.Transparent)
                            .border(
                                width = if (isDnsSelected) 1.dp else 0.dp,
                                color = if (isDnsSelected) SleekIndigoLight else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onDnsChange(provider) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("dns_provider_${provider.name}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = provider.displayName,
                                color = if (isDnsSelected) SleekIndigoLight else Slate100,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${provider.primaryDns} • ${provider.description}",
                                color = Slate500,
                                fontSize = 10.sp
                            )
                        }
                        if (isDnsSelected) {
                            Icon(
                                imageVector = Icons.Default.Dns,
                                contentDescription = "Active DNS",
                                tint = SleekIndigoLight,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (index < DnsProvider.values().size - 1) {
                        HorizontalDivider(
                            color = Color(0x33334155),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. DIAGNOSTIC LOGS
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("open_logs_button"),
            backgroundColor = SleekCardSurface,
            borderColor = SleekCardBorder,
            shape = RoundedCornerShape(16.dp),
            onClick = onOpenLogs
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0x331E293B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = "Logs",
                            tint = SleekIndigoLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Connection Logs & Diagnostics",
                            color = Slate100,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "View live handshake telemetry & routing events",
                            color = Slate500,
                            fontSize = 11.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open Logs",
                    tint = Slate400,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Slate100,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                color = Slate500,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SleekEmerald,
                uncheckedThumbColor = Slate400,
                uncheckedTrackColor = Color(0xFF1E293B)
            )
        )
    }
}

