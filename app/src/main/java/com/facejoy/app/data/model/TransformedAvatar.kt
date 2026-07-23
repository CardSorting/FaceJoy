package com.facejoy.app.data.model

import android.net.Uri

data class TransformedAvatar(
    val id: String,
    val title: String,
    val styleName: String,
    val originalPhotoUri: Uri?,
    val transformedImageUri: Uri,
    val recipe: VariationRecipe,
    val synthesizedPrompt: String,
    val createdAt: Long = System.currentTimeMillis(),
    val creditsUsed: Int = 1,
    val isFavorite: Boolean = false,
    val isCloudGenerated: Boolean = false
)
