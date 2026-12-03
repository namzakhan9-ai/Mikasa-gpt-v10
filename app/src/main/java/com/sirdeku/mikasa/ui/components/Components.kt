package com.sirdeku.mikasa.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirdeku.mikasa.braincore.model.AppMode
import com.sirdeku.mikasa.braincore.model.CoreActivity
import com.sirdeku.mikasa.ui.theme.MikasaColors

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(MikasaColors.Glass, RoundedCornerShape(20.dp))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
fun SectionTitle(text: String, subtitle: String? = null) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(text = text, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MikasaColors.TextPrimary)
        if (subtitle != null) {
            Text(text = subtitle, fontSize = 13.sp, color = MikasaColors.TextSecondary)
        }
    }
}

@Composable
fun StatusChip(label: String, color: Color = MikasaColors.Cyan) {
    Row(
        modifier = Modifier
            .background(Color(0x1AFFFFFF), RoundedCornerShape(50))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(color, RoundedCornerShape(50))
        )
        Text(text = label, fontSize = 11.sp, color = color)
    }
}

@Composable
fun modeLabel(mode: AppMode): String = when (mode) {
    AppMode.OFFLINE -> "Offline"
    AppMode.LOCAL_AI -> "Local AI"
    AppMode.CLOUD_AI -> "Cloud AI"
}

@Composable
fun MikasaCore(
    mode: AppMode,
    activity: CoreActivity,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "core")
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (activity == CoreActivity.THINKING) 700 else 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(6000, easing = LinearEasing)),
        label = "sweep"
    )

    val accent = when (mode) {
        AppMode.OFFLINE -> MikasaColors.NeonPurpleDim
        AppMode.LOCAL_AI -> MikasaColors.NeonPurple
        AppMode.CLOUD_AI -> MikasaColors.Cyan
    }

    Canvas(modifier = modifier.size(220.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val base = size.minDimension / 2f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.35f), Color.Transparent),
                center = center,
                radius = base
            ),
            radius = base * pulse,
            center = center
        )
        drawCircle(
            color = accent.copy(alpha = 0.9f),
            radius = base * 0.42f,
            center = center,
            style = Stroke(width = 2.5f)
        )
        drawCircle(
            color = MikasaColors.Cyan.copy(alpha = 0.5f),
            radius = base * 0.62f,
            center = center,
            style = Stroke(width = 1.2f)
        )
        drawArc(
            color = accent,
            startAngle = sweep,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(center.x - base * 0.78f, center.y - base * 0.78f),
            size = androidx.compose.ui.geometry.Size(base * 1.56f, base * 1.56f),
            style = Stroke(width = 3f)
        )
        drawCircle(color = accent, radius = base * 0.18f * pulse, center = center)
    }
}

@Composable
fun EmptyState(title: String, message: String) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MikasaColors.TextPrimary)
            Text(
                text = message,
                fontSize = 13.sp,
                color = MikasaColors.TextSecondary,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}
