# BUJJI – Your Personal Care Assistant

**Always here for you.**

BUJJI is a modern, elderly-friendly Android healthcare companion built with **Kotlin**, **Jetpack Compose**, and **Material Design 3**. It helps older adults and their caregivers monitor daily activity, room environment, and basic health check-ins through an approachable, animated AI robot companion.

> **Prototype Note:** This repository contains the interactive Android frontend prototype using simulated ESP32 sensor data (`MockSensorDataRepository`), ready for future hardware Bluetooth, Android `SpeechRecognizer` / `TextToSpeech`, and routine-learning integration.

---

## Download & Install the Android App (APK)

### Option 1: Download Directly from This Repository
1. Click the APK link below:
   👉 **[Download BUJJI Android App (`app-debug.apk`)](./.build-outputs/app-debug.apk)**
2. On the GitHub file page, click **View raw** (or the **Download** icon) to download `app-debug.apk` to your Android phone.
3. Open the downloaded `.apk` file on your Android device (allow **Install from unknown sources** when prompted) and launch **BUJJI**.

### Option 2: Direct One-Click Release Link (Recommended for Sharing)
If you want people to download the app in a single click directly from the README:
1. Push this project to your GitHub repository.
2. Go to **Releases → Draft a new release** on GitHub, create tag `v1.0.0`, and attach `.build-outputs/app-debug.apk`.
3. Replace `<YOUR_GITHUB_USERNAME>` and `<YOUR_REPO_NAME>` below with your repository details:
   ```markdown
   https://github.com/<YOUR_GITHUB_USERNAME>/<YOUR_REPO_NAME>/releases/latest/download/app-debug.apk
   ```

---

## Key Features & Screens

1. **Splash Screen** – Animated BUJJI companion, app logo, and *"Always here for you"* tagline.
2. **Guided Onboarding & Bluetooth Setup** – Collects user profile, language (`English`, `తెలుగు`, `हिन्दी`), caregiver contact, daily schedule, and simulated ESP32 Bluetooth pairing with the **BUJJI** hub.
3. **Home Dashboard** – Time-aware greeting, animated BUJJI character with voice waveform, 4 sensor cards (PIR Movement, Thermistor Temperature, TCS34725 Room Lighting, SpO2 & Heart Rate), 30-minute cycle countdown, monitoring mode chips, and a permanent red **SOS** button.
4. **Health Monitoring** – Animated heartbeat card, SpO2 progress ring, interactive *"Place your finger on the sensor"* measurement simulation, weekly HR/SpO2 graphs, and measurement history *(experimental prototype values)*.
5. **Activity Monitoring** – 48 daily monitoring cycles (every 30 minutes), temperature & lighting graphs, date/period filters, and a **4-stage inactivity observation indicator** (`Observation` → `Voice Check-In` → `Warning` → `Caregiver Alert`).
6. **BUJJI AI Assistant** – Dedicated conversational screen with animated Listening / Thinking / Speaking states, audio waveform, speaker button, and multilingual prompts in English, Telugu, and Hindi.
7. **Safety Check-In & Caregiver Alert** – Concerned BUJJI full-screen check-in with large color-coded buttons (*I'm Fine*, *I'm Resting*, *I'm Going Outside*, *I Need Help*), voice response, and simulated caregiver alert screen.
8. **Daily Routine & Feedback** – Schedule overview, adaptive routine suggestions (*Accept* / *Reject*), response history, and feedback options for future routine learning.
9. **Notifications** – Categorized alerts for health reminders, movement check-ins, temperature warnings, lighting tips, Bluetooth status, and caregiver alerts.
10. **Settings & Demonstration Mode** – Profile & caregiver editing, Bluetooth device management, language & dark mode toggles, voice speed/volume sliders, fixed 30-minute interval display, and a **Demo** menu to test all sensor conditions.

---

## Architecture & Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material Design 3
- **Architecture:** MVVM (`BujjiViewModel` + `StateFlow`) with a replaceable `SensorDataRepository` interface (`MockSensorDataRepository`)
- **Navigation:** Jetpack Navigation Compose (`BujjiApp.kt`)
- **Minimum SDK:** Android 7.0 (API 24) • **Target SDK:** API 36

### Build from Source
```bash
./gradlew assembleDebug
```
The compiled APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
