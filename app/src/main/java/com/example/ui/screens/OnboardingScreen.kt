package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.BujjiCharacter
import com.example.ui.components.PrototypeSimulationPill
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    initialProfile: UserProfile,
    bluetoothState: BluetoothConnectionState,
    availableDevices: List<BluetoothDeviceInfo>,
    connectedDevice: BluetoothDeviceInfo?,
    onScanDevices: () -> Unit,
    onConnectDevice: (BluetoothDeviceInfo) -> Unit,
    onDisconnectDevice: () -> Unit,
    onFinishOnboarding: (UserProfile, BluetoothDeviceInfo?) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf(initialProfile.name) }
    var ageText by remember { mutableStateOf(initialProfile.age.toString()) }
    var language by remember { mutableStateOf(initialProfile.language) }
    var caregiverName by remember { mutableStateOf(initialProfile.caregiverName) }
    var caregiverPhone by remember { mutableStateOf(initialProfile.caregiverPhone) }
    var wakeUpTime by remember { mutableStateOf(initialProfile.wakeUpTime) }
    var sleepingTime by remember { mutableStateOf(initialProfile.sleepingTime) }
    var healthReminderTime by remember { mutableStateOf(initialProfile.dailyHealthReminderTime) }

    val buildProfile = {
        UserProfile(
            name = name.ifBlank { "Lakshmi Devi" },
            age = ageText.toIntOrNull()?.coerceIn(18, 115) ?: 72,
            language = language,
            caregiverName = caregiverName.ifBlank { "Ananya Sharma" },
            caregiverPhone = caregiverPhone.ifBlank { "+91 98765 43210" },
            wakeUpTime = wakeUpTime,
            sleepingTime = sleepingTime,
            dailyHealthReminderTime = healthReminderTime
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    )
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Top Header with progress & Skip to Demo
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (step > 0) {
                IconButton(
                    onClick = { step -= 1 },
                    modifier = Modifier.testTag("onboarding_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous step"
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0..3) {
                    Box(
                        modifier = Modifier
                            .width(if (i == step) 28.dp else 10.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (i <= step) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline
                            )
                    )
                }
            }

            TextButton(
                onClick = { onFinishOnboarding(buildProfile(), connectedDevice) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("onboarding_skip_button")
            ) {
                Text("Skip", style = MaterialTheme.typography.labelLarge)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            BujjiCharacter(
                mood = if (step == 3 && connectedDevice != null) BujjiMood.HAPPY else BujjiMood.IDLE,
                size = 124.dp
            )
            Spacer(modifier = Modifier.height(10.dp))

            AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                when (currentStep) {
                    0 -> StepPersonalInfo(
                        name = name,
                        onNameChange = { name = it },
                        ageText = ageText,
                        onAgeChange = { ageText = it.filter { ch -> ch.isDigit() }.take(3) },
                        language = language,
                        onLanguageSelect = { language = it }
                    )
                    1 -> StepCaregiverInfo(
                        caregiverName = caregiverName,
                        onCaregiverNameChange = { caregiverName = it },
                        caregiverPhone = caregiverPhone,
                        onCaregiverPhoneChange = { caregiverPhone = it }
                    )
                    2 -> StepDailySchedule(
                        wakeUpTime = wakeUpTime,
                        onWakeUpSelect = { wakeUpTime = it },
                        sleepingTime = sleepingTime,
                        onSleepingSelect = { sleepingTime = it },
                        healthReminderTime = healthReminderTime,
                        onHealthReminderSelect = { healthReminderTime = it }
                    )
                    else -> StepBluetoothSetup(
                        bluetoothState = bluetoothState,
                        availableDevices = availableDevices,
                        connectedDevice = connectedDevice,
                        onScanDevices = onScanDevices,
                        onConnectDevice = onConnectDevice,
                        onDisconnectDevice = onDisconnectDevice
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Bottom Primary Navigation Button
        Button(
            onClick = {
                if (step < 3) {
                    step += 1
                } else {
                    onFinishOnboarding(buildProfile(), connectedDevice)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .testTag(if (step < 3) "onboarding_next_button" else "onboarding_finish_button"),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = if (step < 3) "Continue" else "Start Using BUJJI",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = if (step < 3) Icons.AutoMirrored.Filled.ArrowForward else Icons.Filled.Check,
                contentDescription = null
            )
        }
    }
}

@Composable
private fun StepPersonalInfo(
    name: String,
    onNameChange: (String) -> Unit,
    ageText: String,
    onAgeChange: (String) -> Unit,
    language: AppLanguage,
    onLanguageSelect: (AppLanguage) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Nice to meet you!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tell BUJJI a little about yourself so greetings and check-ins feel personal.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Your Name") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input")
            )

            OutlinedTextField(
                value = ageText,
                onValueChange = onAgeChange,
                label = { Text("Age") },
                leadingIcon = { Icon(Icons.Filled.Cake, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_age_input")
            )

            Text(
                text = "Preferred Language",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == language
                    FilterChip(
                        selected = selected,
                        onClick = { onLanguageSelect(lang) },
                        label = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(lang.displayName, fontWeight = FontWeight.SemiBold)
                                Text(lang.nativeLabel, style = MaterialTheme.typography.labelSmall)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("lang_chip_${lang.code}")
                    )
                }
            }
        }
    }
}

@Composable
private fun StepCaregiverInfo(
    caregiverName: String,
    onCaregiverNameChange: (String) -> Unit,
    caregiverPhone: String,
    onCaregiverPhoneChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Caregiver Contact",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "BUJJI will notify this trusted family member or caregiver only if you press SOS or miss safety check-ins.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = caregiverName,
                onValueChange = onCaregiverNameChange,
                label = { Text("Caregiver Name") },
                leadingIcon = { Icon(Icons.Filled.FamilyRestroom, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_caregiver_name")
            )

            OutlinedTextField(
                value = caregiverPhone,
                onValueChange = onCaregiverPhoneChange,
                label = { Text("Caregiver Phone Number") },
                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_caregiver_phone")
            )
        }
    }
}

@Composable
private fun StepDailySchedule(
    wakeUpTime: String,
    onWakeUpSelect: (String) -> Unit,
    sleepingTime: String,
    onSleepingSelect: (String) -> Unit,
    healthReminderTime: String,
    onHealthReminderSelect: (String) -> Unit
) {
    val wakeOptions = listOf("05:30 AM", "06:30 AM", "07:30 AM", "08:00 AM")
    val sleepOptions = listOf("09:00 PM", "09:45 PM", "10:30 PM", "11:00 PM")
    val checkOptions = listOf("08:00 AM", "08:30 AM", "09:30 AM", "06:00 PM")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Your Daily Rhythm",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Choose your typical times so BUJJI knows when to stay quiet and when to gently check in.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ScheduleChipGroup(
                title = "Wake-Up Time",
                icon = Icons.Filled.WbSunny,
                options = wakeOptions,
                selected = wakeUpTime,
                onSelect = onWakeUpSelect
            )

            ScheduleChipGroup(
                title = "Sleeping Time",
                icon = Icons.Filled.Bedtime,
                options = sleepOptions,
                selected = sleepingTime,
                onSelect = onSleepingSelect
            )

            ScheduleChipGroup(
                title = "Daily Health Check Reminder",
                icon = Icons.Filled.Favorite,
                options = checkOptions,
                selected = healthReminderTime,
                onSelect = onHealthReminderSelect
            )
        }
    }
}

@Composable
private fun ScheduleChipGroup(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(option) },
                    label = { Text(option, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                )
            }
        }
    }
}

@Composable
private fun StepBluetoothSetup(
    bluetoothState: BluetoothConnectionState,
    availableDevices: List<BluetoothDeviceInfo>,
    connectedDevice: BluetoothDeviceInfo?,
    onScanDevices: () -> Unit,
    onConnectDevice: (BluetoothDeviceInfo) -> Unit,
    onDisconnectDevice: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bt_scan")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bt_pulse"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Connect ESP32 Hub",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                StatusConnectionPill(bluetoothState, connectedDevice)
            }

            PrototypeSimulationPill(label = "Simulated Bluetooth ESP32 Connection")

            Text(
                text = "Pair with your ESP32 sensor device named BUJJI to receive PIR motion, room temperature, lighting, and pulse-oximeter updates.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Search for devices button with animated scanning effect
            Button(
                onClick = onScanDevices,
                enabled = bluetoothState != BluetoothConnectionState.SCANNING,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("bt_scan_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                if (bluetoothState == BluetoothConnectionState.SCANNING) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BluetoothSearching,
                            contentDescription = "Scanning",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("Scanning nearby ESP32 sensors...")
                } else {
                    Icon(Icons.Filled.BluetoothSearching, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text("Search for Devices", fontWeight = FontWeight.SemiBold)
                }
            }

            // Available Devices List
            availableDevices.forEach { device ->
                val isConnected = connectedDevice?.id == device.id &&
                    bluetoothState == BluetoothConnectionState.CONNECTED
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isConnected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (device.isBujjiHub) {
                                Modifier.border(
                                    1.5.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                    RoundedCornerShape(18.dp)
                                )
                            } else Modifier
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (device.isBujjiHub) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (device.isBujjiHub) Icons.Filled.Sensors else Icons.Filled.Bluetooth,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = device.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (device.name == "BUJJI") {
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = TealPrimary
                                    ) {
                                        Text(
                                            text = "ESP32",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${device.address} • ${device.signalStrengthDbm} dBm",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isConnected) {
                            OutlinedButton(
                                onClick = onDisconnectDevice,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("bt_disconnect_${device.id}"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Disconnect")
                            }
                        } else {
                            Button(
                                onClick = { onConnectDevice(device) },
                                enabled = bluetoothState != BluetoothConnectionState.CONNECTING,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("bt_connect_${device.id}"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    if (bluetoothState == BluetoothConnectionState.CONNECTING) "..." else "Connect"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusConnectionPill(
    bluetoothState: BluetoothConnectionState,
    connectedDevice: BluetoothDeviceInfo?
) {
    val (bg, fg, label) = when (bluetoothState) {
        BluetoothConnectionState.CONNECTED -> Triple(
            StatusHealthyBgLight,
            StatusHealthy,
            "Connected • ${connectedDevice?.name ?: "BUJJI"}"
        )
        BluetoothConnectionState.SCANNING -> Triple(
            StatusInfoBgLight,
            StatusInfo,
            "Scanning..."
        )
        BluetoothConnectionState.CONNECTING -> Triple(
            StatusInfoBgLight,
            StatusInfo,
            "Connecting..."
        )
        BluetoothConnectionState.DISCONNECTED -> Triple(
            StatusAlertBgLight,
            StatusAlert,
            "Disconnected"
        )
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (bluetoothState == BluetoothConnectionState.CONNECTED) {
                    Icons.Filled.BluetoothConnected
                } else {
                    Icons.Filled.BluetoothDisabled
                },
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fg
            )
        }
    }
}
