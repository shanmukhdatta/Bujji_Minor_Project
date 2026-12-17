package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BujjiMood
import com.example.data.UserProfile
import com.example.ui.components.AnimatedVoiceWaveform
import com.example.ui.components.BujjiCharacter
import com.example.ui.components.PrototypeSimulationPill
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SafetyCheckInScreen(
    onResponseFine: () -> Unit,
    onResponseResting: () -> Unit,
    onResponseOutside: () -> Unit,
    onResponseNeedHelp: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onDismiss() }

    val scope = rememberCoroutineScope()
    var isVoiceListening by remember { mutableStateOf(false) }
    var voiceStatus by remember { mutableStateOf("Tap microphone to answer by voice") }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            StatusWarningBgLight.copy(alpha = 0.45f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrototypeSimulationPill(label = "Safety Check-In")
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("safety_close_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close check-in")
                }
            }

            BujjiCharacter(
                mood = if (isVoiceListening) BujjiMood.LISTENING else BujjiMood.CONCERNED,
                size = 176.dp,
                showWaveform = isVoiceListening
            )

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Text(
                    text = "Hello! I haven't detected motion during the recent checks. Are you doing okay?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp)
                )
            }

            // Four Large Accessible Action Buttons
            SafetyActionButton(
                label = "I'm Fine",
                subLabel = "Reset check-in timer",
                icon = Icons.Filled.CheckCircle,
                containerColor = StatusHealthy,
                onClick = onResponseFine,
                testTag = "safety_btn_fine"
            )

            SafetyActionButton(
                label = "I'm Resting",
                subLabel = "Switch to Rest Mode",
                icon = Icons.Filled.Weekend,
                containerColor = StatusInfo,
                onClick = onResponseResting,
                testTag = "safety_btn_resting"
            )

            SafetyActionButton(
                label = "I'm Going Outside",
                subLabel = "Switch to Away Mode",
                icon = Icons.Filled.DirectionsWalk,
                containerColor = Color(0xFFEA580C),
                onClick = onResponseOutside,
                testTag = "safety_btn_outside"
            )

            SafetyActionButton(
                label = "I Need Help",
                subLabel = "Alert my caregiver immediately",
                icon = Icons.Filled.Emergency,
                containerColor = StatusAlert,
                onClick = onResponseNeedHelp,
                testTag = "safety_btn_help"
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Microphone button for voice response
            Surface(
                onClick = {
                    if (!isVoiceListening) {
                        scope.launch {
                            isVoiceListening = true
                            voiceStatus = "Listening... Say \"I'm fine\""
                            delay(1500L)
                            voiceStatus = "Heard: \"I'm fine, BUJJI\""
                            delay(700L)
                            isVoiceListening = false
                            onResponseFine()
                        }
                    }
                },
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("safety_mic_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Voice response",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = voiceStatus,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (isVoiceListening) {
                            AnimatedVoiceWaveform(isActive = true, maxHeight = 18.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyActionButton(
    label: String,
    subLabel: String,
    icon: ImageVector,
    containerColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }
    }
}

@Composable
fun CaregiverAlertScreen(
    profile: UserProfile,
    reason: String,
    onCancelAlertImOkay: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onCancelAlertImOkay() }

    val infiniteTransition = rememberInfiniteTransition(label = "alert_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    var callSimulated by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            StatusAlertBgLight,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            PrototypeSimulationPill(label = "Simulated Caregiver Alert")

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(StatusAlert),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = "Caregiver Alert",
                    tint = Color.White,
                    modifier = Modifier.size(54.dp)
                )
            }

            Text(
                text = "Caregiver Alert Active",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = StatusAlert,
                textAlign = TextAlign.Center
            )

            Text(
                text = reason.ifBlank { "No response detected after configured safety check-in cycles." },
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Primary Caregiver Notified",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = profile.caregiverName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = profile.caregiverPhone,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = if (callSimulated) {
                            "Simulated voice call & SMS summary connected with ${profile.caregiverName}."
                        } else {
                            "Simulated alert SMS & push notification queued for ${profile.caregiverName}."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = StatusHealthy,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Button(
                onClick = { callSimulated = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .testTag("caregiver_simulate_call_button"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StatusAlert)
            ) {
                Icon(Icons.Filled.Call, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (callSimulated) "Call Connected (Simulated)" else "Call Caregiver Now",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onCancelAlertImOkay,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .testTag("caregiver_cancel_alert_button"),
                shape = RoundedCornerShape(20.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = StatusHealthy)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "I'm Okay — Cancel Alert",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = StatusHealthy
                )
            }
        }
    }
}
