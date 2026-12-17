package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.BujjiMood
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.sin

/**
 * Original, animated AI robot companion BUJJI drawn natively in Jetpack Compose Canvas.
 * Supports floating idle, blinking, listening, thinking, speaking, happy, and concerned expressions.
 */
@Composable
fun BujjiCharacter(
    mood: BujjiMood,
    modifier: Modifier = Modifier,
    size: Dp = 176.dp,
    showWaveform: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bujji_idle")

    // Smooth vertical float
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    // Soft glowing pulse for eyes & antenna
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    // Speaking mouth cadence
    val speakPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "speak_phase"
    )

    // Listening ripple radius
    val rippleScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "listen_ripple"
    )

    val rippleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "listen_alpha"
    )

    // Natural periodic eye blink
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3200L)
            isBlinking = true
            delay(150L)
            isBlinking = false
        }
    }

    val headTilt by animateFloatAsState(
        targetValue = when (mood) {
            BujjiMood.LISTENING -> -4f
            BujjiMood.THINKING -> 5f
            BujjiMood.CONCERNED -> -3f
            else -> 0f
        },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "head_tilt"
    )

    val accentColor = when (mood) {
        BujjiMood.CONCERNED -> StatusWarning
        BujjiMood.LISTENING -> TealBright
        BujjiMood.SPEAKING -> PastelBlueTertiary
        else -> GlowingCyanEye
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.48f + floatOffset * (h / 180f)

            // Ambient aura for listening / speaking
            if (mood == BujjiMood.LISTENING || mood == BujjiMood.SPEAKING) {
                drawCircle(
                    color = accentColor.copy(alpha = rippleAlpha * 0.55f),
                    radius = w * 0.42f * rippleScale,
                    center = Offset(cx, cy)
                )
            }

            // Soft ground shadow
            val shadowScale = 1f - (floatOffset / 45f)
            drawOval(
                color = Color(0xFF0F766E).copy(alpha = 0.14f),
                topLeft = Offset(cx - w * 0.24f * shadowScale, h * 0.87f),
                size = Size(w * 0.48f * shadowScale, h * 0.08f)
            )

            rotate(degrees = headTilt, pivot = Offset(cx, cy)) {
                // Rounded white robotic lower body
                val bodyWidth = w * 0.42f
                val bodyHeight = h * 0.23f
                val bodyTop = cy + h * 0.15f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFE6F4F3))
                    ),
                    topLeft = Offset(cx - bodyWidth / 2f, bodyTop),
                    size = Size(bodyWidth, bodyHeight),
                    cornerRadius = CornerRadius(bodyWidth * 0.45f, bodyWidth * 0.45f)
                )
                drawRoundRect(
                    color = Color(0xFFCDE5E2),
                    topLeft = Offset(cx - bodyWidth / 2f, bodyTop),
                    size = Size(bodyWidth, bodyHeight),
                    cornerRadius = CornerRadius(bodyWidth * 0.45f, bodyWidth * 0.45f),
                    style = Stroke(width = w * 0.012f)
                )

                // Cute chest heart-core indicator
                drawCircle(
                    color = accentColor.copy(alpha = 0.25f * glowPulse),
                    radius = w * 0.055f,
                    center = Offset(cx, bodyTop + bodyHeight * 0.55f)
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.9f),
                    radius = w * 0.026f,
                    center = Offset(cx, bodyTop + bodyHeight * 0.55f)
                )

                // Side arms (waving slightly when happy/speaking)
                val armY = bodyTop + bodyHeight * 0.3f
                val armOffset = if (mood == BujjiMood.HAPPY || mood == BujjiMood.SPEAKING) -w * 0.02f else 0f
                drawRoundRect(
                    color = Color(0xFFF3FAFA),
                    topLeft = Offset(cx - bodyWidth * 0.68f, armY + armOffset),
                    size = Size(w * 0.09f, h * 0.13f),
                    cornerRadius = CornerRadius(w * 0.045f, w * 0.045f)
                )
                drawRoundRect(
                    color = Color(0xFFF3FAFA),
                    topLeft = Offset(cx + bodyWidth * 0.50f, armY - armOffset),
                    size = Size(w * 0.09f, h * 0.13f),
                    cornerRadius = CornerRadius(w * 0.045f, w * 0.045f)
                )

                // Cute antenna on top
                val headWidth = w * 0.62f
                val headHeight = h * 0.46f
                val headTop = cy - headHeight * 0.56f
                drawLine(
                    color = Color(0xFF0F766E),
                    start = Offset(cx, headTop + h * 0.01f),
                    end = Offset(cx, headTop - h * 0.075f),
                    strokeWidth = w * 0.022f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.35f * glowPulse),
                    radius = w * 0.052f,
                    center = Offset(cx, headTop - h * 0.085f)
                )
                drawCircle(
                    color = accentColor,
                    radius = w * 0.028f,
                    center = Offset(cx, headTop - h * 0.085f)
                )

                // Teal ear headphones
                val earWidth = w * 0.08f
                val earHeight = h * 0.19f
                val earY = headTop + headHeight * 0.30f
                drawRoundRect(
                    color = Color(0xFF0F766E),
                    topLeft = Offset(cx - headWidth / 2f - earWidth * 0.45f, earY),
                    size = Size(earWidth, earHeight),
                    cornerRadius = CornerRadius(earWidth * 0.5f, earWidth * 0.5f)
                )
                drawRoundRect(
                    color = Color(0xFF0F766E),
                    topLeft = Offset(cx + headWidth / 2f - earWidth * 0.55f, earY),
                    size = Size(earWidth, earHeight),
                    cornerRadius = CornerRadius(earWidth * 0.5f, earWidth * 0.5f)
                )

                // Main rounded white head shell
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFEAF7F5))
                    ),
                    topLeft = Offset(cx - headWidth / 2f, headTop),
                    size = Size(headWidth, headHeight),
                    cornerRadius = CornerRadius(headHeight * 0.46f, headHeight * 0.46f)
                )
                drawRoundRect(
                    color = Color(0xFFC5E4E0),
                    topLeft = Offset(cx - headWidth / 2f, headTop),
                    size = Size(headWidth, headHeight),
                    cornerRadius = CornerRadius(headHeight * 0.46f, headHeight * 0.46f),
                    style = Stroke(width = w * 0.014f)
                )

                // Glossy dark visor screen
                val visorW = headWidth * 0.78f
                val visorH = headHeight * 0.68f
                val visorLeft = cx - visorW / 2f
                val visorTop = headTop + headHeight * 0.17f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF102A33), Color(0xFF091B22))
                    ),
                    topLeft = Offset(visorLeft, visorTop),
                    size = Size(visorW, visorH),
                    cornerRadius = CornerRadius(visorH * 0.36f, visorH * 0.36f)
                )

                // Glowing blue digital eyes
                val eyeCenterY = visorTop + visorH * 0.43f + if (mood == BujjiMood.THINKING) -visorH * 0.07f else 0f
                val eyeOffsetX = visorW * 0.21f + if (mood == BujjiMood.THINKING) visorW * 0.05f else 0f
                val leftEyeX = cx - eyeOffsetX
                val rightEyeX = cx + eyeOffsetX

                if (isBlinking) {
                    // Closed blink lines
                    drawLine(
                        color = GlowingCyanCore,
                        start = Offset(leftEyeX - visorW * 0.075f, eyeCenterY),
                        end = Offset(leftEyeX + visorW * 0.075f, eyeCenterY),
                        strokeWidth = w * 0.022f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = GlowingCyanCore,
                        start = Offset(rightEyeX - visorW * 0.075f, eyeCenterY),
                        end = Offset(rightEyeX + visorW * 0.075f, eyeCenterY),
                        strokeWidth = w * 0.022f,
                        cap = StrokeCap.Round
                    )
                } else {
                    val eyeColor = if (mood == BujjiMood.CONCERNED) Color(0xFF7DD3FC) else GlowingCyanEye
                    // Soft glow halo
                    drawCircle(
                        color = eyeColor.copy(alpha = 0.28f * glowPulse),
                        radius = visorW * 0.14f,
                        center = Offset(leftEyeX, eyeCenterY)
                    )
                    drawCircle(
                        color = eyeColor.copy(alpha = 0.28f * glowPulse),
                        radius = visorW * 0.14f,
                        center = Offset(rightEyeX, eyeCenterY)
                    )

                    if (mood == BujjiMood.HAPPY) {
                        // Joyful curved crescent eyes
                        val arcSize = Size(visorW * 0.15f, visorH * 0.20f)
                        drawArc(
                            color = GlowingCyanCore,
                            startAngle = 195f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(leftEyeX - arcSize.width / 2f, eyeCenterY - arcSize.height * 0.3f),
                            size = arcSize,
                            style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = GlowingCyanCore,
                            startAngle = 195f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(rightEyeX - arcSize.width / 2f, eyeCenterY - arcSize.height * 0.3f),
                            size = arcSize,
                            style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
                        )
                    } else {
                        // Rounded glowing digital eyes
                        val eyeW = visorW * 0.135f
                        val eyeH = if (mood == BujjiMood.LISTENING) visorH * 0.28f else visorH * 0.24f
                        drawRoundRect(
                            color = eyeColor,
                            topLeft = Offset(leftEyeX - eyeW / 2f, eyeCenterY - eyeH / 2f),
                            size = Size(eyeW, eyeH),
                            cornerRadius = CornerRadius(eyeW * 0.5f, eyeW * 0.5f)
                        )
                        drawRoundRect(
                            color = eyeColor,
                            topLeft = Offset(rightEyeX - eyeW / 2f, eyeCenterY - eyeH / 2f),
                            size = Size(eyeW, eyeH),
                            cornerRadius = CornerRadius(eyeW * 0.5f, eyeW * 0.5f)
                        )
                        // Eye sparkle highlights
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = eyeW * 0.22f,
                            center = Offset(leftEyeX - eyeW * 0.18f, eyeCenterY - eyeH * 0.2f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = eyeW * 0.22f,
                            center = Offset(rightEyeX - eyeW * 0.18f, eyeCenterY - eyeH * 0.2f)
                        )

                        // Concerned gentle brow lines
                        if (mood == BujjiMood.CONCERNED) {
                            drawLine(
                                color = Color(0xFFFBBF24),
                                start = Offset(leftEyeX - eyeW * 0.7f, eyeCenterY - eyeH * 0.75f),
                                end = Offset(leftEyeX + eyeW * 0.5f, eyeCenterY - eyeH * 0.95f),
                                strokeWidth = w * 0.016f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color(0xFFFBBF24),
                                start = Offset(rightEyeX - eyeW * 0.5f, eyeCenterY - eyeH * 0.95f),
                                end = Offset(rightEyeX + eyeW * 0.7f, eyeCenterY - eyeH * 0.75f),
                                strokeWidth = w * 0.016f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Soft cheek blushes when happy
                if (mood == BujjiMood.HAPPY) {
                    drawOval(
                        color = Color(0xFFF472B6).copy(alpha = 0.28f),
                        topLeft = Offset(visorLeft + visorW * 0.1f, visorTop + visorH * 0.58f),
                        size = Size(visorW * 0.12f, visorH * 0.09f)
                    )
                    drawOval(
                        color = Color(0xFFF472B6).copy(alpha = 0.28f),
                        topLeft = Offset(visorLeft + visorW * 0.78f, visorTop + visorH * 0.58f),
                        size = Size(visorW * 0.12f, visorH * 0.09f)
                    )
                }

                // Mouth expression
                val mouthY = visorTop + visorH * 0.73f
                when (mood) {
                    BujjiMood.SPEAKING -> {
                        val mouthOpen = (0.35f + 0.65f * kotlin.math.abs(sin(speakPhase))) * visorH * 0.14f
                        val mouthW = visorW * 0.22f
                        drawRoundRect(
                            color = GlowingCyanCore,
                            topLeft = Offset(cx - mouthW / 2f, mouthY - mouthOpen / 2f),
                            size = Size(mouthW, mouthOpen.coerceAtLeast(w * 0.02f)),
                            cornerRadius = CornerRadius(mouthW * 0.5f, mouthW * 0.5f)
                        )
                    }
                    BujjiMood.CONCERNED -> {
                        // Gentle empathetic flat/curved line
                        drawArc(
                            color = Color(0xFFFDE68A),
                            startAngle = 200f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(cx - visorW * 0.11f, mouthY - visorH * 0.03f),
                            size = Size(visorW * 0.22f, visorH * 0.12f),
                            style = Stroke(width = w * 0.020f, cap = StrokeCap.Round)
                        )
                    }
                    BujjiMood.THINKING -> {
                        // Small thoughtful 'o'
                        drawCircle(
                            color = GlowingCyanCore,
                            radius = visorW * 0.045f,
                            center = Offset(cx + visorW * 0.04f, mouthY),
                            style = Stroke(width = w * 0.018f)
                        )
                    }
                    else -> {
                        // Friendly warm digital smile
                        val smileW = visorW * 0.26f
                        val smileH = visorH * 0.16f
                        drawArc(
                            color = GlowingCyanCore,
                            startAngle = 18f,
                            sweepAngle = 144f,
                            useCenter = false,
                            topLeft = Offset(cx - smileW / 2f, mouthY - smileH * 0.55f),
                            size = Size(smileW, smileH),
                            style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        if (showWaveform) {
            Spacer(modifier = Modifier.height(6.dp))
            AnimatedVoiceWaveform(
                isActive = mood == BujjiMood.LISTENING || mood == BujjiMood.SPEAKING,
                color = if (mood == BujjiMood.LISTENING) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.tertiary
                }
            )
        }
    }
}

/**
 * Smooth multi-bar voice waveform visualizer for BUJJI listening/speaking feedback.
 */
@Composable
fun AnimatedVoiceWaveform(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    barCount: Int = 9,
    maxHeight: Dp = 28.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(
        modifier = modifier
            .width(120.dp)
            .height(maxHeight)
    ) {
        val barWidth = size.width / (barCount * 1.8f)
        val spacing = (size.width - barWidth * barCount) / (barCount - 1).coerceAtLeast(1)
        val midY = size.height / 2f

        for (i in 0 until barCount) {
            val centerFactor = 1f - (kotlin.math.abs(i - barCount / 2f) / (barCount / 2f + 0.5f))
            val wave = if (isActive) {
                0.28f + 0.72f * kotlin.math.abs(sin(phase + i * 0.75f))
            } else {
                0.18f + 0.12f * centerFactor
            }
            val barH = (size.height * wave * (0.55f + 0.45f * centerFactor)).coerceAtLeast(4.dp.toPx())
            val x = i * (barWidth + spacing)
            drawRoundRect(
                color = color.copy(alpha = if (isActive) 0.9f else 0.35f),
                topLeft = Offset(x, midY - barH / 2f),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
