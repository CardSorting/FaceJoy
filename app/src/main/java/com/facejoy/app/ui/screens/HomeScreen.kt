package com.facejoy.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.facejoy.app.data.model.RecipeThemePack
import com.facejoy.app.domain.PresetLibrary
import com.facejoy.app.domain.PromptBuilder
import com.facejoy.app.ui.components.CreditPill
import com.facejoy.app.ui.components.GlassCard
import com.facejoy.app.ui.components.NeonButton
import com.facejoy.app.ui.theme.*
import com.facejoy.app.ui.viewmodel.MainViewModel

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToStudio: () -> Unit,
    onNavigateToReveal: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToGallery: () -> Unit
) {
    val activePhoto by viewModel.activePhoto.collectAsState()
    val wallet by viewModel.wallet.collectAsState()
    val selectedRecipe by viewModel.selectedRecipe.collectAsState()
    val transformedAvatars by viewModel.transformedAvatars.collectAsState()
    val savedCustomRecipes by viewModel.savedCustomRecipes.collectAsState()

    var selectedPackFilter by remember { mutableStateOf<RecipeThemePack?>(null) }

    val filteredStylePacks = if (selectedPackFilter != null) {
        PresetLibrary.THEME_RECIPES.filter { it.themePack == selectedPackFilter }
    } else PresetLibrary.THEME_RECIPES

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.selectPhoto(it) }
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "FaceJoy",
                            color = TextPrimary,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "AI Recipe Avatar Studio",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                CreditPill(
                    credits = wallet.balance,
                    onClick = onNavigateToWallet
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Step 1: Selfie Selection Card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "1. Pick Your Selfie",
                        color = NeonCyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { galleryLauncher.launch("image/*") }) {
                        Text("Change Photo", color = TextPrimary, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkSurfaceVariant)
                        .clickable { galleryLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (activePhoto != null) {
                        AsyncImage(
                            model = activePhoto?.uri,
                            contentDescription = "Active Subject Selfie",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap to upload a selfie photo",
                                color = TextMuted,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Saved Custom Presets Row
            if (savedCustomRecipes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = null,
                        tint = GlowingAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "My Custom Saved Presets",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(savedCustomRecipes) { custom ->
                        val isSelected = selectedRecipe.id == custom.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) DarkSurfaceVariant else CardBackground)
                                .border(1.dp, if (isSelected) GlowingAmber else GlassBorder, RoundedCornerShape(12.dp))
                                .clickable { viewModel.updateRecipe(custom) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = custom.customName ?: "Saved Style",
                                color = if (isSelected) GlowingAmber else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Step 2: Style Packs & Category Filters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "2. Choose a Style Pack",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "1-tap avatar recipes & theme collections",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                IconButton(
                    onClick = { viewModel.randomizeMixologistRecipe() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = "Magic Randomizer",
                        tint = NeonCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Category Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedPackFilter == null,
                        onClick = { selectedPackFilter = null },
                        label = { Text("All Packs", fontSize = 12.sp) }
                    )
                }
                items(RecipeThemePack.values()) { pack ->
                    FilterChip(
                        selected = selectedPackFilter == pack,
                        onClick = { selectedPackFilter = if (selectedPackFilter == pack) null else pack },
                        label = { Text(pack.displayName, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Visual Style Pack Cards Carousel
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filteredStylePacks) { theme ->
                    val isSelected = selectedRecipe.themeRecipeSpec?.id == theme.id
                    val badgeColor = try { Color(android.graphics.Color.parseColor(theme.rarity.badgeColorHex)) } catch (e: Exception) { NeonCyan }

                    Box(
                        modifier = Modifier
                            .width(160.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) DarkSurfaceVariant else CardBackground)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) NeonCyan else GlassBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.applyThemeRecipe(theme) }
                            .padding(12.dp)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(badgeColor.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = theme.rarity.label,
                                    color = badgeColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = theme.title,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = theme.costumeDesc,
                                color = TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Active Style Summary Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonCyan.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Selected Style: ${PromptBuilder.getRecipeStyleName(selectedRecipe)}",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onNavigateToStudio) {
                        Text("Custom Lab >", color = NeonCyan, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = PromptBuilder.buildRecipePrompt(selectedRecipe),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 3
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Transform Call To Action
            NeonButton(
                text = "Transform Selfie (1 Credit)",
                onClick = {
                    viewModel.startGeneration()
                    onNavigateToReveal()
                },
                enabled = activePhoto != null && wallet.balance >= 1
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Recent Creations Grid Row
            if (transformedAvatars.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Avatars",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onNavigateToGallery) {
                        Text("View Gallery (${transformedAvatars.size})", color = NeonCyan, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(transformedAvatars.take(5)) { avatar ->
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.openAvatarDetail(avatar)
                                    onNavigateToGallery()
                                }
                        ) {
                            AsyncImage(
                                model = avatar.transformedImageUri,
                                contentDescription = avatar.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
