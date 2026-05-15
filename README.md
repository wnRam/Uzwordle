
<p align="center">
  <br/>
  <b>🟩🟨⬛🟩⬛</b>
  <br/><br/>
  <h1 align="center">UzWordle</h1>
  <p align="center">
    <b>O'zbek tilidagi birinchi sifatli Wordle o'yini</b><br/>
    The first quality Wordle game in the Uzbek language
  </p>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" alt="Android"/>
  <img src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack_Compose-Material3-4285F4?logo=jetpackcompose&logoColor=white" alt="Compose"/>
  <img src="https://img.shields.io/badge/Min_SDK-26-orange" alt="Min SDK"/>
  <img src="https://img.shields.io/badge/Version-1.0.0-blue" alt="Version"/>
</p>

---

## ✨ Features

### 🎮 Classic Mode
- Guess the hidden 5-letter Uzbek word in **6 attempts**
- Color-coded tile feedback — **green** (correct), **yellow** (wrong position), **gray** (not in word)
- Full Uzbek Latin keyboard with `O'`, `G'`, `Sh`, `Ch`, `Ng` support

### ⚡ Time Attack Mode
- Race against a **60-second** timer
- Score points for each correct guess
- Build **combos** for consecutive correct answers with a score multiplier
- Beat your personal best!

### 📊 Statistics & Progress
- Track **wins, losses, and streaks** across sessions
- Visual **guess distribution** chart
- Separate stats for Classic and Time Attack modes
- All data persisted locally via DataStore

### 🎨 Premium Design
- Clean, modern **Material 3** UI with dynamic theming
- Smooth **micro-animations** on tiles, keyboard, and navigation
- **Dark mode** support
- Haptic feedback for key presses, wins, and errors

---

## 🏗️ Architecture

UzWordle follows a clean, feature-based architecture pattern:

```
app/src/main/java/uz/angrykitten/uzwordle/
├── core/                       # Shared utilities
│   └── NormalizationUtils.kt   # Uzbek apostrophe normalization
├── data/                       # Data layer
│   ├── local/                  # DataStore preferences
│   ├── model/                  # Data models (Settings, Statistics)
│   └── repository/             # Repositories (Word, Settings, Statistics)
├── di/                         # Hilt dependency injection modules
├── domain/                     # Business logic
│   ├── model/                  # Game domain models (TileState, BoardState, etc.)
│   └── WordEvaluator.kt       # Core guess evaluation engine
├── features/                   # Feature screens
│   ├── about/                  # About screen
│   ├── game/                   # Classic game (Screen + ViewModel)
│   ├── home/                   # Home / menu screen
│   ├── howtoplay/              # How-to-play guide
│   ├── settings/               # Settings (Screen + ViewModel)
│   ├── statistics/             # Statistics (Screen + ViewModel)
│   └── timeattack/             # Time Attack mode (Screen + ViewModel)
├── ui/                         # Shared UI layer
│   ├── components/             # Reusable composables (GameBoard, Keyboard, etc.)
│   ├── navigation/             # NavGraph & route definitions
│   └── theme/                  # Color, Typography, Theme definitions
├── MainActivity.kt             # Single Activity entry point
└── UzWordleApplication.kt      # Hilt Application class
```

### Key Design Decisions

| Decision | Rationale |
|---|---|
| **File-based word list** | Simple `words_5.txt` in `assets/` — no database, no network calls. Fully offline. |
| **String-based letter handling** | Standard Kotlin `Char`/`String` operations instead of complex tokenization. Apostrophes are normalized to ASCII `'`. |
| **Single Activity + Compose Nav** | Modern single-activity architecture with Jetpack Compose Navigation. |
| **Hilt DI** | Clean dependency injection with constructor injection throughout. |
| **DataStore Preferences** | Lightweight, coroutine-based local persistence for settings and stats. |

---

## 🛠️ Tech Stack

| Category | Technology |
|---|---|
| **Language** | Kotlin 2.0 |
| **UI Framework** | Jetpack Compose with Material 3 |
| **DI** | Hilt (with KSP) |
| **Navigation** | Jetpack Navigation Compose |
| **State Management** | StateFlow / SharedFlow |
| **Local Storage** | DataStore Preferences |
| **Async** | Kotlin Coroutines |
| **Min SDK** | 26 (Android 8.0) |
| **Target SDK** | 35 |
| **Build** | Gradle Kotlin DSL |

---

## 🇺🇿 Uzbek Language Support

UzWordle properly handles the Uzbek Latin alphabet, including multi-character letters:

| Letter | Keyboard Key | Internal Handling |
|--------|-------------|-------------------|
| O' | Single key `O'` | Stored as two chars: `o` + `'` |
| G' | Single key `G'` | Stored as two chars: `g` + `'` |
| Sh | Single key `Sh` | Stored as two chars: `s` + `h` |
| Ch | Single key `Ch` | Stored as two chars: `c` + `h` |
| Ng | Single key `Ng` | Stored as two chars: `n` + `g` |

All apostrophe variants (`'`, `'`, `ʻ`, `ʼ`, `` ` ``) are normalized to the standard ASCII apostrophe (`'`) for consistent matching.

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio** Ladybug (2024.2+) or newer
- **JDK 17**
- **Android SDK 35**

### Build & Run

1. **Clone the repository**
   ```bash
   git clone https://github.com/angrykitten/uzwordle.git
   cd uzwordle
   ```

2. **Open in Android Studio**
   - File → Open → select the project root

3. **Sync Gradle**
   - Android Studio will prompt you to sync — click "Sync Now"

4. **Run on device/emulator**
   - Select a device with API 26+ and press ▶️ Run

### Build Release APK

```bash
./gradlew assembleRelease
```

The signed APK will be at `app/build/outputs/apk/release/`.

---

## 📂 Word List

The game uses a curated list of 5-letter Uzbek words stored in:

```
app/src/main/assets/words_5.txt
```

Each line contains one word in lowercase Uzbek Latin script. To update the word list, simply edit this file — no pipeline or build step required.

---

## 📝 License

This project is proprietary. All rights reserved.

---

<p align="center">
  <b>Made by AngryKitten 😼</b><br/>
  <sub>❤️ O'zbekiston uchun yaratilgan</sub>
</p>

# Uzwordle

