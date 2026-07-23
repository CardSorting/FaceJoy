package com.facejoy.app.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.facejoy.app.data.model.ThemeRecipeSpec
import com.facejoy.app.data.model.TransformedAvatar
import com.facejoy.app.data.model.VariationRecipe
import com.facejoy.app.data.repository.FaceJoyRepository
import com.facejoy.app.domain.PresetLibrary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class GenerationState {
    object Idle : GenerationState()
    data class Generating(val statusMessage: String, val progress: Float) : GenerationState()
    data class Success(val avatar: TransformedAvatar) : GenerationState()
    data class Error(val message: String) : GenerationState()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repository = FaceJoyRepository(application)

    val activePhoto = repository.activePhoto
    val transformedAvatars = repository.transformedAvatars
    val wallet = repository.wallet
    val apiKey = repository.apiKey
    val useCloudAi = repository.useCloudAi
    val savedCustomRecipes = repository.savedCustomRecipes

    private val _selectedRecipe = MutableStateFlow(VariationRecipe())
    val selectedRecipe: StateFlow<VariationRecipe> = _selectedRecipe.asStateFlow()

    private val _generationState = MutableStateFlow<GenerationState>(GenerationState.Idle)
    val generationState: StateFlow<GenerationState> = _generationState.asStateFlow()

    private val _selectedAvatarDetail = MutableStateFlow<TransformedAvatar?>(null)
    val selectedAvatarDetail: StateFlow<TransformedAvatar?> = _selectedAvatarDetail.asStateFlow()

    fun selectPhoto(uri: Uri) {
        repository.setActivePhoto(uri)
    }

    fun updateRecipe(recipe: VariationRecipe) {
        _selectedRecipe.value = recipe
    }

    fun saveCustomRecipe(name: String) {
        repository.saveCustomRecipe(_selectedRecipe.value, name)
    }

    fun deleteCustomRecipe(recipeId: String) {
        repository.deleteCustomRecipe(recipeId)
    }

    fun remixAvatar(avatar: TransformedAvatar) {
        _selectedRecipe.value = avatar.recipe
        avatar.originalPhotoUri?.let { repository.setActivePhoto(it) }
    }

    fun applyThemeRecipe(themeSpec: ThemeRecipeSpec) {
        _selectedRecipe.value = VariationRecipe(
            artStyleId = themeSpec.artStyleId,
            accentColor = themeSpec.accentColorHex,
            themeRecipeSpec = themeSpec
        )
    }

    fun randomizeMixologistRecipe() {
        val randomTheme = PresetLibrary.getRandomThemeRecipe()
        applyThemeRecipe(randomTheme)
    }

    fun updateRecipeArtStyle(styleId: String) {
        _selectedRecipe.value = _selectedRecipe.value.copy(
            artStyleId = styleId,
            themeRecipeSpec = null
        )
    }

    fun updateRecipeComposition(compId: String) {
        _selectedRecipe.value = _selectedRecipe.value.copy(
            compositionId = compId,
            themeRecipeSpec = null
        )
    }

    fun updateRecipeBackground(bgId: String) {
        _selectedRecipe.value = _selectedRecipe.value.copy(
            backgroundId = bgId,
            themeRecipeSpec = null
        )
    }

    fun updateRecipeExpression(exprId: String) {
        _selectedRecipe.value = _selectedRecipe.value.copy(
            expressionId = exprId,
            themeRecipeSpec = null
        )
    }

    fun updateRecipeAccessory(accId: String?) {
        _selectedRecipe.value = _selectedRecipe.value.copy(
            accessoryId = accId,
            themeRecipeSpec = null
        )
    }

    fun updateRecipeVfx(vfxId: String?) {
        _selectedRecipe.value = _selectedRecipe.value.copy(
            vfxId = vfxId,
            themeRecipeSpec = null
        )
    }

    fun updateRecipeAccentColor(colorHex: String?) {
        _selectedRecipe.value = _selectedRecipe.value.copy(accentColor = colorHex)
    }

    fun updateRecipeStyleIntensity(intensity: Float) {
        _selectedRecipe.value = _selectedRecipe.value.copy(styleIntensity = intensity.coerceIn(0.2f, 1.0f))
    }

    fun updateRecipeAspectRatio(aspectRatio: String) {
        _selectedRecipe.value = _selectedRecipe.value.copy(aspectRatio = aspectRatio)
    }

    fun setApiKey(key: String) {
        repository.updateApiKey(key)
    }

    fun setCloudAiEnabled(enabled: Boolean) {
        repository.setUseCloudAi(enabled)
    }

    fun claimRefill() {
        repository.claimRefill()
    }

    fun toggleFavorite(avatarId: String) {
        repository.toggleFavorite(avatarId)
    }

    fun openAvatarDetail(avatar: TransformedAvatar?) {
        _selectedAvatarDetail.value = avatar
    }

    fun startGeneration() {
        viewModelScope.launch {
            _generationState.value = GenerationState.Generating("Initializing generation pipeline...", 0.1f)
            try {
                val result = repository.generateAvatar(_selectedRecipe.value) { msg, progress ->
                    _generationState.value = GenerationState.Generating(msg, progress)
                }
                _generationState.value = GenerationState.Success(result)
            } catch (e: Exception) {
                _generationState.value = GenerationState.Error(e.message ?: "Generation failed.")
            }
        }
    }

    fun resetGenerationState() {
        _generationState.value = GenerationState.Idle
    }
}
