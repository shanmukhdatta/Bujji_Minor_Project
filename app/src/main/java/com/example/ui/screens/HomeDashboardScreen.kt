package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BujjiUiState
import java.util.Calendar

@Composable
fun HomeDashboardScreen(
    state: BujjiUiState,
    onOpenNotifications: () -> Unit,
    onOpenDemoSheet: () -> Unit,
    onVoiceMicClick: () -> Unit,
    onMeasureNowClick: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenHealth: () -> Unit,
    onOpenRoutine: () -> Unit,
    onOpenSafetyCheckIn: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectMode: (MonitoringMode) -> Unit,
    onSosClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = state.sensorSnapshot
    val firstName = state.userProfile.name.split(" ").firstOrNull().orEmpty().ifBlank { "Friend" }
    val timeGreeting = rememberTimeGreeting(state.userProfile.language)

    val bujjiMessage = when {
        state.isAssistantListening -> "I'm listening carefully, $firstName..."
        state.isAssistantSpeaking -> "Speaking with you..."
        state.bluetoothState == BluetoothConnectionState.DISCONNECTED ->
            "My ESP32 Bluetooth link looks disconnected. Tap Settings to reconnect anytime."
        snapshot.penaltyStage == InactivityPenaltyStage.VOICE_CHECK_IN ||
            snapshot.penaltyStage == InactivityPenaltyStage.WARNING ->
            "I noticed it's been quiet for ${snapshot.consecutiveNoMotionCycles * 30} minutes. Are you doing okay?"
        snapshot.tempStatus == RoomTempStatus.HOT ->
            "Your room feels warm at ${snapshot.roomTemperatureCelsius}°C. Remember to stay hydrated!"
        snapshot.lightStatus == RoomLightStatus.DARK ->
            "It's getting dim (${snapshot.roomLightLux} lux). Turning on a nearby lamp keeps walking safe."
        state.monitoringMode == MonitoringMode.SLEEP ->
            "Sleep Mode is active. Rest peacefully—I'm keeping watch quietly."
        state.monitoringMode == MonitoringMode.REST ->
            "Enjoy your afternoon rest, $firstName. I'm gently watching over your room."
        else -> when (state.userProfile.language) {
            AppLanguage.ENGLISH -> "Good day, $firstName! How are you feeling today?"
            AppLanguage.TELUGU -> "నమస్కారం $firstName! ఈరోజు మీరు ఎలా ఉన్నారు?"
            AppLanguage.HINDI -> "नमस्ते $firstName! आज आप कैसा महसूस कर रहे हैं?"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Top Section: Profile, Time Greeting, Bluetooth Status, Demo Toggle, Notification Bell
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_user_avatar_1797491552052),
                contentDescription = "User profile picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .clickable { onOpenSettings() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = timeGreeting,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = state.userProfile.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Demo mode pill
            Surface(
                onClick = onOpenDemoSheet,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("home_demo_button"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Science,
                        contentDescription = "Demonstration Mode",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Demo",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Notification Bell with unread badge
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("notifications_bell_button")
            ) {
                BadgedBox(
                    badge = {
                        if (state.unreadNotificationCount > 0) {
                            Badge(containerColor = StatusAlert) {
                                Text(
                                    text = state.unreadNotificationCount.toString(),
                                    color = Color.White
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        // Bluetooth connection + Prototype disclosure bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusConnectionPill(
                bluetoothState = state.bluetoothState,
                connectedDevice = state.connectedDevice
            )
            Text(
                text = "Simulated Sensors",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Optional Safety Check-In banner when cycles >= 2
        if (snapshot.consecutiveNoMotionCycles >= 2) {
            Surface(
                onClick = onOpenSafetyCheckIn,
                shape = RoundedCornerShape(20.dp),
                color = StatusWarningBgLight,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_safety_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.HealthAndSafety,
                        contentDescription = null,
                        tint = StatusWarning,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${snapshot.penaltyStage.title} • Tap to Check In",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF78350F)
                        )
                        Text(
                            text = "Let BUJJI know you're doing fine.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF92400E)
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = StatusWarning
                    )
                }
            }
        }

        // Center Companion Hero Card with Animated BUJJI + Message + Mic Button + Waveform
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BujjiCharacter(
                        mood = state.homeBujjiMood,
                        size = 164.dp,
                        showWaveform = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        tonalElevation = 2.dp
                    ) {
                        Text(
                            text = bujjiMessage,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onVoiceMicClick,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .testTag("home_mic_button"),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = "Talk to BUJJI",
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Talk to BUJJI",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        FilledTonalButton(
                            onClick = onOpenRoutine,
                            modifier = Modifier
                                .heightIn(min = 56.dp)
                                .testTag("home_routine_button"),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EventRepeat,
                                contentDescription = "Daily Routine"
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Routine")
                        }
                    }
                }
            }
        }

        // Monitoring Section Header + Quick Mode Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Room & Care Sensors",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = state.monitoringMode.title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Monitoring Mode Quick Selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MonitoringMode.entries) { mode ->
                FilterChip(
                    selected = mode == state.monitoringMode,
                    onClick = { onSelectMode(mode) },
                    label = { Text(mode.title) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("mode_chip_${mode.name.lowercase()}")
                )
            }
        }

        // Four Beautiful Sensor Cards (2x2 Grid)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Movement (PIR Sensor)
            SensorSummaryCard(
                title = "Movement",
                subtitle = "PIR Sensor",
                valueText = if (snapshot.motionDetected) "Motion Detected" else "No Motion",
                statusLabel = if (snapshot.motionDetected) "Active" else "Quiet (${snapshot.consecutiveNoMotionCycles}/4)",
                footerText = snapshot.lastMotionTimestamp,
                icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                accentColor = if (snapshot.motionDetected) StatusHealthy else StatusWarning,
                containerTint = if (snapshot.motionDetected) SoftContainerMint else StatusWarningBgLight,
                onClick = onOpenActivity,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sensor_card_movement")
            )

            // Card 2: Room Temperature (Thermistor)
            val tempColor = when (snapshot.tempStatus) {
                RoomTempStatus.COMFORTABLE -> StatusHealthy
                RoomTempStatus.WARM -> StatusWarning
                RoomTempStatus.HOT -> StatusAlert
                RoomTempStatus.COLD -> StatusInfo
            }
            SensorSummaryCard(
                title = "Temperature",
                subtitle = "Thermistor",
                valueText = "${snapshot.roomTemperatureCelsius}°C",
                statusLabel = snapshot.tempStatus.label,
                footerText = "Updated ${snapshot.lastSensorUpdate}",
                icon = Icons.Filled.Thermostat,
                accentColor = tempColor,
                containerTint = SoftContainerBlue,
                onClick = onOpenActivity,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sensor_card_temperature")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 3: Room Lighting (TCS34725 RGB)
            val isDarkRoom = snapshot.lightStatus == RoomLightStatus.DARK
            SensorSummaryCard(
                title = "Room Light",
                subtitle = "TCS34725 RGB",
                valueText = snapshot.lightStatus.label,
                statusLabel = "${snapshot.roomLightLux} lux",
                footerText = if (isDarkRoom) "Lamp recommended" else "Good visibility",
                icon = if (isDarkRoom) Icons.Filled.NightsStay else Icons.Filled.WbSunny,
                accentColor = if (isDarkRoom) MoonIndigo else SunGold,
                containerTint = SoftContainerPeach,
                onClick = onOpenActivity,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sensor_card_lighting")
            )

            // Card 4: Health Check (SpO2 + HR + Measure Now)
            Card(
                onClick = onOpenHealth,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sensor_card_health"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Health Check",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "SpO2 & Pulse",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedHeartbeatIcon(bpm = snapshot.heartRateBpm, size = 24.dp)
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${snapshot.spo2Percent}%",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = OxygenSky
                        )
                        Text(
                            text = "${snapshot.heartRateBpm} BPM",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = HeartCoral
                        )
                    }

                    Text(
                        text = snapshot.lastHealthTimestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Button(
                        onClick = onMeasureNowClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("home_measure_now_button"),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Measure Now",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Below the Cards: Last sensor update, Countdown to next update, 30-min interval, Monitoring mode
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Last Sensor Update",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = snapshot.lastSensorUpdate,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Next Update In",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val mins = snapshot.secondsToNextUpdate / 60
                        val secs = snapshot.secondsToNextUpdate % 60
                        Text(
                            text = if (state.bluetoothState == BluetoothConnectionState.CONNECTED) {
                                String.format("%02d:%02d", mins, secs)
                            } else {
                                "Paused"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Interval: ${snapshot.monitoringIntervalMinutes} minutes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = state.monitoringMode.title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Permanent, Easily Accessible Red SOS Button
        SosButton(
            onClick = onSosClick,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun SensorSummaryCard(
    title: String,
    subtitle: String,
    valueText: String,
    statusLabel: String,
    footerText: String,
    icon: ImageVector,
    accentColor: Color,
    containerTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(containerTint.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Text(
                text = valueText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accentColor.copy(alpha = 0.14f)
            ) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Text(
                text = footerText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun rememberTimeGreeting(language: AppLanguage): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (language) {
        AppLanguage.ENGLISH -> when (hour) {
            in 5..11 -> "Good Morning,"
            in 12..16 -> "Good Afternoon,"
            in 17..20 -> "Good Evening,"
            else -> "Good Night,"
        }
        AppLanguage.TELUGU -> when (hour) {
            in 5..11 -> "శుభోదయం,"
            in 12..16 -> "శుభ మధ్యాహ్నం,"
            else -> "శుభ సాయంత్రం,"
        }
        AppLanguage.HINDI -> when (hour) {
            in 5..11 -> "सुप्रभात,"
            in 12..16 -> "शुभ दोपहर,"
            else -> "शुभ संध्या,"
        }
    }
}
