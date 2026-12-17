package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HealthMeasurementPhase {
    IDLE,
    PLACE_FINGER,
    MEASURING,
    RESULT
}

enum class ActivityFilter(val label: String) {
    DAILY("Daily (48 Cycles)"),
    WEEKLY("Weekly Overview")
}

data class BujjiUiState(
    val isSplashComplete: Boolean = false,
    val isOnboardingComplete: Boolean = false,
    val userProfile: UserProfile = UserProfile(),
    val monitoringMode: MonitoringMode = MonitoringMode.ACTIVE,
    val darkModeEnabled: Boolean = false,
    val voiceSettings: VoiceSettings = VoiceSettings(),
    val envPreferences: EnvironmentPreferences = EnvironmentPreferences(),
    val notificationPrefs: NotificationPreferences = NotificationPreferences(),

    // Bluetooth simulation
    val bluetoothState: BluetoothConnectionState = BluetoothConnectionState.DISCONNECTED,
    val availableDevices: List<BluetoothDeviceInfo> = emptyList(),
    val connectedDevice: BluetoothDeviceInfo? = null,

    // Sensors & Activity
    val sensorSnapshot: SensorSnapshot,
    val activeDemoScenario: DemoScenario = DemoScenario.NORMAL_MORNING,
    val dailyCycles: List<CycleReading> = emptyList(),
    val selectedDayOffset: Int = 0, // 0 = Today, 1 = Yesterday, 2 = 2 Days Ago
    val activityFilter: ActivityFilter = ActivityFilter.DAILY,

    // Health
    val weeklyHealth: List<WeeklyHealthPoint> = emptyList(),
    val healthMeasurements: List<HealthMeasurement> = emptyList(),
    val measurementPhase: HealthMeasurementPhase = HealthMeasurementPhase.IDLE,
    val measurementProgress: Float = 0f,
    val pendingMeasurement: HealthMeasurement? = null,

    // AI Assistant Chat
    val chatMessages: List<ChatMessage> = emptyList(),
    val assistantMood: BujjiMood = BujjiMood.HAPPY,
    val isAssistantListening: Boolean = false,
    val isAssistantSpeaking: Boolean = false,
    val speakingMessageId: String? = null,

    // Routine & Feedback
    val routineSuggestions: List<RoutineSuggestion> = emptyList(),
    val userResponseHistory: List<UserResponseHistoryItem> = emptyList(),
    val lastFeedbackConfirmation: String? = null,

    // Notifications
    val notifications: List<BujjiNotification> = emptyList(),

    // Safety & SOS Overlays
    val showSafetyCheckIn: Boolean = false,
    val showCaregiverAlert: Boolean = false,
    val caregiverAlertReason: String = "",
    val showSosDialog: Boolean = false,
    val sosSent: Boolean = false,
    val showDemoSheet: Boolean = false
) {
    val unreadNotificationCount: Int
        get() = notifications.count { it.isUnread }

    val homeBujjiMood: BujjiMood
        get() = when {
            isAssistantListening -> BujjiMood.LISTENING
            isAssistantSpeaking -> BujjiMood.SPEAKING
            sensorSnapshot.penaltyStage.cyclesWithoutMotion >= 2 -> BujjiMood.CONCERNED
            sensorSnapshot.tempStatus == RoomTempStatus.HOT -> BujjiMood.CONCERNED
            monitoringMode == MonitoringMode.SLEEP || monitoringMode == MonitoringMode.REST -> BujjiMood.IDLE
            else -> BujjiMood.HAPPY
        }
}

class BujjiViewModel(
    private val repository: SensorDataRepository = MockSensorDataRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<BujjiUiState> = _uiState.asStateFlow()

    private var measurementJob: Job? = null
    private var voiceJob: Job? = null

    init {
        startCountdownTicker()
    }

    private fun createInitialState(): BujjiUiState {
        val initialProfile = UserProfile()
        val initialSnapshot = repository.getSnapshotForScenario(
            DemoScenario.NORMAL_MORNING,
            MonitoringMode.ACTIVE
        )
        val devices = repository.getInitialDevices()
        return BujjiUiState(
            userProfile = initialProfile,
            availableDevices = devices,
            connectedDevice = devices.firstOrNull { it.isBujjiHub },
            bluetoothState = BluetoothConnectionState.CONNECTED,
            sensorSnapshot = initialSnapshot,
            dailyCycles = repository.generateDailyCycles(0),
            weeklyHealth = repository.getWeeklyHealthHistory(),
            healthMeasurements = repository.getInitialHealthMeasurements(),
            chatMessages = listOf(
                ChatMessage(
                    id = "c-welcome",
                    sender = ChatSender.BUJJI,
                    text = "Hello ${initialProfile.name.split(" ").first()}! I'm BUJJI, your personal care companion. Your room is comfortable at 25.0°C and your last SpO2 was 98%. How can I help you today?",
                    timestamp = "10:30 AM"
                )
            ),
            routineSuggestions = repository.getInitialRoutineSuggestions(),
            userResponseHistory = repository.getInitialUserResponseHistory(),
            notifications = repository.getInitialNotifications()
        )
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    if (state.bluetoothState != BluetoothConnectionState.CONNECTED) {
                        state
                    } else {
                        val currentSec = state.sensorSnapshot.secondsToNextUpdate
                        val nextSec = if (currentSec > 1) currentSec - 1 else 1800
                        state.copy(
                            sensorSnapshot = state.sensorSnapshot.copy(
                                secondsToNextUpdate = nextSec
                            )
                        )
                    }
                }
            }
        }
    }

    fun markSplashComplete() {
        _uiState.update { it.copy(isSplashComplete = true) }
    }

    fun completeOnboarding(
        profile: UserProfile,
        connectedHub: BluetoothDeviceInfo?
    ) {
        _uiState.update { state ->
            val firstName = profile.name.trim().ifEmpty { "Friend" }.split(" ").first()
            state.copy(
                isOnboardingComplete = true,
                userProfile = profile,
                connectedDevice = connectedHub ?: state.connectedDevice,
                bluetoothState = if (connectedHub != null || state.connectedDevice != null) {
                    BluetoothConnectionState.CONNECTED
                } else {
                    BluetoothConnectionState.DISCONNECTED
                },
                chatMessages = listOf(
                    ChatMessage(
                        id = "c-welcome-onboard",
                        sender = ChatSender.BUJJI,
                        text = localizedGreetingWelcome(profile.language, firstName),
                        timestamp = "Just now"
                    )
                )
            )
        }
    }

    private fun localizedGreetingWelcome(language: AppLanguage, firstName: String): String =
        when (language) {
            AppLanguage.ENGLISH -> "Hello $firstName! Welcome home. I'm connected and watching over your room comfort and daily wellness."
            AppLanguage.TELUGU -> "నమస్కారం $firstName! నేను మీ BUJJI. మీ గది ఉష్ణోగ్రత మరియు ఆరోగ్యాన్ని గమనిస్తున్నాను."
            AppLanguage.HINDI -> "नमस्ते $firstName! मैं आपका BUJJI हूँ। मैं आपके कमरे और स्वास्थ्य की देखभाल के लिए तैयार हूँ।"
        }

    fun scanBluetoothDevices() {
        viewModelScope.launch {
            _uiState.update { it.copy(bluetoothState = BluetoothConnectionState.SCANNING) }
            delay(1400L)
            val devices = repository.getInitialDevices()
            _uiState.update { state ->
                val stillConnected = state.connectedDevice != null
                state.copy(
                    availableDevices = devices,
                    bluetoothState = if (stillConnected) {
                        BluetoothConnectionState.CONNECTED
                    } else {
                        BluetoothConnectionState.DISCONNECTED
                    }
                )
            }
        }
    }

    fun connectBluetoothDevice(device: BluetoothDeviceInfo) {
        viewModelScope.launch {
            _uiState.update { it.copy(bluetoothState = BluetoothConnectionState.CONNECTING) }
            delay(900L)
            _uiState.update {
                it.copy(
                    connectedDevice = device,
                    bluetoothState = BluetoothConnectionState.CONNECTED,
                    sensorSnapshot = if (it.activeDemoScenario == DemoScenario.BT_DISCONNECTED) {
                        repository.getSnapshotForScenario(DemoScenario.NORMAL_MORNING, it.monitoringMode)
                    } else {
                        it.sensorSnapshot
                    },
                    activeDemoScenario = if (it.activeDemoScenario == DemoScenario.BT_DISCONNECTED) {
                        DemoScenario.NORMAL_MORNING
                    } else {
                        it.activeDemoScenario
                    }
                )
            }
        }
    }

    fun disconnectBluetoothDevice() {
        _uiState.update {
            it.copy(
                connectedDevice = null,
                bluetoothState = BluetoothConnectionState.DISCONNECTED,
                notifications = listOf(
                    BujjiNotification(
                        id = "n-bt-${System.currentTimeMillis()}",
                        category = NotificationCategory.BLUETOOTH_DISCONNECTION,
                        title = "ESP32 Hub Disconnected",
                        message = "Bluetooth link to BUJJI sensor hub was disconnected. Tap Settings to reconnect.",
                        timestamp = "Just now",
                        isUnread = true
                    )
                ) + it.notifications
            )
        }
    }

    fun setMonitoringMode(mode: MonitoringMode) {
        _uiState.update { it.copy(monitoringMode = mode) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        _uiState.update { it.copy(darkModeEnabled = enabled) }
    }

    fun updateLanguage(language: AppLanguage) {
        _uiState.update { it.copy(userProfile = it.userProfile.copy(language = language)) }
    }

    fun updateUserProfile(profile: UserProfile) {
        _uiState.update { it.copy(userProfile = profile) }
    }

    fun updateVoiceSettings(settings: VoiceSettings) {
        _uiState.update { it.copy(voiceSettings = settings) }
    }

    fun updateEnvPreferences(prefs: EnvironmentPreferences) {
        _uiState.update { it.copy(envPreferences = prefs) }
    }

    fun updateNotificationPrefs(prefs: NotificationPreferences) {
        _uiState.update { it.copy(notificationPrefs = prefs) }
    }

    fun selectDayOffset(offset: Int) {
        _uiState.update {
            it.copy(
                selectedDayOffset = offset,
                dailyCycles = repository.generateDailyCycles(offset)
            )
        }
    }

    fun setActivityFilter(filter: ActivityFilter) {
        _uiState.update { it.copy(activityFilter = filter) }
    }

    fun simulateNextCycle() {
        _uiState.update { state ->
            val nextCyclesNoMotion = (state.sensorSnapshot.consecutiveNoMotionCycles + 1).coerceAtMost(4)
            val nextStage = InactivityPenaltyStage.entries.first { it.cyclesWithoutMotion == nextCyclesNoMotion }
            val updatedSnapshot = state.sensorSnapshot.copy(
                motionDetected = false,
                lastSensorUpdate = "Just now (30m cycle)",
                secondsToNextUpdate = 1800,
                consecutiveNoMotionCycles = nextCyclesNoMotion,
                penaltyStage = nextStage
            )
            state.copy(
                sensorSnapshot = updatedSnapshot,
                showSafetyCheckIn = nextCyclesNoMotion == 3,
                showCaregiverAlert = nextCyclesNoMotion >= 4,
                caregiverAlertReason = if (nextCyclesNoMotion >= 4) {
                    "4 consecutive 30-minute cycles without detected PIR motion and no user check-in response."
                } else {
                    state.caregiverAlertReason
                }
            )
        }
    }

    fun resetInactivityPenalty(userResponseLabel: String = "Motion Detected") {
        _uiState.update { state ->
            val newHistory = if (userResponseLabel != "Motion Detected") {
                listOf(
                    UserResponseHistoryItem(
                        id = "ur-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        prompt = "Safety Check-In",
                        userResponse = userResponseLabel
                    )
                ) + state.userResponseHistory
            } else {
                state.userResponseHistory
            }

            val updatedMode = when (userResponseLabel) {
                "I'm Resting" -> MonitoringMode.REST
                "I'm Going Outside" -> MonitoringMode.AWAY
                else -> state.monitoringMode
            }

            state.copy(
                monitoringMode = updatedMode,
                sensorSnapshot = state.sensorSnapshot.copy(
                    motionDetected = userResponseLabel == "Motion Detected" || userResponseLabel == "I'm Fine",
                    lastMotionTimestamp = "Just now • Confirmed",
                    consecutiveNoMotionCycles = 0,
                    penaltyStage = InactivityPenaltyStage.NORMAL
                ),
                userResponseHistory = newHistory,
                showSafetyCheckIn = false,
                showCaregiverAlert = false
            )
        }
    }

    fun applyDemoScenario(scenario: DemoScenario) {
        val snapshot = repository.getSnapshotForScenario(scenario, _uiState.value.monitoringMode)
        _uiState.update { state ->
            val newBtState = if (scenario == DemoScenario.BT_DISCONNECTED) {
                BluetoothConnectionState.DISCONNECTED
            } else {
                BluetoothConnectionState.CONNECTED
            }
            val btDevice = if (scenario == DemoScenario.BT_DISCONNECTED) {
                null
            } else {
                state.connectedDevice ?: state.availableDevices.firstOrNull { it.isBujjiHub }
            }
            state.copy(
                activeDemoScenario = scenario,
                sensorSnapshot = snapshot,
                bluetoothState = newBtState,
                connectedDevice = btDevice,
                showDemoSheet = false,
                showSafetyCheckIn = scenario == DemoScenario.SAFETY_WARNING,
                showCaregiverAlert = scenario == DemoScenario.CAREGIVER_ALERT,
                caregiverAlertReason = if (scenario == DemoScenario.CAREGIVER_ALERT) {
                    "4 consecutive 30-minute monitoring cycles elapsed without motion or response."
                } else {
                    ""
                }
            )
        }
    }

    fun setDemoSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showDemoSheet = visible) }
    }

    // Health Measurement Flow
    fun startHealthMeasurement() {
        measurementJob?.cancel()
        _uiState.update {
            it.copy(
                measurementPhase = HealthMeasurementPhase.PLACE_FINGER,
                measurementProgress = 0f,
                pendingMeasurement = null
            )
        }
    }

    fun confirmFingerPlacedAndMeasure() {
        measurementJob?.cancel()
        measurementJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    measurementPhase = HealthMeasurementPhase.MEASURING,
                    measurementProgress = 0f
                )
            }
            val steps = 30
            for (i in 1..steps) {
                delay(90L)
                _uiState.update { it.copy(measurementProgress = i / steps.toFloat()) }
            }
            val result = repository.simulateHealthMeasurement()
            _uiState.update {
                it.copy(
                    measurementPhase = HealthMeasurementPhase.RESULT,
                    measurementProgress = 1f,
                    pendingMeasurement = result
                )
            }
        }
    }

    fun savePendingMeasurement() {
        val pending = _uiState.value.pendingMeasurement ?: return
        _uiState.update { state ->
            state.copy(
                healthMeasurements = listOf(pending) + state.healthMeasurements,
                sensorSnapshot = state.sensorSnapshot.copy(
                    heartRateBpm = pending.heartRateBpm,
                    spo2Percent = pending.spo2Percent,
                    lastHealthTimestamp = "Today, Just now"
                ),
                measurementPhase = HealthMeasurementPhase.IDLE,
                pendingMeasurement = null
            )
        }
    }

    fun cancelHealthMeasurement() {
        measurementJob?.cancel()
        _uiState.update {
            it.copy(
                measurementPhase = HealthMeasurementPhase.IDLE,
                measurementProgress = 0f,
                pendingMeasurement = null
            )
        }
    }

    // Assistant Chat & Voice Simulation
    fun getSuggestedPrompts(): List<String> =
        repository.getSuggestedPrompts(_uiState.value.userProfile.language)

    fun sendChatMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        voiceJob?.cancel()
        voiceJob = viewModelScope.launch {
            val userMsg = ChatMessage(
                id = "u-${System.currentTimeMillis()}",
                sender = ChatSender.USER,
                text = trimmed,
                timestamp = "Now"
            )
            _uiState.update {
                it.copy(
                    chatMessages = it.chatMessages + userMsg,
                    assistantMood = BujjiMood.THINKING,
                    isAssistantListening = false,
                    isAssistantSpeaking = false
                )
            }
            delay(750L)
            val current = _uiState.value
            val (replyText, action) = repository.buildAssistantReply(
                query = trimmed,
                language = current.userProfile.language,
                snapshot = current.sensorSnapshot,
                mode = current.monitoringMode,
                profile = current.userProfile
            )

            val bujjiMsg = ChatMessage(
                id = "b-${System.currentTimeMillis()}",
                sender = ChatSender.BUJJI,
                text = replyText,
                timestamp = "Now",
                quickActionLabel = when (action) {
                    "SWITCH_SLEEP_MODE", "CAREGIVER_ALERT" -> null
                    else -> action
                }
            )

            _uiState.update { state ->
                var updatedMode = state.monitoringMode
                var triggerCaregiver = state.showCaregiverAlert
                var reason = state.caregiverAlertReason
                if (action == "SWITCH_SLEEP_MODE") {
                    updatedMode = MonitoringMode.SLEEP
                } else if (action == "CAREGIVER_ALERT") {
                    triggerCaregiver = true
                    reason = "Voice request to call caregiver ${state.userProfile.caregiverName}."
                }
                state.copy(
                    chatMessages = state.chatMessages + bujjiMsg,
                    monitoringMode = updatedMode,
                    showCaregiverAlert = triggerCaregiver,
                    caregiverAlertReason = reason,
                    assistantMood = BujjiMood.SPEAKING,
                    isAssistantSpeaking = true,
                    speakingMessageId = bujjiMsg.id
                )
            }
            delay(2200L)
            _uiState.update {
                it.copy(
                    assistantMood = BujjiMood.HAPPY,
                    isAssistantSpeaking = false,
                    speakingMessageId = null
                )
            }
        }
    }

    fun simulateVoiceInput(samplePhrase: String? = null) {
        voiceJob?.cancel()
        voiceJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAssistantListening = true,
                    isAssistantSpeaking = false,
                    assistantMood = BujjiMood.LISTENING
                )
            }
            delay(1500L)
            _uiState.update { it.copy(isAssistantListening = false) }
            val phrase = samplePhrase ?: getSuggestedPrompts().first()
            sendChatMessage(phrase)
        }
    }

    fun toggleSpeakMessage(messageId: String) {
        voiceJob?.cancel()
        if (_uiState.value.speakingMessageId == messageId && _uiState.value.isAssistantSpeaking) {
            _uiState.update {
                it.copy(
                    isAssistantSpeaking = false,
                    speakingMessageId = null,
                    assistantMood = BujjiMood.HAPPY
                )
            }
        } else {
            voiceJob = viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        isAssistantSpeaking = true,
                        speakingMessageId = messageId,
                        assistantMood = BujjiMood.SPEAKING
                    )
                }
                delay(2400L)
                _uiState.update {
                    it.copy(
                        isAssistantSpeaking = false,
                        speakingMessageId = null,
                        assistantMood = BujjiMood.HAPPY
                    )
                }
            }
        }
    }

    // Safety Check-In & Caregiver Alert & SOS
    fun openSafetyCheckIn() {
        _uiState.update { it.copy(showSafetyCheckIn = true) }
    }

    fun closeSafetyCheckIn() {
        _uiState.update { it.copy(showSafetyCheckIn = false) }
    }

    fun triggerCaregiverAlert(reason: String) {
        _uiState.update { state ->
            state.copy(
                showSafetyCheckIn = false,
                showCaregiverAlert = true,
                caregiverAlertReason = reason,
                notifications = listOf(
                    BujjiNotification(
                        id = "n-cg-${System.currentTimeMillis()}",
                        category = NotificationCategory.CAREGIVER_ALERT,
                        title = "Caregiver Alert Sent",
                        message = "Contacted ${state.userProfile.caregiverName}: $reason",
                        timestamp = "Just now",
                        isUnread = true
                    )
                ) + state.notifications
            )
        }
    }

    fun dismissCaregiverAlert() {
        _uiState.update {
            it.copy(
                showCaregiverAlert = false,
                sosSent = false
            )
        }
    }

    fun setSosDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showSosDialog = visible, sosSent = false) }
    }

    fun confirmSosEmergency() {
        _uiState.update { state ->
            state.copy(
                showSosDialog = false,
                sosSent = true,
                showCaregiverAlert = true,
                caregiverAlertReason = "Manual red SOS button pressed by ${state.userProfile.name}.",
                notifications = listOf(
                    BujjiNotification(
                        id = "n-sos-${System.currentTimeMillis()}",
                        category = NotificationCategory.CAREGIVER_ALERT,
                        title = "Emergency SOS Triggered",
                        message = "Urgent alert dispatched to ${state.userProfile.caregiverName} (${state.userProfile.caregiverPhone}).",
                        timestamp = "Just now",
                        isUnread = true
                    )
                ) + state.notifications
            )
        }
    }

    // Routine & Feedback
    fun respondToRoutineSuggestion(id: String, accept: Boolean) {
        _uiState.update { state ->
            val updated = state.routineSuggestions.map { s ->
                if (s.id == id) {
                    s.copy(
                        status = if (accept) SuggestionDecision.ACCEPTED else SuggestionDecision.REJECTED
                    )
                } else {
                    s
                }
            }
            val updatedMode = if (accept && id == "rs-1") MonitoringMode.REST else state.monitoringMode
            state.copy(
                routineSuggestions = updated,
                monitoringMode = updatedMode
            )
        }
    }

    fun submitRoutineFeedback(type: RoutineFeedbackType) {
        val confirmation = when (type) {
            RoutineFeedbackType.HELPFUL -> "Thank you! BUJJI will keep reinforcing helpful routines."
            RoutineFeedbackType.NOT_HELPFUL -> "Got it. BUJJI will refine its routine suggestions."
            RoutineFeedbackType.INCORRECT_ALERT -> "Noted! Alert sensitivity adjusted for your comfort."
            RoutineFeedbackType.CHANGE_REMINDER_TIME -> "Reminder update logged. You can fine-tune times in Settings."
        }
        _uiState.update { it.copy(lastFeedbackConfirmation = confirmation) }
    }

    // Notifications
    fun markNotificationRead(id: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { n ->
                    if (n.id == id) n.copy(isUnread = false) else n
                }
            )
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isUnread = false) }
            )
        }
    }
}
