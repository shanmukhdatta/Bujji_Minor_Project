package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.BottomNavTab
import com.example.ui.components.BujjiBottomBar
import com.example.ui.components.DemoModeBottomSheet
import com.example.ui.screens.*
import com.example.ui.theme.BujjiTheme
import com.example.ui.theme.StatusAlert
import com.example.viewmodel.BujjiViewModel

object BujjiRoutes {
    const val HOME = "home"
    const val HEALTH = "health"
    const val ASSISTANT = "assistant"
    const val ACTIVITY = "activity"
    const val SETTINGS = "settings"
    const val ROUTINE = "routine"
    const val NOTIFICATIONS = "notifications"
}

@Composable
fun BujjiApp(
    viewModel: BujjiViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BujjiTheme(darkTheme = state.darkModeEnabled) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            when {
                !state.isSplashComplete -> {
                    SplashScreen(
                        onFinished = { viewModel.markSplashComplete() }
                    )
                }

                !state.isOnboardingComplete -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 620.dp)
                    ) {
                        OnboardingScreen(
                            initialProfile = state.userProfile,
                            bluetoothState = state.bluetoothState,
                            availableDevices = state.availableDevices,
                            connectedDevice = state.connectedDevice,
                            onScanDevices = { viewModel.scanBluetoothDevices() },
                            onConnectDevice = { viewModel.connectBluetoothDevice(it) },
                            onDisconnectDevice = { viewModel.disconnectBluetoothDevice() },
                            onFinishOnboarding = { profile, device ->
                                viewModel.completeOnboarding(profile, device)
                            }
                        )
                    }
                }

                else -> {
                    MainAppScaffold(
                        state = state,
                        viewModel = viewModel
                    )
                }
            }

            // Full-Screen Interactive Safety Check-In Overlay
            AnimatedVisibility(
                visible = state.showSafetyCheckIn,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                SafetyCheckInScreen(
                    onResponseFine = { viewModel.resetInactivityPenalty("I'm Fine") },
                    onResponseResting = { viewModel.resetInactivityPenalty("I'm Resting") },
                    onResponseOutside = { viewModel.resetInactivityPenalty("I'm Going Outside") },
                    onResponseNeedHelp = {
                        viewModel.triggerCaregiverAlert("User pressed 'I Need Help' during safety check-in.")
                    },
                    onDismiss = { viewModel.closeSafetyCheckIn() }
                )
            }

            // Full-Screen Caregiver Alert Overlay
            AnimatedVisibility(
                visible = state.showCaregiverAlert,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                CaregiverAlertScreen(
                    profile = state.userProfile,
                    reason = state.caregiverAlertReason,
                    onCancelAlertImOkay = {
                        viewModel.dismissCaregiverAlert()
                        viewModel.resetInactivityPenalty("I'm Fine")
                    }
                )
            }

            // SOS Confirmation Dialog
            if (state.showSosDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.setSosDialogVisible(false) },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Sos,
                            contentDescription = "Emergency SOS",
                            tint = StatusAlert,
                            modifier = Modifier.size(36.dp)
                        )
                    },
                    title = {
                        Text(
                            text = "Alert ${state.userProfile.caregiverName}?",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = "This will immediately open the Caregiver Alert screen and simulate contacting ${state.userProfile.caregiverName} (${state.userProfile.caregiverPhone}).",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { viewModel.confirmSosEmergency() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusAlert,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sos_confirm_button")
                        ) {
                            Text("Send SOS Alert", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = { viewModel.setSosDialogVisible(false) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // Demonstration Mode Sheet
            if (state.showDemoSheet) {
                DemoModeBottomSheet(
                    activeScenario = state.activeDemoScenario,
                    onSelectScenario = { viewModel.applyDemoScenario(it) },
                    onSimulateNextCycle = { viewModel.simulateNextCycle() },
                    onDismiss = { viewModel.setDemoSheetVisible(false) }
                )
            }
        }
    }
}

@Composable
private fun MainAppScaffold(
    state: com.example.viewmodel.BujjiUiState,
    viewModel: BujjiViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BujjiRoutes.HOME

    fun navigateToTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showBottomBar = currentRoute in setOf(
        BujjiRoutes.HOME,
        BujjiRoutes.HEALTH,
        BujjiRoutes.ASSISTANT,
        BujjiRoutes.ACTIVITY,
        BujjiRoutes.SETTINGS
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .statusBarsPadding()
    ) {
        NavHost(
            navController = navController,
            startDestination = BujjiRoutes.HOME,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(BujjiRoutes.HOME) {
                HomeDashboardScreen(
                    state = state,
                    onOpenNotifications = { navController.navigate(BujjiRoutes.NOTIFICATIONS) },
                    onOpenDemoSheet = { viewModel.setDemoSheetVisible(true) },
                    onVoiceMicClick = {
                        navigateToTopLevel(BujjiRoutes.ASSISTANT)
                        viewModel.simulateVoiceInput()
                    },
                    onMeasureNowClick = {
                        navigateToTopLevel(BujjiRoutes.HEALTH)
                        viewModel.startHealthMeasurement()
                    },
                    onOpenActivity = { navigateToTopLevel(BujjiRoutes.ACTIVITY) },
                    onOpenHealth = { navigateToTopLevel(BujjiRoutes.HEALTH) },
                    onOpenRoutine = { navController.navigate(BujjiRoutes.ROUTINE) },
                    onOpenSafetyCheckIn = { viewModel.openSafetyCheckIn() },
                    onOpenSettings = { navigateToTopLevel(BujjiRoutes.SETTINGS) },
                    onSelectMode = { viewModel.setMonitoringMode(it) },
                    onSosClick = { viewModel.setSosDialogVisible(true) }
                )
            }

            composable(BujjiRoutes.HEALTH) {
                HealthMonitoringScreen(
                    state = state,
                    onStartMeasurement = { viewModel.startHealthMeasurement() },
                    onConfirmFingerPlaced = { viewModel.confirmFingerPlacedAndMeasure() },
                    onSaveMeasurement = { viewModel.savePendingMeasurement() },
                    onCancelMeasurement = { viewModel.cancelHealthMeasurement() }
                )
            }

            composable(BujjiRoutes.ASSISTANT) {
                BujjiAssistantScreen(
                    state = state,
                    suggestedPrompts = viewModel.getSuggestedPrompts(),
                    onLanguageChange = { viewModel.updateLanguage(it) },
                    onSendMessage = { viewModel.sendChatMessage(it) },
                    onMicClick = { viewModel.simulateVoiceInput() },
                    onToggleSpeakMessage = { viewModel.toggleSpeakMessage(it) },
                    onQuickActionClick = { actionLabel ->
                        when (actionLabel) {
                            "Open Health Check" -> {
                                navigateToTopLevel(BujjiRoutes.HEALTH)
                                viewModel.startHealthMeasurement()
                            }
                            "View Activity Timeline" -> navigateToTopLevel(BujjiRoutes.ACTIVITY)
                            "Safety Check-In" -> viewModel.openSafetyCheckIn()
                        }
                    }
                )
            }

            composable(BujjiRoutes.ACTIVITY) {
                ActivityMonitoringScreen(
                    state = state,
                    onSelectFilter = { viewModel.setActivityFilter(it) },
                    onSelectDayOffset = { viewModel.selectDayOffset(it) },
                    onSimulateNextCycle = { viewModel.simulateNextCycle() },
                    onResetPenaltyScore = { viewModel.resetInactivityPenalty("I'm Fine") },
                    onOpenSafetyCheckIn = { viewModel.openSafetyCheckIn() }
                )
            }

            composable(BujjiRoutes.SETTINGS) {
                SettingsScreen(
                    state = state,
                    onUpdateProfile = { viewModel.updateUserProfile(it) },
                    onUpdateLanguage = { viewModel.updateLanguage(it) },
                    onSelectMonitoringMode = { viewModel.setMonitoringMode(it) },
                    onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                    onUpdateVoiceSettings = { viewModel.updateVoiceSettings(it) },
                    onUpdateEnvPrefs = { viewModel.updateEnvPreferences(it) },
                    onUpdateNotificationPrefs = { viewModel.updateNotificationPrefs(it) },
                    onScanBluetooth = { viewModel.scanBluetoothDevices() },
                    onConnectBluetooth = { viewModel.connectBluetoothDevice(it) },
                    onDisconnectBluetooth = { viewModel.disconnectBluetoothDevice() },
                    onOpenRoutineScreen = { navController.navigate(BujjiRoutes.ROUTINE) },
                    onOpenSafetyCheckIn = { viewModel.openSafetyCheckIn() },
                    onOpenDemoSheet = { viewModel.setDemoSheetVisible(true) }
                )
            }

            composable(BujjiRoutes.ROUTINE) {
                RoutineFeedbackScreen(
                    state = state,
                    onRespondSuggestion = { id, accept ->
                        viewModel.respondToRoutineSuggestion(id, accept)
                    },
                    onSubmitFeedback = { viewModel.submitRoutineFeedback(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(BujjiRoutes.NOTIFICATIONS) {
                NotificationsScreen(
                    state = state,
                    onMarkRead = { viewModel.markNotificationRead(it) },
                    onMarkAllRead = { viewModel.markAllNotificationsRead() },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        if (showBottomBar) {
            BujjiBottomBar(
                currentRoute = when (currentRoute) {
                    BujjiRoutes.HOME -> BottomNavTab.HOME.route
                    BujjiRoutes.HEALTH -> BottomNavTab.HEALTH.route
                    BujjiRoutes.ASSISTANT -> BottomNavTab.BUJJI.route
                    BujjiRoutes.ACTIVITY -> BottomNavTab.ACTIVITY.route
                    BujjiRoutes.SETTINGS -> BottomNavTab.SETTINGS.route
                    else -> BottomNavTab.HOME.route
                },
                onNavigate = { route -> navigateToTopLevel(route) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
