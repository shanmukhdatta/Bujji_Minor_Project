package com.example.data

import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Abstraction layer for ESP32 sensor readings and hardware state.
 * Replace [MockSensorDataRepository] with a BLE GATT / Serial Bluetooth implementation
 * when integrating the physical BUJJI ESP32 hub.
 */
interface SensorDataRepository {
    fun getInitialDevices(): List<BluetoothDeviceInfo>
    fun getSnapshotForScenario(scenario: DemoScenario, mode: MonitoringMode): SensorSnapshot
    fun generateDailyCycles(dayOffset: Int): List<CycleReading>
    fun getWeeklyHealthHistory(): List<WeeklyHealthPoint>
    fun getInitialHealthMeasurements(): List<HealthMeasurement>
    fun simulateHealthMeasurement(): HealthMeasurement
    fun getInitialNotifications(): List<BujjiNotification>
    fun getInitialRoutineSuggestions(): List<RoutineSuggestion>
    fun getInitialUserResponseHistory(): List<UserResponseHistoryItem>
    fun getSuggestedPrompts(language: AppLanguage): List<String>
    fun buildAssistantReply(
        query: String,
        language: AppLanguage,
        snapshot: SensorSnapshot,
        mode: MonitoringMode,
        profile: UserProfile
    ): Pair<String, String?>
}

class MockSensorDataRepository : SensorDataRepository {

    override fun getInitialDevices(): List<BluetoothDeviceInfo> = listOf(
        BluetoothDeviceInfo(
            id = "esp32-bujji-01",
            name = "BUJJI",
            address = "A4:CF:12:8B:44:10",
            signalStrengthDbm = -46,
            isBujjiHub = true,
            batteryPercent = 94
        ),
        BluetoothDeviceInfo(
            id = "esp32-bujji-bed",
            name = "BUJJI Bedroom Node",
            address = "A4:CF:12:8B:49:22",
            signalStrengthDbm = -64,
            isBujjiHub = true,
            batteryPercent = 88
        ),
        BluetoothDeviceInfo(
            id = "other-watch-01",
            name = "Smart Band Lite",
            address = "C8:2B:96:14:02:9A",
            signalStrengthDbm = -79,
            isBujjiHub = false,
            batteryPercent = 71
        )
    )

    override fun getSnapshotForScenario(
        scenario: DemoScenario,
        mode: MonitoringMode
    ): SensorSnapshot {
        return when (scenario) {
            DemoScenario.NORMAL_MORNING -> SensorSnapshot(
                motionDetected = true,
                lastMotionTimestamp = "10:30 AM • Living Room",
                roomTemperatureCelsius = 25.0f,
                tempStatus = RoomTempStatus.COMFORTABLE,
                roomLightLux = 420,
                lightStatus = RoomLightStatus.BRIGHT,
                heartRateBpm = 74,
                spo2Percent = 98,
                lastHealthTimestamp = "Today, 08:35 AM",
                lastSensorUpdate = "10:30 AM",
                secondsToNextUpdate = 1140,
                consecutiveNoMotionCycles = 0,
                penaltyStage = InactivityPenaltyStage.NORMAL
            )
            DemoScenario.AFTERNOON_REST -> SensorSnapshot(
                motionDetected = false,
                lastMotionTimestamp = "02:00 PM (30m ago)",
                roomTemperatureCelsius = 24.5f,
                tempStatus = RoomTempStatus.COMFORTABLE,
                roomLightLux = 140,
                lightStatus = RoomLightStatus.MODERATE,
                heartRateBpm = 68,
                spo2Percent = 98,
                lastHealthTimestamp = "Today, 08:35 AM",
                lastSensorUpdate = "02:30 PM",
                secondsToNextUpdate = 1620,
                consecutiveNoMotionCycles = 1,
                penaltyStage = InactivityPenaltyStage.OBSERVATION
            )
            DemoScenario.VOICE_CHECK_IN -> SensorSnapshot(
                motionDetected = false,
                lastMotionTimestamp = "01:30 PM (1h ago)",
                roomTemperatureCelsius = 25.5f,
                tempStatus = RoomTempStatus.COMFORTABLE,
                roomLightLux = 180,
                lightStatus = RoomLightStatus.MODERATE,
                heartRateBpm = 70,
                spo2Percent = 97,
                lastHealthTimestamp = "Today, 08:35 AM",
                lastSensorUpdate = "02:30 PM",
                secondsToNextUpdate = 1490,
                consecutiveNoMotionCycles = 2,
                penaltyStage = InactivityPenaltyStage.VOICE_CHECK_IN
            )
            DemoScenario.SAFETY_WARNING -> SensorSnapshot(
                motionDetected = false,
                lastMotionTimestamp = "01:00 PM (1h 30m ago)",
                roomTemperatureCelsius = 26.0f,
                tempStatus = RoomTempStatus.COMFORTABLE,
                roomLightLux = 120,
                lightStatus = RoomLightStatus.MODERATE,
                heartRateBpm = 72,
                spo2Percent = 97,
                lastHealthTimestamp = "Today, 08:35 AM",
                lastSensorUpdate = "02:30 PM",
                secondsToNextUpdate = 1750,
                consecutiveNoMotionCycles = 3,
                penaltyStage = InactivityPenaltyStage.WARNING
            )
            DemoScenario.CAREGIVER_ALERT -> SensorSnapshot(
                motionDetected = false,
                lastMotionTimestamp = "12:30 PM (2h ago)",
                roomTemperatureCelsius = 26.5f,
                tempStatus = RoomTempStatus.COMFORTABLE,
                roomLightLux = 95,
                lightStatus = RoomLightStatus.MODERATE,
                heartRateBpm = 76,
                spo2Percent = 96,
                lastHealthTimestamp = "Today, 08:35 AM",
                lastSensorUpdate = "02:30 PM",
                secondsToNextUpdate = 1800,
                consecutiveNoMotionCycles = 4,
                penaltyStage = InactivityPenaltyStage.CAREGIVER_ALERT
            )
            DemoScenario.WARM_ROOM -> SensorSnapshot(
                motionDetected = true,
                lastMotionTimestamp = "03:00 PM • Just now",
                roomTemperatureCelsius = 31.2f,
                tempStatus = RoomTempStatus.HOT,
                roomLightLux = 480,
                lightStatus = RoomLightStatus.BRIGHT,
                heartRateBpm = 84,
                spo2Percent = 97,
                lastHealthTimestamp = "Today, 08:35 AM",
                lastSensorUpdate = "03:00 PM",
                secondsToNextUpdate = 1320,
                consecutiveNoMotionCycles = 0,
                penaltyStage = InactivityPenaltyStage.NORMAL
            )
            DemoScenario.DARK_EVENING -> SensorSnapshot(
                motionDetected = true,
                lastMotionTimestamp = "07:00 PM • Hallway",
                roomTemperatureCelsius = 23.0f,
                tempStatus = RoomTempStatus.COMFORTABLE,
                roomLightLux = 18,
                lightStatus = RoomLightStatus.DARK,
                heartRateBpm = 71,
                spo2Percent = 98,
                lastHealthTimestamp = "Today, 08:35 AM",
                lastSensorUpdate = "07:00 PM",
                secondsToNextUpdate = 920,
                consecutiveNoMotionCycles = 0,
                penaltyStage = InactivityPenaltyStage.NORMAL
            )
            DemoScenario.BT_DISCONNECTED -> SensorSnapshot(
                motionDetected = false,
                lastMotionTimestamp = "Last cached 10:00 AM",
                roomTemperatureCelsius = 24.8f,
                tempStatus = RoomTempStatus.COMFORTABLE,
                roomLightLux = 300,
                lightStatus = RoomLightStatus.MODERATE,
                heartRateBpm = 74,
                spo2Percent = 98,
                lastHealthTimestamp = "Today, 08:35 AM",
                lastSensorUpdate = "10:00 AM (Cached)",
                secondsToNextUpdate = 0,
                consecutiveNoMotionCycles = 0,
                penaltyStage = InactivityPenaltyStage.NORMAL
            )
        }
    }

    override fun generateDailyCycles(dayOffset: Int): List<CycleReading> {
        val seed = 2026 + dayOffset * 37
        val rng = Random(seed)
        return (0 until 48).map { index ->
            val hour = index / 2
            val minute = if (index % 2 == 0) 0 else 30
            val amPm = if (hour < 12) "AM" else "PM"
            val hour12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            val timeLabel = String.format("%02d:%02d %s", hour12, minute, amPm)

            val isSleepWindow = hour < 6 || hour >= 22
            val isAfternoonRest = hour in 14..15

            val motion = when {
                isSleepWindow -> rng.nextFloat() < 0.08f
                isAfternoonRest -> rng.nextFloat() < 0.25f
                else -> rng.nextFloat() < 0.78f
            }

            val baseTemp = when (hour) {
                in 0..5 -> 22.5f
                in 6..10 -> 24.0f
                in 11..16 -> 26.8f
                in 17..20 -> 25.2f
                else -> 23.4f
            }
            val temp = ((baseTemp + (rng.nextFloat() - 0.5f) * 1.6f) * 10f).roundToInt() / 10f

            val lux = when (hour) {
                in 0..5 -> rng.nextInt(5, 20)
                in 6..8 -> rng.nextInt(150, 320)
                in 9..16 -> rng.nextInt(320, 560)
                in 17..19 -> rng.nextInt(110, 260)
                else -> rng.nextInt(10, 45)
            }
            val lightStatus = when {
                lux >= 280 -> RoomLightStatus.BRIGHT
                lux >= 70 -> RoomLightStatus.MODERATE
                else -> RoomLightStatus.DARK
            }

            val obsScore = when {
                isSleepWindow -> 0
                motion -> 0
                isAfternoonRest -> rng.nextInt(1, 3)
                else -> rng.nextInt(1, 2)
            }

            CycleReading(
                cycleIndex = index,
                timeLabel = timeLabel,
                motionDetected = motion,
                temperatureCelsius = temp,
                lightLux = lux,
                lightStatus = lightStatus,
                observationScore = obsScore
            )
        }
    }

    override fun getWeeklyHealthHistory(): List<WeeklyHealthPoint> = listOf(
        WeeklyHealthPoint("Mon", 73, 98),
        WeeklyHealthPoint("Tue", 75, 97),
        WeeklyHealthPoint("Wed", 71, 98),
        WeeklyHealthPoint("Thu", 76, 99),
        WeeklyHealthPoint("Fri", 74, 98),
        WeeklyHealthPoint("Sat", 72, 97),
        WeeklyHealthPoint("Sun", 74, 98)
    )

    override fun getInitialHealthMeasurements(): List<HealthMeasurement> = listOf(
        HealthMeasurement("hm-1", "Today, 08:35 AM", 74, 98, "Optimal Signal"),
        HealthMeasurement("hm-2", "Yesterday, 08:40 AM", 72, 97, "Optimal Signal"),
        HealthMeasurement("hm-3", "2 days ago, 09:05 AM", 76, 98, "Good Signal"),
        HealthMeasurement("hm-4", "3 days ago, 08:30 AM", 71, 99, "Optimal Signal"),
        HealthMeasurement("hm-5", "4 days ago, 08:50 AM", 75, 98, "Good Signal")
    )

    override fun simulateHealthMeasurement(): HealthMeasurement {
        val bpm = Random.nextInt(68, 82)
        val spo2 = Random.nextInt(96, 100)
        return HealthMeasurement(
            id = "hm-${System.currentTimeMillis()}",
            timestamp = "Just now (Prototype)",
            heartRateBpm = bpm,
            spo2Percent = spo2,
            qualityLabel = "Strong Pulse Signal",
            isSimulatedExperimental = true
        )
    }

    override fun getInitialNotifications(): List<BujjiNotification> = listOf(
        BujjiNotification(
            id = "n-1",
            category = NotificationCategory.HEALTH_REMINDER,
            title = "Morning Health Check Completed",
            message = "Your SpO2 is 98% and heart rate is 74 BPM. Great steady reading!",
            timestamp = "08:35 AM",
            isUnread = true
        ),
        BujjiNotification(
            id = "n-2",
            category = NotificationCategory.MOVEMENT_CHECK_IN,
            title = "Friendly Movement Check-In",
            message = "Motion resumed in the living room. Penalty score stayed at 0.",
            timestamp = "10:30 AM",
            isUnread = true
        ),
        BujjiNotification(
            id = "n-3",
            category = NotificationCategory.LIGHTING_SUGGESTION,
            title = "Evening Lighting Tip",
            message = "Room lighting dropped below 40 lux yesterday at 7:00 PM. Turning on a lamp helps prevent trips.",
            timestamp = "Yesterday, 07:05 PM",
            isUnread = false
        ),
        BujjiNotification(
            id = "n-4",
            category = NotificationCategory.TEMPERATURE_WARNING,
            title = "Warm Afternoon Alert",
            message = "Living room thermistor reached 29.5°C briefly. Consider turning on the fan.",
            timestamp = "Yesterday, 03:15 PM",
            isUnread = false
        ),
        BujjiNotification(
            id = "n-5",
            category = NotificationCategory.BLUETOOTH_DISCONNECTION,
            title = "BUJJI Sensor Hub Reconnected",
            message = "ESP32 Bluetooth link stabilized with 94% hub battery.",
            timestamp = "2 days ago",
            isUnread = false
        ),
        BujjiNotification(
            id = "n-6",
            category = NotificationCategory.CAREGIVER_ALERT,
            title = "Weekly Care Summary Shared",
            message = "Ananya Sharma received your weekly routine comfort summary.",
            timestamp = "3 days ago",
            isUnread = false
        )
    )

    override fun getInitialRoutineSuggestions(): List<RoutineSuggestion> = listOf(
        RoutineSuggestion(
            id = "rs-1",
            title = "Automatic Afternoon Rest Mode",
            message = "I noticed that you usually rest at 2:00 PM. Would you like me to enable Rest Mode automatically?",
            suggestedAction = "Enable Rest Mode at 2:00 PM"
        ),
        RoutineSuggestion(
            id = "rs-2",
            title = "Evening Lamp Reminder",
            message = "Room brightness drops around 6:45 PM. Should I remind you gently to turn on the hallway light?",
            suggestedAction = "Remind at 6:45 PM"
        )
    )

    override fun getInitialUserResponseHistory(): List<UserResponseHistoryItem> = listOf(
        UserResponseHistoryItem("ur-1", "Yesterday, 02:30 PM", "Afternoon Motion Check-In", "I'm Resting"),
        UserResponseHistoryItem("ur-2", "2 days ago, 04:00 PM", "Garden Walk Check-In", "I'm Going Outside"),
        UserResponseHistoryItem("ur-3", "3 days ago, 11:00 AM", "Quiet Reading Check-In", "I'm Fine")
    )

    override fun getSuggestedPrompts(language: AppLanguage): List<String> = when (language) {
        AppLanguage.ENGLISH -> listOf(
            "How is my room temperature?",
            "What is my oxygen level?",
            "Show my daily activity.",
            "I am going to sleep.",
            "I am feeling uncomfortable.",
            "Call my caregiver."
        )
        AppLanguage.TELUGU -> listOf(
            "నా గది ఉష్ణోగ్రత ఎలా ఉంది?",
            "నా ఆక్సిజన్ స్థాయి ఎంత?",
            "నా రోజువారీ యాక్టివిటీ చూపించు.",
            "నేను నిద్రపోతున్నాను.",
            "నాకు కొంచెం అసౌకర్యంగా ఉంది.",
            "నా కేర్‌గివర్‌కు కాల్ చేయండి."
        )
        AppLanguage.HINDI -> listOf(
            "मेरे कमरे का तापमान कैसा है?",
            "मेरा ऑक्सीजन स्तर क्या है?",
            "मेरी दैनिक गतिविधि दिखाओ।",
            "मैं सोने जा रहा हूँ।",
            "मुझे असहज महसूस हो रहा है।",
            "मेरे केयरगिवर को कॉल करें।"
        )
    }

    override fun buildAssistantReply(
        query: String,
        language: AppLanguage,
        snapshot: SensorSnapshot,
        mode: MonitoringMode,
        profile: UserProfile
    ): Pair<String, String?> {
        val q = query.lowercase()
        val temp = "${snapshot.roomTemperatureCelsius}°C (${snapshot.tempStatus.label})"
        val spo2 = "${snapshot.spo2Percent}%"
        val bpm = "${snapshot.heartRateBpm} BPM"

        return when {
            q.contains("temp") || q.contains("ఉష్ణోగ్రత") || q.contains("तापमान") -> {
                val msg = when (language) {
                    AppLanguage.ENGLISH -> "Your room temperature is currently $temp, measured by the ESP32 thermistor sensor. ${
                        if (snapshot.roomTemperatureCelsius > 28f) "It feels a bit warm—would you like a fan reminder?" else "Everything feels pleasant and cozy."
                    }"
                    AppLanguage.TELUGU -> "ప్రస్తుతం మీ గది ఉష్ణోగ్రత ${snapshot.roomTemperatureCelsius}°C గా ఉంది. గది వాతావరణం సౌకర్యవంతంగా ఉంది."
                    AppLanguage.HINDI -> "अभी आपके कमरे का तापमान ${snapshot.roomTemperatureCelsius}°C है। कमरा आरामदायक स्थिति में है।"
                }
                msg to null
            }

            q.contains("oxygen") || q.contains("spo2") || q.contains("ఆక్సిజన్") || q.contains("ऑक्सीजन") -> {
                val msg = when (language) {
                    AppLanguage.ENGLISH -> "Your last prototype SpO2 reading was $spo2 with a heart rate of $bpm (${snapshot.lastHealthTimestamp}). Would you like to take a fresh reading now?"
                    AppLanguage.TELUGU -> "మీ చివరి SpO2 స్థాయి $spo2 మరియు హృదయ స్పందన $bpm. మీరు మళ్లీ కొలవాలనుకుంటున్నారా?"
                    AppLanguage.HINDI -> "आपका पिछला SpO2 स्तर $spo2 और हृदय गति $bpm थी। क्या आप अभी नई जांच करना चाहेंगे?"
                }
                msg to "Open Health Check"
            }

            q.contains("activity") || q.contains("యాక్టివిటీ") || q.contains("गतिविधि") -> {
                val msg = when (language) {
                    AppLanguage.ENGLISH -> "You're currently in ${mode.title}. Last PIR motion was ${snapshot.lastMotionTimestamp}, and your observation score is ${snapshot.consecutiveNoMotionCycles}/4."
                    AppLanguage.TELUGU -> "మీరు ప్రస్తుతం ${mode.title} లో ఉన్నారు. చివరి కదలిక ${snapshot.lastMotionTimestamp} వద్ద గుర్తించబడింది."
                    AppLanguage.HINDI -> "आप अभी ${mode.title} में हैं। अंतिम गतिविधि ${snapshot.lastMotionTimestamp} पर दर्ज की गई थी।"
                }
                msg to "View Activity Timeline"
            }

            q.contains("sleep") || q.contains("నిద్ర") || q.contains("सोने") -> {
                val msg = when (language) {
                    AppLanguage.ENGLISH -> "Goodnight, ${profile.name.split(" ").first()}! I've switched to Sleep Mode so you can rest peacefully without routine motion alerts."
                    AppLanguage.TELUGU -> "శుభరాత్రి! మీరు ప్రశాంతంగా విశ్రాంతి తీసుకోవడానికి నేను స్లీప్ మోడ్‌ని ఆన్ చేశాను."
                    AppLanguage.HINDI -> "शुभ रात्रि! मैंने स्लीप मोड चालू कर दिया है ताकि आप आराम से सो सकें।"
                }
                msg to "SWITCH_SLEEP_MODE"
            }

            q.contains("uncomfortable") || q.contains("అసౌకర్యం") || q.contains("असहज") -> {
                val msg = when (language) {
                    AppLanguage.ENGLISH -> "I'm right here with you. Let's take a slow breath together. Would you like to check your heart rate and SpO2, or should I alert ${profile.caregiverName}?"
                    AppLanguage.TELUGU -> "నేను మీతోనే ఉన్నాను. దయచేసి ప్రశాంతంగా ఊపిరి తీసుకోండి. మీ హెల్త్ చెక్ చేయాలా లేక ${profile.caregiverName} గారికి తెలియజేయాలా?"
                    AppLanguage.HINDI -> "मैं आपके साथ हूँ। कृपया शांत होकर गहरी सांस लें। क्या हम आपकी जांच करें या ${profile.caregiverName} को सूचित करें?"
                }
                msg to "Safety Check-In"
            }

            q.contains("caregiver") || q.contains("call") || q.contains("కేర్") || q.contains("केयरगिवर") -> {
                val msg = when (language) {
                    AppLanguage.ENGLISH -> "Preparing to contact ${profile.caregiverName} (${profile.caregiverPhone}). Opening the Caregiver Alert screen now."
                    AppLanguage.TELUGU -> "${profile.caregiverName} గారిని సంప్రదించడానికి సిద్ధమవుతున్నాను. అలర్ట్ స్క్రీన్ తెరుస్తున్నాను."
                    AppLanguage.HINDI -> "${profile.caregiverName} से संपर्क करने की तैयारी कर रहा हूँ। अलर्ट स्क्रीन खोल रहा हूँ।"
                }
                msg to "CAREGIVER_ALERT"
            }

            else -> {
                val msg = when (language) {
                    AppLanguage.ENGLISH -> "I'm listening! Your room is ${snapshot.roomTemperatureCelsius}°C (${snapshot.tempStatus.label}), lighting is ${snapshot.lightStatus.label}, and your last SpO2 was ${snapshot.spo2Percent}%. How can I help?"
                    AppLanguage.TELUGU -> "నేను వింటున్నాను! మీ గది ఉష్ణోగ్రత ${snapshot.roomTemperatureCelsius}°C, SpO2 ${snapshot.spo2Percent}% గా ఉంది. నేను మీకు ఎలా సహాయం చేయగలను?"
                    AppLanguage.HINDI -> "मैं सुन रहा हूँ! कमरे का तापमान ${snapshot.roomTemperatureCelsius}°C और SpO2 ${snapshot.spo2Percent}% है। मैं आपकी क्या मदद कर सकता हूँ?"
                }
                msg to null
            }
        }
    }
}
