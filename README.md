<div align="center">

<img src="https://img.shields.io/badge/Device-Meizu%20Lucky%2008%205G-blue?style=for-the-badge&logo=android" alt="Device"/>
<img src="https://img.shields.io/badge/Android-12%2B-brightgreen?style=for-the-badge&logo=android" alt="Android"/>
<img src="https://img.shields.io/badge/Kotlin-2.0-purple?style=for-the-badge&logo=kotlin" alt="Kotlin"/>
<img src="https://img.shields.io/badge/Shizuku-Supported-orange?style=for-the-badge" alt="Shizuku"/>
<img src="https://img.shields.io/badge/minSdk-31-red?style=for-the-badge" alt="minSdk"/>
<img src="https://img.shields.io/badge/Compose-Material3-teal?style=for-the-badge&logo=jetpackcompose" alt="Compose"/>

---

# 🎮 LuckyTuner X
### The Ultimate Game Space for **Meizu Lucky 08 5G**

*Supercharge your gaming. Own your hardware.*

</div>

---

## ✨ What is LuckyTuner X?

**LuckyTuner X** is a **device-exclusive, root-optional Game Space** built from the ground up for the **Meizu Lucky 08 5G** (Snapdragon 7s Gen 2 · Adreno 710 · 144Hz LTPO). It replaces Flyme's stock Game Space with a feature-rich, deeply hardware-integrated gaming dashboard inspired by the best in the industry (RedMagic, Black Shark, iQOO).

> **No root required.** Full power with [Shizuku](https://shizuku.rikka.app/). Graceful degradation without it.

---

## 🚀 Features

### 🎮 Game Library
| Feature | Details |
|---|---|
| **Xbox-style Cover Flow** | Full-art, animated game launcher with per-game metadata |
| **Auto Game Detection** | Foreground monitoring via reactive `stateIn` — the HUD and tuning kick in the moment your game opens |
| **Per-game Tuning Persistence** | JSON config saved to DataStore — each game remembers its own Hz, CPU tier, downscale ratio, DNS, and more |

### ⚡ Performance Engine
| Profile | Effect |
|---|---|
| 🔋 **Battery** | Low Hz, power saving scheduler, minimal background |
| ⚖️ **Balanced** | Adaptive Hz, balanced CPU affinity |
| 🚀 **Performance** | Force 144Hz, top CPU tier, ART Speed compilation |
| 💥 **Extreme** | 144Hz + RAM clear + touch boost + DND + Adreno driver opt-in + ART optimize |

- **ART Speed Compilation** — eliminates micro-stutters on cold launch via `cmd package compile -m speed-profile`
- **Adreno 710 Game Driver opt-in** — requests the system's high-performance GPU driver path when available
- **Android 12+ Game Mode API** — sets per-game resolution downscale (0.75–1.0×) and CPU performance tier

### 🏆 Esports Competition Mode
One tap activates the ultimate competitive stack:
```
✓ 144Hz LTPO forced
✓ DNS → Cloudflare 1.1.1.1 (lowest latency)
✓ window animation scale = 0ms (zero UI delay)
✓ Touch sensitivity boost
✓ Background RAM clear
✓ Do Not Disturb — no notification interruptions
✓ Auto-restore on exit — nothing is permanently changed
```

### 📊 Real-Time HUD Overlay
- **FPS** — read directly from SurfaceFlinger frame timestamps (no root required)
- **CPU frequency** — per-core reading from `/sys/devices/system/cpu/`
- **GPU load** — Adreno sysfs path, with cached lookups for zero-overhead polling
- **RAM** — `ActivityManager.MemoryInfo` live
- **Temperature** — thermal zone monitoring
- **Battery** — level + charging state
- **Smart Thermal Guard** — HUD color shifts 🟢 → 🟡 → 🔴 as the device heats up

### 🎯 Quick Settings Tile
Add **Lucky Game Mode** to your notification shade — tap to toggle 144Hz anywhere on the device without opening the app.

### 🔵 Power / AI Button → Launch LuckyTuner X
Press-and-hold the Power button to open LuckyTuner X instead of Gemini:

| Method | How |
|---|---|
| **Without Shizuku** | Settings → Press & Hold Power Button → Digital Assistant → select **LuckyTuner** |
| **With Shizuku** | One-tap inside the app — sets the assistant role and long-press behavior automatically via ADB shell |

### 🎬 RedMagic-Style Boot Intro
Every time you launch the app, an immersive animated intro plays — full-screen particle burst, logo drop, and glow — giving LuckyTuner X that flagship gaming feel.

### 🛡️ In-Game Overlay
Swipe-in side panel during any game:
- 📊 Live stats (FPS · CPU · GPU · RAM · Temp · Battery)
- ⚡ Switch performance profiles on-the-fly
- 🔒 Rotation lock toggle
- 👆 Touch sensitivity boost
- 🏆 Esports mode toggle
- 🌐 Gaming DNS switch
- 🎮 Per-game settings

---

## 📱 Requirements

| Requirement | Details |
|---|---|
| **Device** | Meizu Lucky 08 5G *(other Snapdragon Android 12+ devices: partial support)* |
| **Android** | 12+ (minSdk 31) |
| **Shizuku** | Recommended — [install from Play Store](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) |
| **Permissions** | See table below |

### Permissions

| Permission | Purpose | Required? |
|---|---|---|
| `SYSTEM_ALERT_WINDOW` | In-game HUD overlay | ✅ Yes |
| `PACKAGE_USAGE_STATS` | Auto game detection | ✅ Yes |
| `POST_NOTIFICATIONS` | Overlay service notification | ✅ Yes (Android 13+) |
| `BIND_VOICE_INTERACTION` | Power button assistant | Optional |
| `FOREGROUND_SERVICE` | Background monitoring | Auto-granted |
| Shizuku IPC | Advanced tuning, DNS, role setting | Optional |

---

## 🔧 Build & Install

### Prerequisites
- **Android Studio** Hedgehog or later
- **JDK 17 or 21** (set in Android Studio → Settings → Build → Gradle → Gradle JDK)
- **Gradle 8.4+**

> ⚠️ JDK 25 is **not** compatible with Gradle 8.4. Use JDK 17 or 21.

### Steps

```bash
# 1. Clone the repository
git clone https://github.com/SpideryBook7/TunerLucky.git
cd TunerLucky

# 2. Open in Android Studio and sync Gradle

# 3. Connect your Meizu Lucky 08 5G via USB (Enable Developer Options + USB Debugging)

# 4. Run on device
./gradlew installDebug
```

### Enable Power Button → LuckyTuner X (manual path)
```
Settings → Apps → Default Apps → Digital Assistant → LuckyTuner
  — OR —
Settings → System → Power key → Press and hold → Digital assistant → LuckyTuner
```
*(Exact path may vary by Flyme AIOS version)*

---

## 🏗️ Architecture

```
LuckyTuner X
├── 📦 data/
│   ├── AppContainer.kt          Singleton manager container (DI-lite)
│   ├── GameInfo.kt              Game metadata model
│   ├── GameTuningConfig.kt      Per-game JSON config (Hz, CPU, DNS, downscale…)
│   ├── LibraryManager.kt        DataStore + JSON persistence, legacy compat
│   ├── PerformanceProfile.kt    Enum: BATTERY / BALANCED / PERFORMANCE / EXTREME
│   └── StatsData.kt             HUD data model
│
├── 🧠 domain/managers/
│   ├── PerformanceManager.kt    All-suspend, Dispatchers.IO; applyGameTuning,
│   │                            Esports mode, Gaming DNS, ART compile,
│   │                            setPowerButtonAssistant, thermal guard
│   └── StatsMonitor.kt          Real FPS from SurfaceFlinger frame timestamps;
│                                cached sysfs paths for zero-overhead polling
│
├── ⚙️ service/
│   ├── GameDetectionService.kt  Reactive stateIn; game_package broadcast
│   ├── GameModeTileService.kt   Quick Settings Tile — 144Hz on/off
│   └── OverlayService.kt        HUD overlay lifecycle; serviceScope cancel on destroy
│
├── 🔌 shizuku/
│   ├── ShellService.kt          ADB shell execution over Shizuku IPC
│   └── ShizukuManager.kt        Full lifecycle: bind, unbind, runCommandAsync
│
├── 🎨 ui/
│   ├── GameSpaceScreen.kt       Main screen: Home / Tuning / Dashboard / Settings
│   ├── HudOverlay.kt            Thermal color: green→amber→red
│   ├── LibraryGameLoader.kt     Cover-flow game library loader
│   ├── OverlayMenu.kt           Modular in-game side panel
│   ├── components/
│   │   └── MeizuIntroOverlay.kt RedMagic-style intro animation (Compose)
│   └── overlay/
│       ├── OverlayComponents.kt Stat cards, toggle buttons
│       └── OverlayTabs.kt       Performance / Settings / Profiles / LSFG tabs
│
└── 🎙️ assistant/
    └── LuckyVoiceInteractionService.kt  VoiceInteractionService + Session +
                                          RecognitionService for Power-button launch
```

**Tech stack:** Kotlin · Jetpack Compose + Material 3 · Coroutines + Flow · DataStore · Shizuku · Android Game Mode API · SurfaceFlinger FPS · Adreno sysfs

---

## 🗺️ Roadmap

- [ ] Frame generation toggle (LSFG / frame interpolation API when available)
- [ ] Network latency monitor (ping overlay)
- [ ] Game-specific shader cache warm-up
- [ ] Widget for home screen (live FPS + profile badge)
- [ ] Backup/restore tuning profiles

---

## 🤝 Contributing

Pull requests are welcome! For major changes, please open an issue first.

```bash
git checkout -b feature/your-feature
git commit -m "feat: your feature"
git push origin feature/your-feature
```

---

## 📄 License

```
MIT License — Copyright (c) 2026 SpideryBook7
```

---

<div align="center">

**Made with ❤️ for the Meizu Lucky 08 5G community**

*LuckyTuner X — Because your device deserves better than stock.*

</div>
