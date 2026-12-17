package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BujjiUiState
import com.example.viewmodel.HealthMeasurementPhase

@Composable
fun HealthMonitoringScreen(
    state: BujjiUiState,
    onStartMeasurement: () -> Unit,
    onConfirmFingerPlaced: () -> Unit,
    onSaveMeasurement: () -> Unit,
    onCancelMeasurement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = state.sensorSnapshot
    var showHeartRateGraph by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Health Monitoring",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Last checked: ${snapshot.lastHealthTimestamp}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            PrototypeSimulationPill(label = "Experimental")
        }

        // Experimental Prototype Disclaimer Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Prototype readings shown here are experimental simulated values, not medical diagnoses.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        // Interactive Measurement Flow Card (when active)
        if (state.measurementPhase != HealthMeasurementPhase.IDLE) {
            MeasurementFlowCard(
                phase = state.measurementPhase,
                progress = state.measurementProgress,
                pendingResult = state.pendingMeasurement,
                onConfirmFingerPlaced = onConfirmFingerPlaced,
                onRetry = onStartMeasurement,
                onSave = onSaveMeasurement,
                onCancel = onCancelMeasurement
            )
        }

        // Heart Rate & SpO2 Dual Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Heart Rate Card with Animated Heartbeat
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Heart Rate",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier.size(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedHeartbeatIcon(
                            bpm = snapshot.heartRateBpm,
                            size = 42.dp
                        )
                    }
                    Text(
                        text = "${snapshot.heartRateBpm} BPM",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = HeartCoral
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusHealthyBgLight
                    ) {
                        Text(
                            text = "Steady Rhythm",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusHealthy,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // SpO2 Circular Progress Card
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Blood Oxygen",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spo2CircularProgress(
                        spo2Percent = snapshot.spo2Percent,
                        size = 104.dp
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusInfoBgLight
                    ) {
                        Text(
                            text = "Normal Range",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusInfo,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Daily Health Check Reminder + Measure Now CTA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Alarm,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Health Check Reminder",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Scheduled at ${state.userProfile.dailyHealthReminderTime}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onStartMeasurement,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("health_measure_now_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Measure Now", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Weekly Heart Rate & Weekly SpO2 Graphs
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Weekly Trends",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = showHeartRateGraph,
                            onClick = { showHeartRateGraph = true },
                            label = { Text("Heart Rate") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("health_tab_hr")
                        )
                        FilterChip(
                            selected = !showHeartRateGraph,
                            onClick = { showHeartRateGraph = false },
                            label = { Text("SpO2") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("health_tab_spo2")
                        )
                    }
                }

                WeeklyHealthLineChart(
                    points = state.weeklyHealth,
                    showHeartRate = showHeartRateGraph
                )
            }
        }

        // Measurement History
        Text(
            text = "Measurement History",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        state.healthMeasurements.forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SoftContainerMint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonitorHeart,
                            contentDescription = null,
                            tint = TealPrimary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.timestamp,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${item.qualityLabel} • Experimental",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${item.spo2Percent}% SpO2",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OxygenSky
                        )
                        Text(
                            text = "${item.heartRateBpm} BPM",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = HeartCoral
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun MeasurementFlowCard(
    phase: HealthMeasurementPhase,
    progress: Float,
    pendingResult: com.example.data.HealthMeasurement?,
    onConfirmFingerPlaced: () -> Unit,
    onRetry: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("health_measurement_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        AnimatedContent(targetState = phase, label = "measure_phase") { currentPhase ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (currentPhase) {
                    HealthMeasurementPhase.PLACE_FINGER -> {
                        FingerPlacementIllustration()
                        Text(
                            text = "Place your finger on the sensor",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Rest your fingertip gently over the glowing MAX30102 optical window on your BUJJI hub.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onCancel,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = onConfirmFingerPlaced,
                                modifier = Modifier
                                    .weight(1.4f)
                                    .heightIn(min = 52.dp)
                                    .testTag("confirm_finger_placed_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Start Reading", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    HealthMeasurementPhase.MEASURING -> {
                        AnimatedHeartbeatIcon(bpm = 76, size = 54.dp)
                        Text(
                            text = "Measuring Pulse & Oxygen...",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                        )
                        Text(
                            text = "${(progress * 100).toInt()}% • Keep your finger steady",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = onCancel,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Stop")
                        }
                    }

                    HealthMeasurementPhase.RESULT -> {
                        val hr = pendingResult?.heartRateBpm ?: 74
                        val spo2 = pendingResult?.spo2Percent ?: 98
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Complete",
                            tint = StatusHealthy,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Simulated Reading Complete",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Heart Rate", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    "$hr BPM",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = HeartCoral
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("SpO2", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    "$spo2%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OxygenSky
                                )
                            }
                        }
                        PrototypeSimulationPill(label = "Experimental Prototype Reading")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRetry,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("health_retry_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Retry")
                            }
                            Button(
                                onClick = onSave,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("health_save_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Save", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    HealthMeasurementPhase.IDLE -> Unit
                }
            }
        }
    }
}

@Composable
private fun FingerPlacementIllustration() {
    val infiniteTransition = rememberInfiniteTransition(label = "finger_anim")
    val fingerLift by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "finger_y"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sensor_glow"
    )

    Canvas(modifier = Modifier.size(136.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Sensor pod base
        drawRoundRect(
            color = Color(0xFFE6F4F3),
            topLeft = Offset(w * 0.18f, h * 0.62f),
            size = Size(w * 0.64f, h * 0.26f),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
        )
        drawRoundRect(
            color = TealPrimary,
            topLeft = Offset(w * 0.18f, h * 0.62f),
            size = Size(w * 0.64f, h * 0.26f),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )

        // Optical red LED window
        drawCircle(
            color = HeartCoral.copy(alpha = glowAlpha),
            radius = 18.dp.toPx(),
            center = Offset(cx, h * 0.68f)
        )
        drawCircle(
            color = HeartCoral,
            radius = 8.dp.toPx(),
            center = Offset(cx, h * 0.68f)
        )

        // Animated finger coming down gently onto the optical sensor
        val fingerTop = h * 0.14f + fingerLift.dp.toPx()
        drawRoundRect(
            color = Color(0xFFF3C6A5),
            topLeft = Offset(cx - 18.dp.toPx(), fingerTop),
            size = Size(36.dp.toPx(), h * 0.44f),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
        )
        // Fingernail highlight
        drawRoundRect(
            color = Color(0xFFFFEDE0),
            topLeft = Offset(cx - 11.dp.toPx(), fingerTop + h * 0.29f),
            size = Size(22.dp.toPx(), h * 0.11f),
            cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
        )
    }
}
