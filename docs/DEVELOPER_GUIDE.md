# 🛠️ GAL-X Developer & Hardening Guide

This document outlines build setup procedures, Jetpack Compose performance rules, and bytecode verification constraints for developers contributing to **GAL-X**.

---

## 1. Build Environment & Commands

| Task | Command |
| :--- | :--- |
| **Compile & Lint Check** | `./gradlew compileDebugKotlin` |
| **Run Unit Tests** | `./gradlew test` |
| **Build Debug APK** | `./gradlew assembleDebug` |
| **Install & Launch on Device** | `./gradlew installDebug && adb shell am start -n com.facejoy.app/.MainActivity` |

---

## 2. ART Bytecode Verifier Rule (64KB Method Limit)

### Issue Context
Android's ART Bytecode Verifier will reject classes on startup with `java.lang.VerifyError: Verifier rejected class... method failed to verify` if a single `@Composable` function contains excessive nested layouts, conditional branches, or steps.

### Prevention Guideline
Never put all UI layouts in a single giant composable function. Break screens into small, modular private composables:
```kotlin
// GOOD: Modular decomposition prevents ART 64KB bytecode overflow
@Composable
fun HomeScreen(...) {
    Column {
        HeaderBar(...)
        ModeSwitcherBar(...)
        CentralStage(...)
        AnchoredActionDock(...)
    }
}

@Composable private fun HeaderBar(...) { ... }
@Composable private fun ModeSwitcherBar(...) { ... }
@Composable private fun CentralStage(...) { ... }
@Composable private fun AnchoredActionDock(...) { ... }
```

---

## 3. Adding New AI Style Filter Presets

To add a new AI style filter:

1. **Add Preset Definition**: Edit `PresetLibrary.kt`:
   ```kotlin
   ArtStylePreset(
       id = "cyber_samurai",
       label = "Cyber Samurai",
       description = "Futuristic neon blade Ronin",
       promptModifier = "cyberpunk neon samurai armor, glowing katana"
   )
   ```
2. **Generate Preview Asset**: Save a high-resolution preview image PNG as `filter_cyber_samurai.png` in:
   - `app/src/main/java/com/facejoy/app/ui/assets/filter_cyber_samurai.png`
   - `app/src/main/res/drawable/filter_cyber_samurai.png`
3. **Verify Pagination**: Pagination automatically recalculates pages (`totalPages = ceil(ART_STYLES.size / 4.0)`).
