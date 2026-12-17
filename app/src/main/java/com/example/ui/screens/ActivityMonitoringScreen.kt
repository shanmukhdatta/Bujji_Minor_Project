package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.InactivityPenaltyStage
import com.example.data.RoomLightStatus
import com.example.ui.components.LightingCyclesChart
import com.example.ui.components.PrototypeSimulationPill
import com.example.ui.components.TemperatureCyclesChart
import com.example.ui.theme.*
import com.example.viewmodel.ActivityFilter
import com.example.viewmodel.BujjiUiState

@Composable
fun ActivityMonitoringScreen(
    state: BujjiUiState,
    onSelectFilter: (ActivityFilter) -> Unit,
    onSelectDayOffset: (Int) -> Unit,
    onSimulateNextCycle: () -> Unit,
    onResetPenaltyScore: () -> Unit,
    onOpenSafetyCheckIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = state.sensorSnapshot
    val motionCount = remember(state.dailyCycles) { state.dailyCycles.count { it.motionDetected } }
    var showAll48Cycles by remember { mutableStateOf(false) }
    val visibleCycles = if (showAll48Cycles) state.dailyCycles else state.dailyCycles.takeLast(12).reversed()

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
                    text = "Activity Monitoring",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "48 monitoring cycles / day (every 30 min)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            PrototypeSimulationPill(label = "Simulated")
        }

        // Daily / Weekly Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActivityFilter.entries.forEach { filter ->
                FilterChip(
                    selected = state.activityFilter == filter,
                    onClick = { onSelectFilter(filter) },
                    label = { Text(filter.label) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("activity_filter_${filter.name.lowercase()}")
                )
            }
        }

        // Previous Date Selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0 to "Today", 1 to "Yesterday", 2 to "2 Days Ago").forEach { (offset, label) ->
                FilterChip(
                    selected = state.selectedDayOffset == offset,
                    onClick = { onSelectDayOffset(offset) },
                    label = { Text(label) },
                    leadingIcon = if (state.selectedDayOffset == offset) {
                        { Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("activity_day_$offset")
                )
            }
        }

        // Inactivity Observation Score & 4-Stage Penalty System
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Inactivity Observation Score",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = snapshot.penaltyStage.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = when (snapshot.consecutiveNoMotionCycles) {
                                0 -> StatusHealthy
                                1 -> StatusInfo
                                2, 3 -> StatusWarning
                                else -> StatusAlert
                            }
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${snapshot.consecutiveNoMotionCycles} / 4 cycles",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Visual 4-Stage Progress Indicator
                FourStagePenaltyProgress(currentCycles = snapshot.consecutiveNoMotionCycles)

                Text(
                    text = snapshot.penaltyStage.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Important PIR Interpretation Note
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Individual PIR snapshots show motion at a check time and are never treated as proof of continuous inactivity.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Interactive Demo Controls for Penalty System
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSimulateNextCycle,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("activity_simulate_cycle_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("+1 Quiet Cycle")
                    }
                    Button(
                        onClick = onResetPenaltyScore,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("activity_reset_score_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("I'm Fine (Reset)")
                    }
                }

                if (snapshot.consecutiveNoMotionCycles >= 2) {
                    FilledTonalButton(
                        onClick = onOpenSafetyCheckIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("activity_open_checkin_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.HealthAndSafety, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Respond to Safety Check-In")
                    }
                }
            }
        }

        // Weekly summary card if WEEKLY filter is selected
        if (state.activityFilter == ActivityFilter.WEEKLY) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "7-Day Activity Consistency",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    val days = listOf("Mon" to 26, "Tue" to 29, "Wed" to 24, "Thu" to 30, "Fri" to 27, "Sat" to 25, "Sun" to motionCount)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        days.forEach { (day, activeCycles) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "$activeCycles",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height((activeCycles * 3).coerceIn(20, 96).dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (day == "Sun") MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.primaryContainer
                                        )
                                )
                                Text(day, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Room Temperature Line Graph (48 Cycles)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Temperature Line Graph (48 Cycles)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TemperatureCyclesChart(cycles = state.dailyCycles)
            }
        }

        // Room Lighting Graph (48 Cycles)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Room Lighting Graph",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LightingCyclesChart(cycles = state.dailyCycles)
            }
        }

        // Daily Activity Timeline & Motion Detection History
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Daily Activity Timeline",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$motionCount active motion cycles out of 48",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = { showAll48Cycles = !showAll48Cycles },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("toggle_all_48_cycles")
            ) {
                Text(if (showAll48Cycles) "Show Recent 12" else "Show All 48")
            }
        }

        visibleCycles.forEach { cycle ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (cycle.motionDetected) StatusHealthyBgLight
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (cycle.motionDetected) {
                                Icons.AutoMirrored.Filled.DirectionsWalk
                            } else {
                                Icons.Filled.AirlineSeatIndividualSuite
                            },
                            contentDescription = null,
                            tint = if (cycle.motionDetected) StatusHealthy else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${cycle.timeLabel} • Cycle #${cycle.cycleIndex + 1}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (cycle.motionDetected) "PIR Motion Detected" else "No Motion at Snapshot",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (cycle.motionDetected) StatusHealthy else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${cycle.temperatureCelsius}°C",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (cycle.lightStatus) {
                                RoomLightStatus.BRIGHT -> "Bright (${cycle.lightLux}lx)"
                                RoomLightStatus.MODERATE -> "Moderate"
                                RoomLightStatus.DARK -> "Dark"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun FourStagePenaltyProgress(currentCycles: Int) {
    val stages = listOf(
        InactivityPenaltyStage.OBSERVATION to "1. Observe",
        InactivityPenaltyStage.VOICE_CHECK_IN to "2. Voice",
        InactivityPenaltyStage.WARNING to "3. Warning",
        InactivityPenaltyStage.CAREGIVER_ALERT to "4. Alert"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        stages.forEach { (stage, shortLabel) ->
            val reached = currentCycles >= stage.cyclesWithoutMotion
            val stageColor = when (stage.cyclesWithoutMotion) {
                1 -> StatusInfo
                2 -> StatusWarning
                3 -> Color(0xFFEA580C)
                else -> StatusAlert
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            if (reached) stageColor
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
                    color = if (reached) stageColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
