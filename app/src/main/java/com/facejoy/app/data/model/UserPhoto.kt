package com.facejoy.app.data.model

import android.net.Uri

data class UserPhoto(
    val id: String,
    val uri: Uri,
    val title: String = "My Subject Photo",
    val timestamp: Long = System.currentTimeMillis()
)
