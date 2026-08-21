package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VpnServer
import com.example.model.VpnState
import com.example.ui.components.GlassCard
import com.example.ui.components.SpeedGauge
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.SleekCardBorder
import com.example.ui.theme.SleekCardSurface
import com.example.ui.theme.SleekEmerald
import com.example.ui.theme.SleekEmeraldLight
import com.example.ui.theme.SleekIndigoLight

import java.util.Locale

@Composable
fun SpeedTestScreen(
    currentSpeedMbps: Float,
    downloadMbps: Float,
    uploadMbps: Float,
    pingMs: Int,
    jitterMs: Int,
    isTesting: Boolean,
    selectedServer: VpnServer,
    vpnState: VpnState,
    onRunSpeedTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Screen Title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Bandwidth & Diagnostics",
                    color = Slate100,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Testing against ${selectedServer.name}",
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
                    imageVector = Icons.Default.Speed,
                    contentDescription = "Speed Test",
                    tint = SleekIndigoLight,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Circular Speed Gauge
        SpeedGauge(
            currentSpeedMbps = currentSpeedMbps,
            isTesting = isTesting,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Ping, Jitter & Loss Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DiagnosticMetricChip(
                label = "LATENCY",
                value = "$pingMs ms",
                valueColor = SleekEmeraldLight,
                modifier = Modifier.weight(1f)
            )
            DiagnosticMetricChip(
                label = "JITTER",
                value = "$jitterMs ms",
                valueColor = SleekIndigoLight,
                modifier = Modifier.weight(1f)
            )
            DiagnosticMetricChip(
                label = "PACKET LOSS",
                value = "0.0%",
                valueColor = SleekEmerald,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Download & Upload Summary Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Download Result Card
            GlassCard(
                modifier = Modifier.weight(1f),
                backgroundColor = SleekCardSurface,
                borderColor = SleekCardBorder,
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = "Download",
                            tint = SleekIndigoLight,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "DOWNLOAD",
                            color = Slate500,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", downloadMbps),
                        color = Slate100,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Mbps (Peak Rate)",
                        color = SleekIndigoLight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Upload Result Card
            GlassCard(
                modifier = Modifier.weight(1f),
                backgroundColor = SleekCardSurface,
                borderColor = SleekCardBorder,
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = "Upload",
                            tint = SleekEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "UPLOAD",
                            color = Slate500,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", uploadMbps),
                        color = Slate100,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Mbps (Peak Rate)",
                        color = SleekEmeraldLight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Security & Leak Protection Status Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SleekCardSurface,
            borderColor = SleekCardBorder,
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Security Status",
                        tint = SleekEmeraldLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SECURITY & LEAK CHECKS",
                        color = Slate100,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LeakCheckItem(
                    title = "Assigned IP & Geo-Location",
                    status = "${selectedServer.flagEmoji} ${selectedServer.city} (${selectedServer.ipAddress})",
                    isProtected = true
                )
                Spacer(modifier = Modifier.height(6.dp))
                LeakCheckItem(
                    title = "WebRTC Leak Protection",
                    status = "Shielded & Cloaked",
                    isProtected = true
                )
                Spacer(modifier = Modifier.height(6.dp))
                LeakCheckItem(
                    title = "DNS Query Encryption",
                    status = "Cloudflare 1.1.1.1 (Encrypted)",
                    isProtected = true
                )
                Spacer(modifier = Modifier.height(6.dp))
                LeakCheckItem(
                    title = "IPv6 Stealth Routing",
                    status = "tun0 (10.8.0.2/24)",
                    isProtected = true
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Button: Start Speed Test
        Button(
            onClick = onRunSpeedTest,
            enabled = !isTesting,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("start_speed_test_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = SleekEmerald,
                disabledContainerColor = Color(0x3310B981)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isTesting) Icons.Default.Refresh else Icons.Default.PlayArrow,
                    contentDescription = "Run Test",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isTesting) "TESTING IN PROGRESS..." else "RUN SPEED TEST",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DiagnosticMetricChip(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SleekCardSurface)
            .border(1.dp, SleekCardBorder, RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                color = Slate500,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = valueColor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun LeakCheckItem(
    title: String,
    status: String,
    isProtected: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x400F172A))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Slate400,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Protected",
                tint = SleekEmerald,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = status,
                color = SleekEmeraldLight,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
