<div align="center">
  <h1>AmperePulse ⚡</h2>
</div>

**AmperePulse** is a modern, lightweight Android application built with **Kotlin**, **Jetpack Compose**, and **Jetpack Glance**, initially generated and developed using **Google AI Studio**. It provides real-time battery diagnostics, showing active charging current (in Amperes) when connected to power, discharging current draw when running on battery, live voltage levels, and battery temperature.

---

## ✨ Features

- **Real-Time Current Monitoring:** View precise charging (+) and discharging (-) current in Amperes.
- **Battery Diagnostics:** Live reading of Voltage ($V$) and Temperature (°C).
- **Modern Material 3 UI:** Jetpack Compose interface with dynamic status indicators.
- **Interactive Homescreen Widget:** Built using **Jetpack Glance**, offering quick glanceable battery metrics right from your home screen.
- **Smart Power Efficiency:** Decoupled foreground monitoring and widget lifecycle to minimize battery impact.
- **Explicit Monitoring Control:** Allows users to manually pause background monitoring, showing a clear **"Monitoring Paused"** prompt on the widget.

---

## 🛠️ Tech Stack & Architecture

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **AppWidget:** Jetpack Glance
- **Concurrency:** Kotlin Coroutines
- **System Services:** `BatteryManager` & `ACTION_BATTERY_CHANGED` Sticky Broadcasts
- **Build System:** Gradle (Kotlin DSL)

---

## 🚀 Getting Started

### Prerequisites

To build and run AmperePulse from the command line or VS Code, ensure you have:

1. **Java Development Kit (JDK 25+):** OpenJDK 25 or Eclipse Temurin 25.
2. **Android SDK:**
   - `build-tools` (v36.0.0 or higher)
   - `platforms;android-36` (or target SDK version)
   - `platform-tools` (`adb`)

---

## 💻 Building the Project

### 1. Configure Android SDK Path

Create a `local.properties` file in the root directory of the project:

```properties
sdk.dir=C:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk

```

*(On Linux/macOS, use `sdk.dir=/path/to/android/sdk`)*

### 2. Build the Debug APK

Run the Gradle wrapper command from your project root:

#### Windows (Command Prompt / PowerShell):

```cmd
gradlew assembleDebug

```

#### macOS / Linux / Git Bash:

```bash
chmod +x gradlew
./gradlew assembleDebug

```

---

## 📦 Output Location

Upon a successful build, locate the installable APK at:

```text
app/build/outputs/apk/debug/app-debug.apk

```

To install directly to a connected device or emulator via `adb`:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk

```

---

## 📄 License

This project is open-source and available under the [MIT License](https://www.google.com/search?q=LICENSE).

---
<div align="center">

<img width="1200" height="475" alt="GHBanner" src="https://github.com/user-attachments/assets/0aa67016-6eaf-458a-adb2-6e31a0763ed6" />

  <h1>Built with AI Studio</h1>

</div>
