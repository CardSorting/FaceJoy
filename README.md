# GAL-X — AI Avatar & Live Style Studio

[![Android](https://img.shields.io/badge/Platform-Android%2014.0%2B-brightgreen.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2%2B-blue.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2F%20Material3-blueviolet.svg)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-MIT-orange.svg)](LICENSE)
[![Zero-Server-Bill](https://img.shields.io/badge/%240%20Server%20Bill-100%25%20On--Device-success.svg)](#zero-cost-architecture)

**GAL-X** is an industrialized, enterprise-grade native Android application for AI avatar creation, real-time portrait style transformation, and recipe-based visual processing. Designed with a **$0 server bill philosophy**, GAL-X combines lightning-fast offline on-device native Canvas image processing with optional direct client-to-API key cloud neural rendering.

---

## 🌟 Key Features & Highlights

### ⚡ Dual Studio Processing Modes
- **Auto Step Wizard**: A streamlined, non-technical 3-step pipeline (*1. Upload Selfie → 2. Select Canvas Frame → 3. Transform*) requiring zero manual setup.
- **Advanced Filter Array**: A clean 2-column visual grid array of AI style filters (*Clean Anime, Cyberpunk, Fantasy Epic, Retro Pixel, Watercolor Wash, Comic Book Ink, Synthwave 80s, Sculpted 3D, Vintage Noir*) equipped with dual pagination (`Page X of Y` badge, glowing dot indicators `● ○ ○`, and top/bottom chevrons) **without any cluttering sliders**.

### 🎨 Visual & Layout Ergonomics
- **Anchored Action Dock**: Permanent, locked bottom action bar (`⚡ TRANSFORM SELFIE NOW`, `🖼️ PREVIEW AVATAR`, `⚙️ CANVAS FRAME`) that maintains fixed screen coordinates across all tabs and steps, eliminating layout jank and muscle memory confusion.
- **Unclipped Animated Stage (`440.dp` min height)**: Smooth `.animateContentSize()` central stage container that prevents container collapse.
- **Custom Cyberpunk Aesthetic**: Curated neon cyan (`#00F2FE`) and magenta (`#FF007F`) palette on a void black (`#0B0E14`) backdrop.

### 📲 Native Android Features
- **Native Canvas Image Engine ($0 Server Cost)**: Offline Cel-Shading, Neon Rim Lighting, and Particle Overlays powered by native Android `Canvas`, `Paint`, and `ColorMatrix`.
- **Direct Client OpenRouter Key Mode**: Connects directly from client device to OpenRouter (`google/gemini-2.5-flash-image`) with client-side API keys. Zero developer server bill.
- **Native Android Share Sheet**: One-tap `Intent.ACTION_SEND` integration to share created avatars and recipes directly to Instagram, TikTok, WhatsApp, Messages, or X/Twitter.
- **Animated GAL-X Splash Screen**: Custom pulsing 3D badge splash screen (`GalXSplashScreen.kt`) with status progress bar.

---

## 🏗️ Technical Architecture

```
com.facejoy.app/
├── MainActivity.kt               # Jetpack Compose Navigation & Scaffold Host
├── data/
├── domain/
│   ├── LocalImageProcessor.kt    # Offline Native Canvas Bitmap Processing Engine ($0 Bill)
│   ├── CloudAiEngine.kt          # Direct Client-Key OpenRouter API Service
│   └── PresetLibrary.kt          # Art Style Presets & Recipe Specs
├── ui/
│   ├── assets/                   # High-Res AI Filter Preview Thumbnails
│   ├── screens/
│   │   ├── GalXSplashScreen.kt   # Animated Brand Splash Screen
│   │   ├── HomeScreen.kt          # GAL-X Studio Main Screen (Wizard & Filter Array)
│   │   ├── RevealScreen.kt        # Avatar Reveal & Native Share Sheet
│   │   ├── GalleryScreen.kt       # Avatar Collection & Management
│   │   ├── WalletScreen.kt        # Timed Credit Drip & Wallet Balance
│   │   └── SettingsScreen.kt      # Direct Client API Key Configuration
│   └── theme/                    # Color Tokens, Typography, and Glassmorphism System
```

---

## 🚀 Getting Started & Build Instructions

### Prerequisites
- Android Studio Ladybug or later / Gradle 8.7+
- Android SDK 34 / 35
- JDK 17+

### Build & Run
```bash
# Clone the repository
git clone git@github.com:CardSorting/FaceJoy.git
cd FaceJoy

# Build debug APK
./gradlew assembleDebug

# Install and launch on connected device or emulator
./gradlew installDebug
adb shell am start -n com.facejoy.app/.MainActivity
```

---

## 📖 Documentation & Wiki

For comprehensive technical documentation, refer to the project Wiki:

- [📄 WIKI Index](docs/WIKI.md)
- [🏛️ System Architecture](docs/ARCHITECTURE.md)
- [🎨 Design System & UX Ergonomics](docs/ERGONOMICS_GUIDE.md)
- [🛠️ Developer & Hardening Guide](docs/DEVELOPER_GUIDE.md)

---

## 🔒 Security & Privacy

- **Strict API Key Protection**: User API keys are stored in client-side encrypted shared preferences and never transmitted to developer servers.
- **`.gitignore` Enforced**: Credentials and local `.env` files are strictly excluded from git commits.

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for details.
