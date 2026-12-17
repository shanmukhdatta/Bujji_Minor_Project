package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.viewmodel.BujjiUiState
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: BujjiUiState,
    onUpdateProfile: (UserProfile) -> Unit,
    onUpdateLanguage: (AppLanguage) -> Unit,
    onSelectMonitoringMode: (MonitoringMode) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateVoiceSettings: (VoiceSettings) -> Unit,
    onUpdateEnvPrefs: (EnvironmentPreferences) -> Unit,
    onUpdateNotificationPrefs: (NotificationPreferences) -> Unit,
    onScanBluetooth: () -> Unit,
    onConnectBluetooth: (BluetoothDeviceInfo) -> Unit,
    onDisconnectBluetooth: () -> Unit,
    onOpenRoutineScreen: () -> Unit,
    onOpenSafetyCheckIn: () -> Unit,
    onOpenDemoSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingProfile by remember { mutableStateOf(false) }
    var nameDraft by remember(state.userProfile.name) { mutableStateOf(state.userProfile.name) }
    var caregiverNameDraft by remember(state.userProfile.caregiverName) { mutableStateOf(state.userProfile.caregiverName) }
    var caregiverPhoneDraft by remember(state.userProfile.caregiverPhone) { mutableStateOf(state.userProfile.caregiverPhone) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Settings & Care Hub",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // User Profile & Caregiver Details
        SettingsSectionCard(title = "User Profile & Caregiver", icon = Icons.Filled.Person) {
            if (editingProfile) {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = caregiverNameDraft,
                    onValueChange = { caregiverNameDraft = it },
                    label = { Text("Caregiver Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = caregiverPhoneDraft,
                    onValueChange = { caregiverPhoneDraft = it },
                    label = { Text("Caregiver Phone") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { editingProfile = false },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            onUpdateProfile(
                                state.userProfile.copy(
                                    name = nameDraft.ifBlank { state.userProfile.name },
                                    caregiverName = caregiverNameDraft.ifBlank { state.userProfile.caregiverName },
                                    caregiverPhone = caregiverPhoneDraft.ifBlank { state.userProfile.caregiverPhone }
                                )
                            )
                            editingProfile = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("settings_save_profile")
                    ) {
                        Text("Save")
                    }
                }
            } else {
                Text(
                    text = "${state.userProfile.name} • Age ${state.userProfile.age}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Caregiver: ${state.userProfile.caregiverName} (${state.userProfile.caregiverPhone})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { editingProfile = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_edit_profile")
                    ) {
                        Text("Edit Profile & Caregiver")
                    }
                    OutlinedButton(
                        onClick = onOpenRoutineScreen,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Routine")
                    }
                }
            }
        }

        // Bluetooth Device Management (ESP32 BUJJI)
        SettingsSectionCard(title = "ESP32 Bluetooth Management", icon = Icons.Filled.Bluetooth) {
            StatusConnectionPill(state.bluetoothState, state.connectedDevice)
            Button(
                onClick = onScanBluetooth,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("settings_bt_scan"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.BluetoothSearching, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (state.bluetoothState == BluetoothConnectionState.SCANNING) "Scanning..."
                    else "Scan ESP32 Devices"
                )
            }
            state.availableDevices.filter { it.isBujjiHub }.forEach { device ->
                val isConnected = state.connectedDevice?.id == device.id &&
                    state.bluetoothState == BluetoothConnectionState.CONNECTED
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(device.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "${device.address} • Battery ${device.batteryPercent}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isConnected) {
                        OutlinedButton(
                            onClick = onDisconnectBluetooth,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Disconnect") }
                    } else {
                        Button(
                            onClick = { onConnectBluetooth(device) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Connect") }
                    }
                }
            }
        }

        // Language & Dark Mode
        SettingsSectionCard(title = "Language & Appearance", icon = Icons.Filled.Translate) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = state.userProfile.language == lang,
                        onClick = { onUpdateLanguage(lang) },
                        label = { Text("${lang.displayName} (${lang.nativeLabel})") },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("settings_lang_${lang.code}")
                    )
                }
            }
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Dark Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Soothing low-glare theme for evening use",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = state.darkModeEnabled,
                    onCheckedChange = onToggleDarkMode,
                    modifier = Modifier.testTag("settings_dark_mode_switch")
                )
            }
        }

        // Monitoring Mode & Schedule
        SettingsSectionCard(title = "Monitoring Mode & Schedule", icon = Icons.Filled.Schedule) {
            Text(
                text = "Monitoring interval is fixed at 30 minutes (48 cycles/day) to match ESP32 sensor cycles.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            MonitoringMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = state.monitoringMode == mode,
                        onClick = { onSelectMonitoringMode(mode) }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            HorizontalDivider()
            Text(
                text = "Daily Health Reminder: ${state.userProfile.dailyHealthReminderTime}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Sleep Schedule: ${state.userProfile.sleepingTime} – ${state.userProfile.wakeUpTime}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Voice Assistant Settings
        SettingsSectionCard(title = "Voice Assistant Settings", icon = Icons.Filled.RecordVoiceOver) {
            SettingsToggleRow(
                label = "Voice Assistant Enabled",
                checked = state.voiceSettings.voiceAssistantEnabled,
                onCheckedChange = {
                    onUpdateVoiceSettings(state.voiceSettings.copy(voiceAssistantEnabled = it))
                }
            )
            Text(
                text = "Voice Speed: ${String.format("%.1fx", state.voiceSettings.speechSpeed)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Slider(
                value = state.voiceSettings.speechSpeed,
                onValueChange = {
                    onUpdateVoiceSettings(state.voiceSettings.copy(speechSpeed = it))
                },
                valueRange = 0.6f..1.4f
            )
            Text(
                text = "Voice Volume: ${(state.voiceSettings.voiceVolume * 100).roundToInt()}%",
                style = MaterialTheme.typography.bodyMedium
            )
            Slider(
                value = state.voiceSettings.voiceVolume,
                onValueChange = {
                    onUpdateVoiceSettings(state.voiceSettings.copy(voiceVolume = it))
                },
                valueRange = 0.2f..1.0f
            )
        }

        // Temperature & Notification Preferences
        SettingsSectionCard(title = "Temperature & Notifications", icon = Icons.Filled.Tune) {
            Text(
                text = "Preferred Comfort Temperature: ${state.envPreferences.minComfortTempC.toInt()}°C – ${state.envPreferences.maxComfortTempC.toInt()}°C",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = state.envPreferences.maxComfortTempC,
                onValueChange = {
                    onUpdateEnvPrefs(state.envPreferences.copy(maxComfortTempC = it.roundToInt().toFloat()))
                },
                valueRange = 24f..32f
            )
            HorizontalDivider()
            SettingsToggleRow(
                label = "Health Check Reminders",
                checked = state.notificationPrefs.healthReminders,
                onCheckedChange = {
                    onUpdateNotificationPrefs(state.notificationPrefs.copy(healthReminders = it))
                }
            )
            SettingsToggleRow(
                label = "Movement Check-Ins",
                checked = state.notificationPrefs.movementCheckIns,
                onCheckedChange = {
                    onUpdateNotificationPrefs(state.notificationPrefs.copy(movementCheckIns = it))
                }
            )
            SettingsToggleRow(
                label = "Temperature & Light Warnings",
                checked = state.notificationPrefs.temperatureWarnings,
                onCheckedChange = {
                    onUpdateNotificationPrefs(state.notificationPrefs.copy(temperatureWarnings = it))
                }
            )
        }

        // Privacy & Demonstration Tools
        SettingsSectionCard(title = "Privacy & Prototype Tools", icon = Icons.Filled.Shield) {
            Text(
                text = "BUJJI uses non-camera environmental sensors (PIR, Thermistor, RGB Light) and keeps prototype data local on device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onOpenDemoSheet,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_open_demo")
                ) {
                    Text("Demo Scenarios")
                }
                OutlinedButton(
                    onClick = onOpenSafetyCheckIn,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_preview_safety")
                ) {
                    Text("Test Check-In")
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
