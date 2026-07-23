# 🏛️ GAL-X System & Processing Engine Architecture

This document provides a deep-dive into the architectural components of **GAL-X**, detailing the dual rendering engine, recipe state model, and API integration.

---

## 1. Dual Processing Engine Architecture

GAL-X employs a dual-engine architecture designed to balance offline accessibility, instant response times, and $0 server overhead:

```
+-------------------------------------------------------------------+
|                        GAL-X UI Layer                             |
| (Jetpack Compose, HomeScreen, Auto Wizard, Paginated Filter Array)|
+-------------------------------------------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                         MainViewModel                             |
|          (Manages VariationRecipe State & Photo Selection)        |
+-------------------------------------------------------------------+
                                  |
                +-----------------+-----------------+
                |                                   |
                v                                   v
+-------------------------------+   +-------------------------------+
|     LocalImageProcessor       |   |        CloudAiEngine          |
|  (Native Android Canvas API)  |   |   (Direct OpenRouter Client)  |
|  - $0 Developer Cost          |   |   - Direct Client API Key     |
|  - 100% Offline Capable       |   |   - Gemini 2.5 Flash Image    |
|  - Cel-Shading & Overlays     |   |   - 1K High-Res Generation    |
+-------------------------------+   +-------------------------------+
```

---

## 2. Native Canvas Processing Engine (`LocalImageProcessor.kt`)

For zero server costs and instant offline avatar processing, `LocalImageProcessor.kt` leverages native Android `Canvas`, `ColorMatrix`, `Path`, and `Paint` APIs to perform bitmap transformations on 1024x1024 frames:

- **Cel-Shaded Line Art**: Uses edge detection color matrix filters and posterization sweeps.
- **Neon Rim Lighting**: Renders radial and linear gradient overlays using `PorterDuff.Mode.SCREEN` and `PorterDuff.Mode.ADD`.
- **Aspect Ratio Clipping**: Real-time bitmap cropping to `1:1 (Avatar)`, `9:16 (Story)`, and `4:5 (Social)`.

---

## 3. Direct Client Cloud AI Engine (`CloudAiEngine.kt`)

For cloud neural image generation, GAL-X integrates directly with OpenRouter (`google/gemini-2.5-flash-image`):

- **Zero Middleware Server**: Requests are sent straight from the client device to `https://openrouter.ai/api/v1/chat/completions`.
- **Payload Schema**:
  ```json
  {
    "model": "google/gemini-2.5-flash-image",
    "modalities": ["image", "text"],
    "messages": [
      {
        "role": "user",
        "content": [
          { "type": "text", "text": "Transform photo into Clean Anime PFP..." },
          { "type": "image_url", "image_url": { "url": "data:image/jpeg;base64,..." } }
        ]
      }
    ],
    "image_config": {
      "aspect_ratio": "1:1",
      "image_size": "1K"
    }
  }
  ```

---

## 4. Recipe State & Domain Model

Avatars are governed by immutable `VariationRecipe` objects:

```kotlin
data class VariationRecipe(
    val id: String = UUID.randomUUID().toString(),
    val artStyleId: String = "anime_clean",
    val aspectRatio: String = "1:1",
    val intensity: Float = 0.8f,
    val themeRecipeSpec: ThemeRecipeSpec? = null,
    val promptTemplate: String = "",
    val accentColor: String = "#00F2FE"
)
```
