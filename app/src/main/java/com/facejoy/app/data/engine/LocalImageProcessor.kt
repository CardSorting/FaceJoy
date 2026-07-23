package com.facejoy.app.data.engine

import android.content.Context
import android.graphics.*
import android.net.Uri
import com.facejoy.app.data.model.VariationRecipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object LocalImageProcessor {

    suspend fun processRecipeLocal(
        context: Context,
        inputUri: Uri,
        recipe: VariationRecipe
    ): Uri = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(inputUri)
            ?: throw IllegalArgumentException("Cannot read image from URI: $inputUri")
        
        val options = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val sourceBitmap = BitmapFactory.decodeStream(inputStream, null, options)
            ?: throw IllegalArgumentException("Failed to decode bitmap from source")
        
        inputStream.close()

        // Size output to square 1:1 avatar
        val targetSize = 1084
        val scaledSource = Bitmap.createScaledBitmap(sourceBitmap, targetSize, targetSize, true)
        val outputBitmap = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outputBitmap)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        // 1. Draw Background Style
        drawBackground(canvas, targetSize, recipe.backgroundId, recipe.accentColor)

        // 2. Filter & Render Subject Portrait with Recipe Art Style
        val styledSubject = applyArtStyleFilter(scaledSource, recipe.artStyleId, recipe.accentColor)
        
        // Draw centered with subtle vignette or edge masking
        canvas.drawBitmap(styledSubject, 0f, 0f, paint)

        // 3. Apply Expression / Lighting Overlay
        applyLightingAndExpression(canvas, targetSize, recipe.expressionId)

        // 4. Apply Accessory / Frame Overlays
        drawAccessoryOverlay(canvas, targetSize, recipe.accessoryId, recipe.accentColor)

        // 5. Apply Visual Effects (VFX Particles, Glitch Light, Runes)
        drawVfxOverlay(canvas, targetSize, recipe.vfxId, recipe.accentColor)

        // Save output to local cache directory
        val file = File(context.cacheDir, "facejoy_avatar_${UUID.randomUUID()}.png")
        FileOutputStream(file).use { out ->
            outputBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        Uri.fromFile(file)
    }

    private fun drawBackground(canvas: Canvas, size: Int, bgId: String, accent: String?) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = RectF(0f, 0f, size.toFloat(), size.toFloat())

        val accentColorInt = parseColorWithFallback(accent, Color.CYAN)

        when (bgId) {
            "neon_void" -> {
                val gradient = RadialGradient(
                    size / 2f, size / 2f, size * 0.7f,
                    intArrayOf(Color.rgb(20, 25, 40), Color.rgb(5, 8, 15), Color.BLACK),
                    floatArrayOf(0f, 0.7f, 1f),
                    Shader.TileMode.CLAMP
                )
                paint.shader = gradient
                canvas.drawRect(rect, paint)

                // Neon rim halo ring
                val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColorInt
                    style = Paint.Style.STROKE
                    strokeWidth = 30f
                    alpha = 100
                }
                canvas.drawCircle(size / 2f, size / 2f, size * 0.42f, haloPaint)
            }
            "city_night", "cyber_city" -> {
                val gradient = LinearGradient(
                    0f, 0f, 0f, size.toFloat(),
                    intArrayOf(Color.rgb(10, 15, 30), Color.rgb(35, 15, 50), Color.rgb(10, 5, 20)),
                    null,
                    Shader.TileMode.CLAMP
                )
                paint.shader = gradient
                canvas.drawRect(rect, paint)

                // Bokeh circles
                val bokehPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColorInt
                    alpha = 60
                }
                canvas.drawCircle(size * 0.2f, size * 0.3f, 80f, bokehPaint)
                canvas.drawCircle(size * 0.8f, size * 0.25f, 120f, bokehPaint)
                canvas.drawCircle(size * 0.75f, size * 0.7f, 90f, bokehPaint)
            }
            "nature_bokeh" -> {
                val gradient = LinearGradient(
                    0f, 0f, size.toFloat(), size.toFloat(),
                    intArrayOf(Color.rgb(20, 50, 35), Color.rgb(10, 30, 20)),
                    null,
                    Shader.TileMode.CLAMP
                )
                paint.shader = gradient
                canvas.drawRect(rect, paint)
            }
            "cosmic_nebula" -> {
                val gradient = RadialGradient(
                    size * 0.3f, size * 0.3f, size * 0.8f,
                    intArrayOf(Color.rgb(80, 20, 120), Color.rgb(20, 10, 40), Color.BLACK),
                    null,
                    Shader.TileMode.CLAMP
                )
                paint.shader = gradient
                canvas.drawRect(rect, paint)
            }
            else -> { // gradient_soft
                val gradient = LinearGradient(
                    0f, 0f, 0f, size.toFloat(),
                    intArrayOf(Color.rgb(30, 40, 60), Color.rgb(15, 20, 35)),
                    null,
                    Shader.TileMode.CLAMP
                )
                paint.shader = gradient
                canvas.drawRect(rect, paint)
            }
        }
    }

    private fun applyArtStyleFilter(src: Bitmap, styleId: String, accent: String?): Bitmap {
        val width = src.width
        val height = src.height
        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        val cm = ColorMatrix()
        if (!accent.isNull_or_blank()) {
            val accentColorInt = parseColorWithFallback(accent, Color.CYAN)
            val r = Color.red(accentColorInt) / 255f
            val g = Color.green(accentColorInt) / 255f
            val b = Color.blue(accentColorInt) / 255f
            cm.setScale(0.9f + r * 0.2f, 0.9f + g * 0.2f, 0.9f + b * 0.2f, 1.0f)
        }
        when (styleId) {
            "anime_clean" -> {
                // High contrast, vivid saturation, brightened skin tones
                cm.set(floatArrayOf(
                    1.2f, 0.1f, 0.0f, 0f, 10f,
                    0.0f, 1.25f, 0.0f, 0f, 10f,
                    0.0f, 0.0f, 1.3f, 0f, 15f,
                    0.0f, 0.0f, 0.0f, 1f, 0f
                ))
            }
            "cyberpunk" -> {
                // Intense cyan & magenta split toning
                cm.set(floatArrayOf(
                    1.3f, 0.0f, 0.2f, 0f, 30f,
                    0.0f, 0.8f, 0.2f, 0f, -10f,
                    0.2f, 0.2f, 1.5f, 0f, 40f,
                    0.0f, 0.0f, 0.0f, 1f, 0f
                ))
            }
            "fantasy_epic" -> {
                // Golden warmth and glowing depth
                cm.set(floatArrayOf(
                    1.3f, 0.2f, 0.0f, 0f, 25f,
                    0.1f, 1.1f, 0.1f, 0f, 15f,
                    0.0f, 0.1f, 0.8f, 0f, -10f,
                    0.0f, 0.0f, 0.0f, 1f, 0f
                ))
            }
            "synthwave" -> {
                // Deep violet/neon purple and hot pink tint
                cm.set(floatArrayOf(
                    1.4f, 0.0f, 0.4f, 0f, 35f,
                    0.1f, 0.7f, 0.3f, 0f, -20f,
                    0.3f, 0.1f, 1.6f, 0f, 45f,
                    0.0f, 0.0f, 0.0f, 1f, 0f
                ))
            }
            "vintage_noir" -> {
                // High contrast grayscale chiaroscuro
                cm.setSaturation(0f)
                val cm2 = ColorMatrix()
                cm2.set(floatArrayOf(
                    1.4f, 0f, 0f, 0f, -20f,
                    0f, 1.4f, 0f, 0f, -20f,
                    0f, 0f, 1.4f, 0f, -20f,
                    0f, 0f, 0f, 1f, 0f
                ))
                cm.postConcat(cm2)
            }
            "watercolor" -> {
                // Soft pastel saturation, elevated brightness
                cm.set(floatArrayOf(
                    0.9f, 0.1f, 0.1f, 0f, 30f,
                    0.1f, 0.9f, 0.1f, 0f, 30f,
                    0.1f, 0.1f, 1.0f, 0f, 35f,
                    0.0f, 0.0f, 0.0f, 0.92f, 0f
                ))
            }
            "comic_ink" -> {
                // Boosted contrast, dynamic ink pop
                cm.set(floatArrayOf(
                    1.5f, -0.1f, -0.1f, 0f, -15f,
                    -0.1f, 1.5f, -0.1f, 0f, -15f,
                    -0.1f, -0.1f, 1.5f, 0f, -15f,
                    0.0f, 0.0f, 0.0f, 1f, 0f
                ))
            }
            else -> {
                cm.setSaturation(1.15f)
            }
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(cm)
        }
        canvas.drawBitmap(src, 0f, 0f, paint)

        return result
    }

    private fun applyLightingAndExpression(canvas: Canvas, size: Int, exprId: String) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (exprId) {
            "confident" -> {
                // Top-right key light
                val gradient = RadialGradient(
                    size * 0.8f, size * 0.2f, size * 0.5f,
                    intArrayOf(Color.argb(50, 255, 240, 200), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                paint.shader = gradient
                canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)
            }
            "mysterious" -> {
                // Bottom vignette
                val gradient = LinearGradient(
                    0f, size * 0.5f, 0f, size.toFloat(),
                    intArrayOf(Color.TRANSPARENT, Color.argb(160, 10, 10, 20)),
                    null, Shader.TileMode.CLAMP
                )
                paint.shader = gradient
                canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)
            }
            "fierce" -> {
                // Intense central warm spotlight
                val gradient = RadialGradient(
                    size * 0.5f, size * 0.4f, size * 0.4f,
                    intArrayOf(Color.argb(70, 255, 100, 50), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                paint.shader = gradient
                canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)
            }
        }
    }

    private fun drawAccessoryOverlay(canvas: Canvas, size: Int, accId: String?, accent: String?) {
        if (accId == null || accId == "none") return
        val accentColor = parseColorWithFallback(accent, Color.CYAN)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }

        when (accId) {
            "cyber_goggles" -> {
                // Draw cyber visor contour near upper third
                val path = Path().apply {
                    moveTo(size * 0.3f, size * 0.25f)
                    lineTo(size * 0.7f, size * 0.25f)
                    lineTo(size * 0.65f, size * 0.32f)
                    lineTo(size * 0.35f, size * 0.32f)
                    close()
                }
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    alpha = 140
                }
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, paint)
            }
            "golden_crown" -> {
                val path = Path().apply {
                    moveTo(size * 0.35f, size * 0.18f)
                    lineTo(size * 0.42f, size * 0.10f)
                    lineTo(size * 0.50f, size * 0.16f)
                    lineTo(size * 0.58f, size * 0.10f)
                    lineTo(size * 0.65f, size * 0.18f)
                    lineTo(size * 0.63f, size * 0.22f)
                    lineTo(size * 0.37f, size * 0.22f)
                    close()
                }
                val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(255, 215, 0)
                    style = Paint.Style.FILL
                    alpha = 200
                }
                canvas.drawPath(path, goldPaint)
                canvas.drawPath(path, paint)
            }
        }
    }

    private fun drawVfxOverlay(canvas: Canvas, size: Int, vfxId: String?, accent: String?) {
        if (vfxId == null || vfxId == "none") return
        val accentColor = parseColorWithFallback(accent, Color.CYAN)

        when (vfxId) {
            "aura_glow" -> {
                val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    style = Paint.Style.STROKE
                    strokeWidth = 24f
                    alpha = 120
                }
                canvas.drawCircle(size / 2f, size / 2f, size * 0.44f, auraPaint)
            }
            "glitch_light" -> {
                val glitchPaintRed = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.RED
                    alpha = 80
                }
                val glitchPaintCyan = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.CYAN
                    alpha = 80
                }
                canvas.drawRect(size * 0.1f, size * 0.3f, size * 0.9f, size * 0.31f, glitchPaintRed)
                canvas.drawRect(size * 0.15f, size * 0.65f, size * 0.85f, size * 0.66f, glitchPaintCyan)
            }
            "magic_runes" -> {
                val runePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    style = Paint.Style.STROKE
                    strokeWidth = 4f
                    alpha = 180
                }
                canvas.drawCircle(size * 0.8f, size * 0.25f, 60f, runePaint)
                canvas.drawCircle(size * 0.8f, size * 0.25f, 40f, runePaint)
                canvas.drawCircle(size * 0.2f, size * 0.75f, 50f, runePaint)
            }
        }
    }

    private fun parseColorWithFallback(colorStr: String?, fallback: Int): Int {
        if (colorStr.isNull_or_blank()) return fallback
        return try {
            Color.parseColor(colorStr)
        } catch (e: Exception) {
            fallback
        }
    }

    private fun String?.isNull_or_blank(): Boolean = this == null || this.trim().isEmpty()
}
