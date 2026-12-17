package com.example.data

enum class AppLanguage(val displayName: String, val nativeLabel: String, val code: String) {
    ENGLISH("English", "English", "en"),
    TELUGU("Telugu", "తెలుగు", "te"),
    HINDI("Hindi", "हिन्दी", "hi")
}

enum class MonitoringMode(val title: String, val subtitle: String) {
    ACTIVE("Active Mode", "Standard 30-min activity & room checks"),
    SLEEP("Sleep Mode", "Quiet nighttime monitoring; motion alerts paused"),
    REST("Rest Mode", "Gentle afternoon rest observation"),
    AWAY("Away Mode", "Out-of-home pause; environment monitoring only")
}

enum class BujjiMood {
    IDLE,
    HAPPY,
    LISTENING,
    THINKING,
    SPEAKING,
    CONCERNED
}

enum class RoomTempStatus(val label: String) {
    COLD("Cold"),
    COMFORTABLE("Comfortable"),
    WARM("Warm"),
    HOT("Hot")
}

enum class RoomLightStatus(val label: String) {
    BRIGHT("Bright"),
    MODERATE("Moderate"),
    DARK("Dark")
}

enum class InactivityPenaltyStage(
    val cyclesWithoutMotion: Int,
    val title: String,
    val description: String
) {
    NORMAL(0, "Active & Normal", "Recent movement observed within expected cycle."),
    OBSERVATION(1, "Observation", "1 cycle without motion. Continuing quiet observation."),
    VOICE_CHECK_IN(2, "Voice Check-In", "2 consecutive cycles without motion. Gentle voice check-in."),
    WARNING(3, "Warning Status", "3 consecutive cycles without motion. Interactive check-in required."),
    CAREGIVER_ALERT(4, "Caregiver Contact", "4 consecutive cycles unanswered. Caregiver alert triggered.")
}

data class BluetoothDeviceInfo(
    val id: String,
    val name: String,
    val address: String,
    val signalStrengthDbm: Int,
    val isBujjiHub: Boolean,
    val batteryPercent: Int = 92
)

enum class BluetoothConnectionState {
    DISCONNECTED,
    SCANNING,
    CONNECTING,
    CONNECTED
}

data class SensorSnapshot(
    val motionDetected: Boolean,
    val lastMotionTimestamp: String,
    val roomTemperatureCelsius: Float,
    val tempStatus: RoomTempStatus,
    val roomLightLux: Int,
    val lightStatus: RoomLightStatus,
    val heartRateBpm: Int,
    val spo2Percent: Int,
    val lastHealthTimestamp: String,
    val lastSensorUpdate: String,
    val secondsToNextUpdate: Int,
    val monitoringIntervalMinutes: Int = 30,
    val consecutiveNoMotionCycles: Int = 0,
    val penaltyStage: InactivityPenaltyStage = InactivityPenaltyStage.NORMAL
)

data class CycleReading(
    val cycleIndex: Int, // 0..47 for 48 cycles per day (every 30 mins)
    val timeLabel: String,
    val motionDetected: Boolean,
    val temperatureCelsius: Float,
    val lightLux: Int,
    val lightStatus: RoomLightStatus,
    val observationScore: Int // 0..4
)

data class HealthMeasurement(
    val id: String,
    val timestamp: String,
    val heartRateBpm: Int,
    val spo2Percent: Int,
    val qualityLabel: String,
    val isSimulatedExperimental: Boolean = true
)

data class WeeklyHealthPoint(
    val dayLabel: String,
    val avgHeartRate: Int,
    val avgSpo2: Int
)

enum class ChatSender { USER, BUJJI }

data class ChatMessage(
    val id: String,
    val sender: ChatSender,
    val text: String,
    val timestamp: String,
    val quickActionLabel: String? = null
)

data class RoutineSuggestion(
    val id: String,
    val title: String,
    val message: String,
    val suggestedAction: String,
    val status: SuggestionDecision = SuggestionDecision.PENDING
)

enum class SuggestionDecision { PENDING, ACCEPTED, REJECTED }

enum class RoutineFeedbackType(val label: String) {
    HELPFUL("Helpful"),
    NOT_HELPFUL("Not helpful"),
    INCORRECT_ALERT("Incorrect alert"),
    CHANGE_REMINDER_TIME("Change reminder time")
}

data class UserResponseHistoryItem(
    val id: String,
    val timestamp: String,
    val prompt: String,
    val userResponse: String
)

enum class NotificationCategory(val title: String) {
    HEALTH_REMINDER("Health Reminders"),
    MOVEMENT_CHECK_IN("Movement Check-Ins"),
    TEMPERATURE_WARNING("Temperature Warnings"),
    LIGHTING_SUGGESTION("Lighting Suggestions"),
    BLUETOOTH_DISCONNECTION("Bluetooth Status"),
    CAREGIVER_ALERT("Caregiver Alerts")
}

data class BujjiNotification(
    val id: String,
    val category: NotificationCategory,
    val title: String,
    val message: String,
    val timestamp: String,
    val isUnread: Boolean
)

data class UserProfile(
    val name: String = "Lakshmi Devi",
    val age: Int = 72,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val caregiverName: String = "Ananya Sharma",
    val caregiverPhone: String = "+91 98765 43210",
    val wakeUpTime: String = "06:30 AM",
    val sleepingTime: String = "09:45 PM",
    val dailyHealthReminderTime: String = "08:30 AM",
    val preferredRestTime: String = "02:00 PM"
)

data class VoiceSettings(
    val voiceAssistantEnabled: Boolean = true,
    val speechSpeed: Float = 0.9f, // Slightly slower for clarity
    val voiceVolume: Float = 0.85f,
    val autoSpeakCheckIns: Boolean = true
)

data class EnvironmentPreferences(
    val minComfortTempC: Float = 20f,
    val maxComfortTempC: Float = 27f,
    val lowLightAlertLux: Int = 40,
    val checkInCycleThreshold: Int = 4
)

data class NotificationPreferences(
    val healthReminders: Boolean = true,
    val movementCheckIns: Boolean = true,
    val temperatureWarnings: Boolean = true,
    val lightingSuggestions: Boolean = true,
    val caregiverAlerts: Boolean = true
)

enum class DemoScenario(val title: String, val description: String) {
    NORMAL_MORNING("Normal Morning", "Comfortable 25°C, bright room, active motion"),
    AFTERNOON_REST("Quiet Observation (1 Cycle)", "1 cycle without motion • Observation stage"),
    VOICE_CHECK_IN("Voice Check-In (2 Cycles)", "2 cycles without motion • BUJJI asks gently"),
    SAFETY_WARNING("Safety Check-In (3 Cycles)", "3 cycles without motion • Interactive check-in"),
    CAREGIVER_ALERT("Caregiver Alert (4 Cycles)", "4 unanswered cycles • Caregiver alert triggered"),
    WARM_ROOM("Warm Room Alert", "Room temperature rises to 31°C (Hot)"),
    DARK_EVENING("Dim Lighting Evening", "Low room light 18 lux • Suggest turning on lights"),
    BT_DISCONNECTED("ESP32 Disconnected", "Simulates BUJJI hub Bluetooth disconnect")
}
