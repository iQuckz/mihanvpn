package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VpnState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralRed
import com.example.ui.theme.SleekEmerald
import com.example.ui.theme.SleekIndigoLight

@Composable
fun VpnPowerButton(
    vpnState: VpnState,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scaleByPress by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = tween(150),
        label = "press_scale"
    )

    // Infinite animations for aura & pulsing waves
    val infiniteTransition = rememberInfiniteTransition(label = "power_transition")

    val pulseRing1 by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring_1"
    )

    val pulseAlpha1 by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha_1"
    )

    val pulseRing2 by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, delayMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring_2"
    )

    val pulseAlpha2 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, delayMillis = 600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha_2"
    )

    val spinnerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinner"
    )

    val primaryColor by animateColorAsState(
        targetValue = when (vpnState) {
            VpnState.CONNECTED -> SleekEmerald
            VpnState.CONNECTING -> AmberWarning
            VpnState.PAUSED -> AmberWarning
            VpnState.DISCONNECTED -> SleekIndigoLight
        },
        animationSpec = tween(400),
        label = "primary_color"
    )

    val innerGlowBrush = when (vpnState) {
        VpnState.CONNECTED -> Brush.radialGradient(
            colors = listOf(Color(0x3310B981), Color(0x1010B981), Color.Transparent)
        )
        VpnState.CONNECTING -> Brush.radialGradient(
            colors = listOf(Color(0x33F59E0B), Color(0x10F59E0B), Color.Transparent)
        )
        else -> Brush.radialGradient(
            colors = listOf(Color(0x266366F1), Color(0x0A6366F1), Color.Transparent)
        )
    }

    Box(
        modifier = modifier
            .size(240.dp)
            .scale(scaleByPress),
        contentAlignment = Alignment.Center
    ) {
        // Ambient Glowing Aura
        Box(
            modifier = Modifier
                .size(230.dp)
                .clip(CircleShape)
                .background(innerGlowBrush)
        )

        // Outer Pulsing Radiating Waves (Active when Connected or Connecting)
        if (vpnState.isConnected || vpnState.isConnecting) {
            Box(
                modifier = Modifier
                    .size(208.dp)
                    .scale(pulseRing1)
                    .border(
                        1.5.dp,
                        primaryColor.copy(alpha = pulseAlpha1),
                        CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .size(196.dp)
                    .scale(pulseRing2)
                    .border(
                        1.dp,
                        primaryColor.copy(alpha = pulseAlpha2),
                        CircleShape
                    )
            )
        }

        // Connecting spinner ring
        if (vpnState.isConnecting) {
            Canvas(modifier = Modifier.size(190.dp)) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            AmberWarning.copy(alpha = 0.2f),
                            AmberWarning,
                            SleekEmerald
                        )
                    ),
                    startAngle = spinnerRotation,
                    sweepAngle = 260f,
                    useCenter = false,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // Outer Ring Gradient Container (from-slate-700 to-slate-900)
        Box(
            modifier = Modifier
                .size(176.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF334155), // slate-700
                            Color(0xFF0F172A)  // slate-900
                        )
                    )
                )
                .padding(3.dp),
            contentAlignment = Alignment.Center
        ) {
            // Main Button Core (bg-slate-900 border-4 border-emerald-500)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(
                        elevation = if (vpnState.isConnected) 28.dp else 12.dp,
                        shape = CircleShape,
                        ambientColor = primaryColor,
                        spotColor = primaryColor
                    )
                    .clip(CircleShape)
                    .background(Color(0xFF0F172A)) // bg-slate-900
                    .border(
                        width = if (vpnState.isConnected) 3.5.dp else 2.dp,
                        color = primaryColor,
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onToggle
                    )
                    .testTag("vpn_power_button"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val icon = when (vpnState) {
                        VpnState.CONNECTED -> Icons.Default.Bolt
                        VpnState.CONNECTING -> Icons.Default.Refresh
                        VpnState.PAUSED -> Icons.Default.Lock
                        VpnState.DISCONNECTED -> Icons.Default.PowerSettingsNew
                    }

                    val iconModifier = if (vpnState.isConnecting) {
                        Modifier
                            .size(48.dp)
                            .rotate(spinnerRotation)
                    } else {
                        Modifier.size(48.dp)
                    }

                    Icon(
                        imageVector = icon,
                        contentDescription = "VPN Power Action",
                        tint = primaryColor,
                        modifier = iconModifier
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val buttonLabel = when (vpnState) {
                        VpnState.CONNECTED -> "ACTIVE"
                        VpnState.CONNECTING -> "CONNECTING"
                        VpnState.PAUSED -> "RESUME"
                        VpnState.DISCONNECTED -> "CONNECT"
                    }

                    Text(
                        text = buttonLabel,
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.8.sp
                    )
                }
            }
        }
    }
}
