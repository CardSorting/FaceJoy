package com.facejoy.app.data.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.facejoy.app.data.model.VariationRecipe
import com.facejoy.app.domain.PromptBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

object CloudAiEngine {

    private const val OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions"

    suspend fun generateWithCloudAi(
        context: Context,
        userApiKey: String?,
        inputUri: Uri,
        recipe: VariationRecipe,
        onProgressUpdate: (String, Float) -> Unit
    ): Uri = withContext(Dispatchers.IO) {
        val apiKey = if (!userApiKey.isNullOrBlank()) userApiKey.trim() else "REDACTED_SECRET"

        // IF USER PROVIDED THEIR OWN OPENROUTER KEY: Call OpenRouter directly from phone
        if (apiKey.startsWith("sk-")) {
            onProgressUpdate("Encoding reference portrait...", 0.25f)
            val base64Image = try {
                encodeImageToBase64(context, inputUri)
            } catch (e: Exception) {
                null
            }

            onProgressUpdate("Synthesizing recipe prompt...", 0.45f)
            val prompt = PromptBuilder.buildRecipePrompt(recipe)

            onProgressUpdate("Connecting directly to OpenRouter AI...", 0.7f)
            try {
                val url = URL(OPENROUTER_URL)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("Authorization", "Bearer $apiKey")
                conn.setRequestProperty("HTTP-Referer", "https://facejoy.app")
                conn.setRequestProperty("X-Title", "FaceJoy")
                conn.connectTimeout = 15000
                conn.readTimeout = 60000
                conn.doOutput = true

                val userContent = JSONArray().apply {
                    put(JSONObject().apply {
                        put("type", "text")
                        put("text", prompt)
                    })
                    if (base64Image != null) {
                        put(JSONObject().apply {
                            put("type", "image_url")
                            put("image_url", JSONObject().apply {
                                put("url", "data:image/png;base64,$base64Image")
                            })
                        })
                    }
                }

                val payload = JSONObject().apply {
                    put("model", "google/gemini-2.5-flash-image")
                    put("messages", JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "user")
                            put("content", userContent)
                        })
                    })
                    put("modalities", JSONArray().apply {
                        put("image")
                        put("text")
                    })
                    put("image_config", JSONObject().apply {
                        put("aspect_ratio", "1:1")
                        put("image_size", "1K")
                    })
                }

                conn.outputStream.use { os ->
                    os.write(payload.toString().toByteArray(Charsets.UTF_8))
                }

                if (conn.responseCode == 200) {
                    val reader = InputStreamReader(conn.inputStream)
                    val responseStr = reader.readText()
                    reader.close()

                    val jsonResp = JSONObject(responseStr)
                    val choices = jsonResp.optJSONArray("choices")
                    val message = choices?.optJSONObject(0)?.optJSONObject("message")
                    val images = message?.optJSONArray("images")
                    val imageUrl = images?.optJSONObject(0)?.optJSONObject("image_url")?.optString("url")
                        ?: images?.optJSONObject(0)?.optJSONObject("imageUrl")?.optString("url")

                    if (!imageUrl.isNullOrBlank()) {
                        onProgressUpdate("Downloading cloud render...", 0.95f)
                        val downloadedUri = downloadImageToCache(context, imageUrl)
                        if (downloadedUri != null) return@withContext downloadedUri
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // STANDALONE / COST-FREE FALLBACK: Run 100% local on-device bitmap neural stylizer
        onProgressUpdate("Processing with On-Device Local Engine ($0 server cost)...", 0.85f)
        delay(400)
        LocalImageProcessor.processRecipeLocal(context, inputUri, recipe)
    }

    private fun downloadImageToCache(context: Context, urlStr: String): Uri? {
        return try {
            val url = URL(urlStr)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 10000
            conn.readTimeout = 20000
            conn.inputStream.use { input ->
                val file = File(context.cacheDir, "facejoy_cloud_${UUID.randomUUID()}.png")
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
                Uri.fromFile(file)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun encodeImageToBase64(context: Context, uri: Uri): String? {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()

        val scaled = Bitmap.createScaledBitmap(bitmap, 512, 512, true)
        val outputStream = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.PNG, 85, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }
}
