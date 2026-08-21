package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VpnMetrics
import com.example.model.VpnState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.SleekEmerald
import com.example.ui.theme.SleekGlassBorder
import com.example.ui.theme.SleekGlassCard
import com.example.ui.theme.SleekIndigoLight

@Composable
fun RealtimeStatusBadge(
    vpnState: VpnState,
    metrics: VpnMetrics,
    modifier: Modifier = Modifier,
    isCompactHeader: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_badge")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val statusColor = when (vpnState) {
        VpnState.CONNECTED -> SleekEmerald
        VpnState.CONNECTING -> AmberWarning
        VpnState.PAUSED -> AmberWarning
        VpnState.DISCONNECTED -> Slate500
    }

    val statusStateText = when (vpnState) {
        VpnState.CONNECTED -> "STABLE"
        VpnState.CONNECTING -> "SYNCING"
        VpnState.PAUSED -> "PAUSED"
        VpnState.DISCONNECTED -> "OFFLINE"
    }

    // Sleek Interface Card: bg-white/5 backdrop-blur-xl border border-white/10 rounded-3xl p-5
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SleekGlassCard) // bg-white/5
            .border(1.dp, SleekGlassBorder, RoundedCornerShape(24.dp)) // border-white/10
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("realtime_status_badge")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header: Live Session Stats + Pulse Dot + Stable status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVE SESSION STATS",
                    color = Slate500,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .scale(if (vpnState.isConnected || vpnState.isConnecting) pulseScale else 1f)
                            .alpha(if (vpnState.isConnected || vpnState.isConnecting) pulseAlpha else 0.7f)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = statusStateText,
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3-Column Stats Grid: Download | Upload (with divider) | Total Data (Indigo)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Download
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Download",
                        color = Slate500,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (vpnState.isConnected) metrics.formattedDownloadSpeed else "0.0 B/s",
                        color = if (vpnState.isConnected) Slate100 else Slate500,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Vertical Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(Color(0x1AFFFFFF))
                )

                // Upload
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = "Upload",
                        color = Slate500,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (vpnState.isConnected) metrics.formattedUploadSpeed else "0.0 B/s",
                        color = if (vpnState.isConnected) Slate100 else Slate500,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Vertical Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(Color(0x1AFFFFFF))
                )

                // Total Data (Indigo accent)
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .padding(start = 12.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Total Data",
                        color = Slate500,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (vpnState.isConnected) metrics.formattedTotalData else "0.0 MB",
                        color = if (vpnState.isConnected) SleekIndigoLight else Slate500,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
