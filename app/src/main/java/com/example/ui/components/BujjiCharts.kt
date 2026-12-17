package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.CycleReading
import com.example.data.RoomLightStatus
import com.example.data.WeeklyHealthPoint
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun AnimatedHeartbeatIcon(
    bpm: Int,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    tint: Color = HeartCoral
) {
    val beatMs = (60_000 / bpm.coerceIn(45, 160)).coerceIn(400, 1200)
    val infiniteTransition = rememberInfiniteTransition(label = "heartbeat")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = beatMs
                1.0f at 0
                1.24f at (beatMs * 0.22f).toInt()
                1.05f at (beatMs * 0.4f).toInt()
                1.18f at (beatMs * 0.55f).toInt()
                1.0f at beatMs
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "heart_scale"
    )

    Icon(
        imageVector = Icons.Filled.Favorite,
        contentDescription = "Heartbeat",
        tint = tint,
        modifier = modifier
            .size(size * scale)
    )
}

@Composable
fun Spo2CircularProgress(
    spo2Percent: Int,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (spo2Percent.coerceIn(70, 100) / 100f),
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "spo2_ring"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = OxygenSky

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 11.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(TealBright, OxygenSky, TealBright)
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$spo2Percent%",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "SpO2",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Interactive weekly line chart for Heart Rate or SpO2.
 */
@Composable
fun WeeklyHealthLineChart(
    points: List<WeeklyHealthPoint>,
    showHeartRate: Boolean,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    var selectedIndex by remember { mutableIntStateOf(points.lastIndex) }
    val lineColor = if (showHeartRate) HeartCoral else OxygenSky
    val values = points.map { if (showHeartRate) it.avgHeartRate.toFloat() else it.avgSpo2.toFloat() }
    val minVal = if (showHeartRate) 55f else 92f
    val maxVal = if (showHeartRate) 95f else 100f
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        val selected = points[selectedIndex.coerceIn(0, points.lastIndex)]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${selected.dayLabel}: ${if (showHeartRate) "${selected.avgHeartRate} BPM" else "${selected.avgSpo2}% SpO2"}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = lineColor
            )
            Text(
                text = "Tap point to inspect",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .pointerInput(points, showHeartRate) {
                    detectTapGestures { offset ->
                        val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                        val idx = (offset.x / stepX).roundToInt().coerceIn(0, points.lastIndex)
                        selectedIndex = idx
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val padY = 14.dp.toPx()
            val usableH = h - padY * 2f

            // Horizontal reference lines
            for (g in 0..2) {
                val y = padY + usableH * (g / 2f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = values.mapIndexed { idx, v ->
                val x = (idx.toFloat() / (values.size - 1).coerceAtLeast(1)) * (w - 24.dp.toPx()) + 12.dp.toPx()
                val norm = ((v - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                val y = padY + usableH * (1f - norm)
                Offset(x, y)
            }

            val fillPath = Path().apply {
                moveTo(coords.first().x, h - padY)
                coords.forEach { lineTo(it.x, it.y) }
                lineTo(coords.last().x, h - padY)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.25f), Color.Transparent)
                )
            )

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    val prev = coords[i - 1]
                    val curr = coords[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            coords.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                drawCircle(
                    color = if (isSelected) lineColor else Color.White,
                    radius = if (isSelected) 7.dp.toPx() else 4.5.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = lineColor,
                    radius = if (isSelected) 7.dp.toPx() else 4.5.dp.toPx(),
                    center = pt,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEachIndexed { index, pt ->
                Text(
                    text = pt.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (index == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (index == selectedIndex) lineColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Interactive 48-cycle (30-min interval) Room Temperature graph.
 */
@Composable
fun TemperatureCyclesChart(
    cycles: List<CycleReading>,
    modifier: Modifier = Modifier
) {
    if (cycles.isEmpty()) return
    var selectedIdx by remember { mutableIntStateOf(20.coerceAtMost(cycles.lastIndex)) }
    val selected = cycles[selectedIdx]
    val comfortBandColor = StatusHealthy.copy(alpha = 0.10f)
    val lineColor = TealPrimary

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "${selected.timeLabel} • ${selected.temperatureCelsius}°C",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = "Comfort zone: 20–27°C",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .pointerInput(cycles) {
                    detectTapGestures { offset ->
                        val idx = ((offset.x / size.width) * (cycles.size - 1))
                            .roundToInt()
                            .coerceIn(0, cycles.lastIndex)
                        selectedIdx = idx
                    }
                }
        ) {
            val minT = 18f
            val maxT = 34f
            fun yFor(t: Float): Float {
                val norm = ((t - minT) / (maxT - minT)).coerceIn(0f, 1f)
                return size.height - norm * size.height
            }

            // Comfort band
            val bandTop = yFor(27f)
            val bandBottom = yFor(20f)
            drawRect(
                color = comfortBandColor,
                topLeft = Offset(0f, bandTop),
                size = Size(size.width, bandBottom - bandTop)
            )

            val stepX = size.width / (cycles.size - 1).coerceAtLeast(1)
            val path = Path()
            cycles.forEachIndexed { idx, c ->
                val pt = Offset(idx * stepX, yFor(c.temperatureCelsius))
                if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )

            val selX = selectedIdx * stepX
            val selY = yFor(selected.temperatureCelsius)
            drawLine(
                color = lineColor.copy(alpha = 0.4f),
                start = Offset(selX, 0f),
                end = Offset(selX, size.height),
                strokeWidth = 1.5.dp.toPx()
            )
            drawCircle(
                color = lineColor,
                radius = 5.dp.toPx(),
                center = Offset(selX, selY)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("12 AM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("6 AM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("12 PM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("6 PM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("11:30 PM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Interactive 48-cycle TCS34725 Room Lighting bar graph.
 */
@Composable
fun LightingCyclesChart(
    cycles: List<CycleReading>,
    modifier: Modifier = Modifier
) {
    if (cycles.isEmpty()) return
    var selectedIdx by remember { mutableIntStateOf(24.coerceAtMost(cycles.lastIndex)) }
    val selected = cycles[selectedIdx]

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Text(
                    text = "${selected.timeLabel} • ${selected.lightStatus.label} (${selected.lightLux} lx)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = "TCS34725 RGB",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(105.dp)
                .pointerInput(cycles) {
                    detectTapGestures { offset ->
                        val idx = ((offset.x / size.width) * (cycles.size - 1))
                            .roundToInt()
                            .coerceIn(0, cycles.lastIndex)
                        selectedIdx = idx
                    }
                }
        ) {
            val barSlot = size.width / cycles.size
            val barW = (barSlot * 0.65f).coerceAtLeast(2.dp.toPx())
            cycles.forEachIndexed { idx, c ->
                val norm = (c.lightLux / 600f).coerceIn(0.06f, 1f)
                val barH = size.height * norm
                val color = when (c.lightStatus) {
                    RoomLightStatus.BRIGHT -> SunGold
                    RoomLightStatus.MODERATE -> PastelBlueTertiary
                    RoomLightStatus.DARK -> MoonIndigo.copy(alpha = 0.7f)
                }
                val isSelected = idx == selectedIdx
                drawRoundRect(
                    color = if (isSelected) color else color.copy(alpha = 0.72f),
                    topLeft = Offset(idx * barSlot, size.height - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
            }
        }
    }
}
