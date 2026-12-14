package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.BotEntity
import com.example.data.model.BotAccessory
import com.example.data.model.BotColor
import com.example.ui.theme.RakazoThemeTokens

@Composable
fun BotAvatar(
    colorId: String,
    accessoryId: String,
    size: Dp = 40.dp,
    working: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = RakazoThemeTokens.colors
    val botColor = BotColor.fromId(colorId)
    val accessory = BotAccessory.fromId(accessoryId)
    val eyeColor = if (botColor.darkEyes) tokens.eyeDark else tokens.eyeLight

    val infiniteTransition = rememberInfiniteTransition(label = "bot_working")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (working) 0.55f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val padTop = h * 0.12f
            val bodyH = h * 0.84f
            val corner = w * 0.28f

            // Rounded bot face body
            drawRoundRect(
                color = botColor.color,
                topLeft = Offset(0f, padTop),
                size = Size(w, bodyH),
                cornerRadius = CornerRadius(corner, corner)
            )

            // Signature two-pill eyes
            val eyeW = w * 0.14f
            val eyeH = h * (if (working) 0.22f * pulse.coerceAtLeast(0.45f) else 0.24f)
            val eyeY = padTop + bodyH * 0.38f - eyeH / 2f
            val leftEyeX = w * 0.29f - eyeW / 2f
            val rightEyeX = w * 0.71f - eyeW / 2f

            drawRoundRect(
                color = eyeColor,
                topLeft = Offset(leftEyeX, eyeY),
                size = Size(eyeW, eyeH),
                cornerRadius = CornerRadius(eyeW / 2f, eyeW / 2f)
            )
            drawRoundRect(
                color = eyeColor,
                topLeft = Offset(rightEyeX, eyeY),
                size = Size(eyeW, eyeH),
                cornerRadius = CornerRadius(eyeW / 2f, eyeW / 2f)
            )

            // Iconic accessories
            when (accessory) {
                BotAccessory.GLASSES -> {
                    val lensW = w * 0.28f
                    val lensH = h * 0.2f
                    val lensY = padTop + bodyH * 0.27f
                    drawRoundRect(
                        color = Color(0xFF111111),
                        topLeft = Offset(w * 0.17f, lensY),
                        size = Size(lensW, lensH),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                    drawRoundRect(
                        color = Color(0xFF111111),
                        topLeft = Offset(w * 0.55f, lensY),
                        size = Size(lensW, lensH),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                    drawLine(
                        color = Color(0xFF111111),
                        start = Offset(w * 0.45f, lensY + lensH * 0.35f),
                        end = Offset(w * 0.55f, lensY + lensH * 0.35f),
                        strokeWidth = w * 0.05f
                    )
                }
                BotAccessory.HEADPHONES -> {
                    drawArc(
                        color = Color(0xFFE4E4E7),
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(w * 0.06f, padTop - h * 0.06f),
                        size = Size(w * 0.88f, h * 0.55f),
                        style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                    )
                }
                BotAccessory.BEANIE -> {
                    drawRoundRect(
                        color = Color(0xFF27272A),
                        topLeft = Offset(w * 0.14f, 0f),
                        size = Size(w * 0.72f, h * 0.22f),
                        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
                    )
                }
                BotAccessory.CAP -> {
                    drawRoundRect(
                        color = Color(0xFF18181B),
                        topLeft = Offset(w * 0.16f, 0f),
                        size = Size(w * 0.68f, h * 0.19f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                    drawLine(
                        color = Color(0xFF18181B),
                        start = Offset(w * 0.16f, h * 0.18f),
                        end = Offset(w * 0.96f, h * 0.18f),
                        strokeWidth = h * 0.06f,
                        cap = StrokeCap.Round
                    )
                }
                BotAccessory.SPROUT -> {
                    drawLine(
                        color = Color(0xFF22C55E),
                        start = Offset(w * 0.5f, padTop + h * 0.02f),
                        end = Offset(w * 0.5f, 0f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round
                    )
                    drawOval(
                        color = Color(0xFF4ADE80),
                        topLeft = Offset(w * 0.5f, 0f),
                        size = Size(w * 0.2f, h * 0.12f)
                    )
                }
                BotAccessory.FLOWER -> {
                    drawCircle(
                        color = Color(0xFFF472B6),
                        radius = w * 0.11f,
                        center = Offset(w * 0.78f, padTop + h * 0.06f)
                    )
                    drawCircle(
                        color = Color(0xFFFACC15),
                        radius = w * 0.045f,
                        center = Offset(w * 0.78f, padTop + h * 0.06f)
                    )
                }
                BotAccessory.BOW_TIE -> {
                    val cy = padTop + bodyH * 0.85f
                    val path = Path().apply {
                        moveTo(w * 0.5f, cy)
                        lineTo(w * 0.34f, cy - h * 0.08f)
                        lineTo(w * 0.34f, cy + h * 0.08f)
                        close()
                        moveTo(w * 0.5f, cy)
                        lineTo(w * 0.66f, cy - h * 0.08f)
                        lineTo(w * 0.66f, cy + h * 0.08f)
                        close()
                    }
                    drawPath(path, Color(0xFFE5484D))
                }
                BotAccessory.TIE -> {
                    drawRoundRect(
                        color = Color(0xFF18181B),
                        topLeft = Offset(w * 0.44f, padTop + bodyH * 0.72f),
                        size = Size(w * 0.12f, h * 0.24f),
                        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                    )
                }
                BotAccessory.NONE -> Unit
            }
        }

        if (working) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size((size.value * 0.28f).coerceAtLeast(10f).dp)
                    .clip(CircleShape)
                    .background(tokens.workingDot)
                    .border(2.dp, tokens.background, CircleShape)
            )
        }
    }
}

@Composable
fun GroupAvatar(
    bots: List<BotEntity>,
    size: Dp = 40.dp,
    working: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = RakazoThemeTokens.colors
    val first = bots.getOrNull(0)
    val second = bots.getOrNull(1)
    Box(modifier = modifier.size(size)) {
        if (first != null) {
            BotAvatar(
                colorId = first.colorId,
                accessoryId = first.accessoryId,
                size = size * 0.68f,
                modifier = Modifier.align(Alignment.TopStart)
            )
        }
        if (second != null) {
            BotAvatar(
                colorId = second.colorId,
                accessoryId = second.accessoryId,
                size = size * 0.68f,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .border(1.5.dp, tokens.background, CircleShape)
            )
        }
        if (working) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(tokens.workingDot)
                    .border(1.5.dp, tokens.background, CircleShape)
            )
        }
    }
}
