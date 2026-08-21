# 🛡️ SentriAI — Real-Time AI Scam & Phishing Intelligence

<div align="center">

![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-purple.svg?style=for-the-badge&logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4.svg?style=for-the-badge&logo=android)
![Gemini AI](https://img.shields.io/badge/Google_Gemini-AI_Threat_Engine-orange.svg?style=for-the-badge&logo=google)
![Android SDK](https://img.shields.io/badge/Android-API_24+-3DDC84.svg?style=for-the-badge&logo=android)
![License](https://img.shields.io/badge/License-MIT-blue.svg?style=for-the-badge)

**Next-generation mobile cyber defense powered by Google Gemini AI. Analyze suspicious SMS messages, phishing emails, and malicious URLs in real time with high-precision threat assessment, indicator quarantine, and step-by-step remediation playbooks.**

[Features](#-key-features) • [Architecture](#-architecture--tech-stack) • [Setup & Installation](#-getting-started) • [Security & Secret Management](#-security--api-key-protection) • [Project Structure](#-project-structure)

</div>

---

## 📖 Overview

**SentriAI** is an advanced cybersecurity application designed to protect everyday users and enterprise teams from social engineering attacks, smishing (SMS phishing), credential harvesting, brand impersonation, and fraudulent payment schemes.

By leveraging **Gemini AI**, SentriAI eliminates reliance on brittle static keyword filters, providing deep contextual inspection of linguistic triggers, deceptive subdomains, psychological manipulation patterns, and urgent extortion demands.

---

## ✨ Key Features

| Feature | Description |
| :--- | :--- |
| 🧠 **Cloud AI Threat Engine** | Powered directly by Gemini AI with zero reliance on synthetic offline guesswork. Analyzes full context, syntax, and payload structures. |
| 📊 **Dynamic Risk Gauge** | Real-time 0–100 threat score categorized into distinct security tiers (**Safe**, **Low**, **Medium**, **High**, **Critical**). |
| 🚩 **Granular Red Flags** | Breaks down malicious elements into classified categories: *Urgency Triggers*, *Brand Impersonation*, *Suspicious Links*, *Sensitive Data Requests*, and *Financial Traps*. |
| 🧪 **Extracted Indicators & Link Quarantine** | Automatically extracts, isolates, and labels suspicious URLs, spoofed sender domains, and fraudulent contact numbers without executing active links. |
| 🛡️ **Incident Playbooks** | Generates prioritized, actionable security steps (e.g., *Quarantine Link*, *Block Sender*, *Verify Through Official Channels*, *Submit Abuse Report*). |
| 💾 **Local Audit Vault** | Fully private on-device history stored via **Room Database**, featuring search, filtering by risk level, item deletion, and export. |
| 📚 **Threat Intel Knowledge Base** | Interactive guide cataloging prevalent attack vectors (e.g., USPS Redelivery scams, Bank Fraud Alerts, Crypto Job fraud, CEO Spoofing). |

---

## 🛠️ Architecture & Tech Stack

SentriAI adheres to modern Android architecture principles (**MVVM + Clean Architecture**), ensuring high maintainability, testability, and responsiveness:

- **UI Layer**: Built entirely with **Jetpack Compose** and **Material Design 3 (M3)** with custom tokens for security status indicators.
- **State Management**: Reactive data streams using Kotlin **Coroutines**, **StateFlow**, and `collectAsStateWithLifecycle()`.
- **AI Intelligence**: **Google Gemini API** (v1beta REST with OkHttp & Moshi JSON serialization).
- **Local Persistence**: **Jetpack Room Database** with KSP codegen for fast, encrypted-at-rest threat audit logging.
- **Dependency Injection**: Clean constructor injection with decoupled repositories and services.
- **Secret Protection**: Gradle **Secrets Plugin** managing environment variables via `.env`.

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio** (Ladybug | 2024.2.1+ or newer)
- **JDK 17+**
- **Android SDK API 35/36** (Minimum supported API: **24 - Android 7.0**)
- A **Gemini API Key** from [Google AI Studio](https://aistudio.google.com/)

---

### 🔑 Configuration & API Key Setup

> [!IMPORTANT]
> **API keys are NEVER committed to version control.** SentriAI uses the `secrets-gradle-plugin` to load credentials from a local `.env` file at build time.

#### Step 1: Clone the Repository
```bash
git clone https://github.com/your-username/sentri-ai.git
cd sentri-ai
```

#### Step 2: Configure Environment Variables
Copy the template `.env.example` file to `.env` in the project root:

```bash
cp .env.example .env
```

#### Step 3: Insert Your Gemini API Key
Open `.env` in your editor and add your key:

```properties
GEMINI_API_KEY=AIzaSyYourActualGeminiApiKeyHere
```

The Gradle Secrets Plugin will automatically inject `GEMINI_API_KEY` into `BuildConfig.GEMINI_API_KEY` during compilation.

---

### 🔨 Build & Run

#### Option A: Using Android Studio
1. Open the project in Android Studio.
2. Allow Gradle sync to download dependencies.
3. Select an emulator or connected physical Android device.
4. Click **Run (Shift + F10)**.

#### Option B: Using Gradle CLI
```bash
# Assemble Debug APK
gradle assembleDebug

# Run Unit Tests
gradle :app:testDebugUnitTest
```

---

## 🔒 Security & API Key Protection

To guarantee safe public open-sourcing, this repository enforces strict secret exclusion policies:

- **`.gitignore` Rules**: `.env`, `.env.*`, `local.properties`, `debug.keystore`, and all `.jks`/`.key` files are strictly excluded from git tracking.
- **No Hardcoded Secrets**: Source code retrieves credentials strictly through `BuildConfig` generated from the local `.env`.
- **Input Sanitization**: Malicious payload text and URLs are safely escaped and quarantined in memory to prevent client-side injection or unintentional link triggering.

---

## 📂 Project Structure

```text
sentri-ai/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/          # Room Database (Dao, Entity, Database)
│   │   │   │   │   ├── model/          # Core Domain Models (ScamAnalysisResult, RedFlag, etc.)
│   │   │   │   │   └── remote/         # GeminiScamService (OkHttp, Moshi, Prompt Schema)
│   │   │   │   ├── domain/             # Attack Vector Presets & Threat Definitions
│   │   │   │   ├── ui/
│   │   │   │   │   ├── components/     # Reusable Compose Elements (RiskGauge, Badges, Cards)
│   │   │   │   │   ├── screens/        # SentriMainScreen, MainViewModel, Dialogs
│   │   │   │   │   └── theme/          # Material 3 Theme, Color Palettes, Typography
│   │   │   │   └── MainActivity.kt     # App Entry Point & Edge-to-Edge Setup
│   │   │   ├── res/                    # Vector Drawables, Adaptive Icons, Strings
│   │   │   └── AndroidManifest.xml
│   │   └── test/                       # Unit & Robolectric Test Suites
│   └── build.gradle.kts                # App-level dependencies & Secrets Plugin configuration
├── .env.example                        # Template for required environment variables
├── .gitignore                          # Excludes sensitive keys, credentials, and build caches
├── build.gradle.kts                    # Root Gradle build configuration
├── metadata.json                       # AI Studio project platform metadata
└── settings.gradle.kts                 # Project repositories & modules
```

---

## 🧪 Testing

The repository contains automated unit and component tests:

```bash
# Execute local JVM unit tests
gradle :app:testDebugUnitTest
```

---

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

<div align="center">
<b>Built for Cybersecurity Awareness & Proactive Threat Defense 🛡️</b>
</div>
