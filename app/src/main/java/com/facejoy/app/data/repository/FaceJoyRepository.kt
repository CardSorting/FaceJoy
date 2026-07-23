package com.facejoy.app.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import com.facejoy.app.data.engine.CloudAiEngine
import com.facejoy.app.data.engine.LocalImageProcessor
import com.facejoy.app.data.model.CreditTransaction
import com.facejoy.app.data.model.CreditWallet
import com.facejoy.app.data.model.TransformedAvatar
import com.facejoy.app.data.model.UserPhoto
import com.facejoy.app.data.model.VariationRecipe
import com.facejoy.app.domain.PresetLibrary
import com.facejoy.app.domain.PromptBuilder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class FaceJoyRepository(private val context: Context) {

    private val _activePhoto = MutableStateFlow<UserPhoto?>(null)
    val activePhoto: StateFlow<UserPhoto?> = _activePhoto.asStateFlow()

    private val _transformedAvatars = MutableStateFlow<List<TransformedAvatar>>(emptyList())
    val transformedAvatars: StateFlow<List<TransformedAvatar>> = _transformedAvatars.asStateFlow()

    private val _wallet = MutableStateFlow(CreditWallet())
    val wallet: StateFlow<CreditWallet> = _wallet.asStateFlow()

    private val _apiKey = MutableStateFlow("REDACTED_SECRET")
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _useCloudAi = MutableStateFlow(true)
    val useCloudAi: StateFlow<Boolean> = _useCloudAi.asStateFlow()

    private val _savedCustomRecipes = MutableStateFlow<List<VariationRecipe>>(emptyList())
    val savedCustomRecipes: StateFlow<List<VariationRecipe>> = _savedCustomRecipes.asStateFlow()

    init {
        // Create initial default sample portrait so the user can test immediately!
        createInitialSamplePhoto()
    }

    fun saveCustomRecipe(recipe: VariationRecipe, name: String) {
        val saved = recipe.copy(
            id = UUID.randomUUID().toString(),
            customName = name.ifBlank { "My Custom Style" },
            isCustomSaved = true
        )
        _savedCustomRecipes.value = listOf(saved) + _savedCustomRecipes.value
    }

    fun deleteCustomRecipe(recipeId: String) {
        _savedCustomRecipes.value = _savedCustomRecipes.value.filter { it.id != recipeId }
    }

    fun setActivePhoto(uri: Uri) {
        _activePhoto.value = UserPhoto(
            id = UUID.randomUUID().toString(),
            uri = uri
        )
    }

    fun updateApiKey(key: String) {
        _apiKey.value = key
    }

    fun setUseCloudAi(enabled: Boolean) {
        _useCloudAi.value = enabled
    }

    fun claimRefill(): Boolean {
        val currentWallet = _wallet.value
        if (!currentWallet.canClaimDrip) return false

        val newBalance = (currentWallet.balance + currentWallet.dripAmount).coerceAtMost(currentWallet.cap)
        val newTx = CreditTransaction(
            id = UUID.randomUUID().toString(),
            amount = currentWallet.dripAmount,
            description = "Claimed Timed Refill"
        )

        _wallet.value = currentWallet.copy(
            balance = newBalance,
            lastRefillTimestamp = System.currentTimeMillis(),
            history = listOf(newTx) + currentWallet.history
        )
        return true
    }

    fun toggleFavorite(avatarId: String) {
        _transformedAvatars.value = _transformedAvatars.value.map { avatar ->
            if (avatar.id == avatarId) avatar.copy(isFavorite = !avatar.isFavorite) else avatar
        }
    }

    suspend fun generateAvatar(
        recipe: VariationRecipe,
        onProgressUpdate: (String, Float) -> Unit
    ): TransformedAvatar {
        val photo = _activePhoto.value
            ?: throw IllegalStateException("No active photo selected. Please select a photo first!")

        val currentWallet = _wallet.value
        if (currentWallet.balance < 1) {
            throw IllegalStateException("Insufficient credits! Please claim a refill or wait for your balance to recharge.")
        }

        val prompt = PromptBuilder.buildRecipePrompt(recipe)
        val styleName = PromptBuilder.getRecipeStyleName(recipe)

        val outputUri = if (_useCloudAi.value) {
            CloudAiEngine.generateWithCloudAi(context, _apiKey.value.ifBlank { null }, photo.uri, recipe, onProgressUpdate)
        } else {
            onProgressUpdate("Encoding facial landmark contour...", 0.3f)
            kotlinx.coroutines.delay(400)
            onProgressUpdate("Applying recipe style filters...", 0.65f)
            kotlinx.coroutines.delay(400)
            onProgressUpdate("Finalizing avatar high-res output...", 0.9f)
            LocalImageProcessor.processRecipeLocal(context, photo.uri, recipe)
        }

        // Deduct 1 credit
        val newBalance = currentWallet.balance - 1
        val newTx = CreditTransaction(
            id = UUID.randomUUID().toString(),
            amount = -1,
            description = "Avatar Transformation ($styleName)"
        )
        _wallet.value = currentWallet.copy(
            balance = newBalance,
            history = listOf(newTx) + currentWallet.history
        )

        val newAvatar = TransformedAvatar(
            id = UUID.randomUUID().toString(),
            title = "$styleName Avatar",
            styleName = styleName,
            originalPhotoUri = photo.uri,
            transformedImageUri = outputUri,
            recipe = recipe,
            synthesizedPrompt = prompt,
            isCloudGenerated = _useCloudAi.value && _apiKey.value.isNotBlank()
        )

        _transformedAvatars.value = listOf(newAvatar) + _transformedAvatars.value
        return newAvatar
    }

    private fun createInitialSamplePhoto() {
        try {
            val size = 800
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Warm gradient background
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            bgPaint.color = Color.rgb(40, 50, 75)
            canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

            // Draw stylized default face outline
            val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(240, 200, 175)
            }
            canvas.drawCircle(size / 2f, size * 0.45f, 180f, facePaint)

            // Eyes
            val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(40, 60, 90)
            }
            canvas.drawCircle(size * 0.42f, size * 0.42f, 22f, eyePaint)
            canvas.drawCircle(size * 0.58f, size * 0.42f, 22f, eyePaint)

            // Smile
            val smilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(200, 100, 100)
                style = Paint.Style.STROKE
                strokeWidth = 10f
            }
            canvas.drawArc(
                size * 0.42f, size * 0.45f, size * 0.58f, size * 0.55f,
                0f, 180f, false, smilePaint
            )

            val file = File(context.cacheDir, "sample_subject.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            _activePhoto.value = UserPhoto(
                id = "sample_1",
                uri = Uri.fromFile(file),
                title = "Demo Subject Portrait"
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
