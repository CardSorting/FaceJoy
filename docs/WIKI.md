# GAL-X Technical Wiki & Documentation Knowledge Base

Welcome to the official developer and architecture Wiki for **GAL-X (AI Avatar & Live Style Studio)**.

---

## 📚 Table of Contents

1. [🏛️ Architectural Overview](ARCHITECTURE.md)
   - $0 Server Bill Philosophy & Dual Processing Pipeline
   - Native Canvas Transformation Engine (`LocalImageProcessor.kt`)
   - Direct Client-to-API Cloud Engine (`CloudAiEngine.kt`)
   - Recipe State Architecture (`VariationRecipe`, `ThemeRecipeSpec`)

2. [🎨 Ergonomics & Design System](ERGONOMICS_GUIDE.md)
   - GAL-X Cyberpunk Visual Design Tokens (Colors, Glassmorphism)
   - Layout Hierarchy Stabilization (Fixed Stage + Anchored Action Dock)
   - Dual-Pill Pagination UX (`Page X of Y` Header + Dot Controls)
   - Non-Technical Consumer Usability Guidelines

3. [🛠️ Developer & Hardening Guide](DEVELOPER_GUIDE.md)
   - Build Setup & Gradle Configuration
   - ART Bytecode Verifier Constraints & Modular Sub-Composables
   - Adding New AI Style Filter Presets & Preview Assets
   - Unit Testing & Automated Verification Steps

---

## ⚡ Core Project Principles

1. **Zero-Cost Developer Model ($0 Server Bill)**:
   - On-device processing utilizes native Android `Canvas`, `ColorMatrix`, and `Paint` without requiring server infrastructure.
   - Cloud AI calls run direct from client devices via user-supplied OpenRouter API keys.

2. **Rock-Solid Visual Ergonomics**:
   - Primary action buttons remain anchored at identical Y-coordinates across all screens, tabs, and wizard steps.
   - Stage containers maintain unclipped minimum height bounds (`min = 440.dp`) with smooth animations (`.animateContentSize()`).

3. **Production-Grade Android Practices**:
   - Zero Kotlin compiler warnings (`BUILD SUCCESSFUL in 2s`).
   - Modular composables preventing ART 64KB bytecode method overflow (`VerifyError`).
