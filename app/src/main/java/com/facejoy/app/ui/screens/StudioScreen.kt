package com.facejoy.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.facejoy.app.data.model.StylePreset
import com.facejoy.app.domain.PresetLibrary
import com.facejoy.app.domain.PromptBuilder
import com.facejoy.app.ui.components.GlassCard
import com.facejoy.app.ui.components.NeonButton
import com.facejoy.app.ui.theme.*
import com.facejoy.app.ui.viewmodel.MainViewModel
import kotlin.math.roundToInt

@Composable
fun StudioScreen(
    viewModel: MainViewModel,
    onNavigateToReveal: () -> Unit
) {
    val context = LocalContext.current
    val selectedRecipe by viewModel.selectedRecipe.collectAsState()
    val activePhoto by viewModel.activePhoto.collectAsState()
    val wallet by viewModel.wallet.collectAsState()

    var activeTab by remember { mutableStateOf(1) } // 1: Style, 2: Outfit, 3: World, 4: Effects
    var showFineTune by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var customRecipeName by remember { mutableStateOf("") }

    val activeAccentComposeColor = try {
        Color(android.graphics.Color.parseColor(selectedRecipe.accentColor ?: "#00F2FE"))
    } catch (e: Exception) { NeonCyan }

    val currentPresets: List<StylePreset> = when (activeTab) {
        1 -> PresetLibrary.ART_STYLES
        2 -> PresetLibrary.ACCESSORIES
        3 -> PresetLibrary.BACKGROUNDS
        else -> PresetLibrary.VFX
    }

    val accentColors = listOf(
        "#00F2FE" to NeonCyan,
        "#4FACFE" to ElectricBlue,
        "#FF2A85" to HotPink,
        "#FFB300" to GlowingAmber,
        "#7F00FF" to NeonPurple,
        "#00E676" to EmeraldGreen
    )

    val aspectRatios = listOf(
        "1:1" to "1:1 Avatar",
        "9:16" to "9:16 Story",
        "4:5" to "4:5 Social"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // 1. Hero Live Preview Header (Clean & Uncluttered)
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = activeAccentComposeColor
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .border(2.dp, activeAccentComposeColor, CircleShape)
                            .background(DarkSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (activePhoto != null) {
                            AsyncImage(
                                model = activePhoto?.uri,
                                contentDescription = "Active Subject",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(24.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = PromptBuilder.getRecipeStyleName(selectedRecipe),
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap options below to mix your avatar",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Row {
                    IconButton(onClick = { viewModel.randomizeMixologistRecipe() }) {
                        Icon(
                            imageVector = Icons.Default.Casino,
                            contentDescription = "Magic Randomizer",
                            tint = NeonCyan,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Clean 4-Category Segmented Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                1 to "🎨 Style",
                2 to "👔 Outfit",
                3 to "🌌 World",
                4 to "✨ Effects"
            ).forEach { (tabNum, tabLabel) ->
                val isSelected = activeTab == tabNum
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) NeonCyan else DarkSurface)
                        .clickable { activeTab = tabNum }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tabLabel,
                        color = if (isSelected) VoidBlack else TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Clear Choice Cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            currentPresets.forEach { preset ->
                val isSelected = when (activeTab) {
                    1 -> selectedRecipe.artStyleId == preset.id && selectedRecipe.themeRecipeSpec == null
                    2 -> selectedRecipe.accessoryId == preset.id && selectedRecipe.themeRecipeSpec == null
                    3 -> selectedRecipe.backgroundId == preset.id && selectedRecipe.themeRecipeSpec == null
                    else -> selectedRecipe.vfxId == preset.id && selectedRecipe.themeRecipeSpec == null
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) DarkSurfaceVariant else CardBackground)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) NeonCyan else GlassBorder,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            when (activeTab) {
                                1 -> viewModel.updateRecipeArtStyle(preset.id)
                                2 -> viewModel.updateRecipeAccessory(preset.id)
                                3 -> viewModel.updateRecipeBackground(preset.id)
                                else -> viewModel.updateRecipeVfx(preset.id)
                            }
                        }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.label,
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = preset.description,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Optional Fine-Tune Expandable Adjustments (Uncluttered UX)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DarkSurface)
                .clickable { showFineTune = !showFineTune }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Fine-Tune Adjustments (Frame, Glow, Save)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(if (showFineTune) "Hide ▲" else "Show ▼", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        AnimatedVisibility(visible = showFineTune) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                // Canvas Frame Aspect Ratio
                Text("Canvas Frame", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    aspectRatios.forEach { (ratioKey, ratioLabel) ->
                        val isSelected = selectedRecipe.aspectRatio == ratioKey
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) NeonCyan else DarkSurfaceVariant)
                                .clickable { viewModel.updateRecipeAspectRatio(ratioKey) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(ratioLabel, color = if (isSelected) VoidBlack else TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Transformation Strength Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Transformation Strength", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("${(selectedRecipe.styleIntensity * 100).roundToInt()}%", color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = selectedRecipe.styleIntensity,
                    onValueChange = { viewModel.updateRecipeStyleIntensity(it) },
                    valueRange = 0.2f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Accent Color Swatches
                Text("Accent Glow Color", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    accentColors.forEach { (hexStr, composeColor) ->
                        val isSelected = selectedRecipe.accentColor == hexStr
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(composeColor)
                                .border(if (isSelected) 3.dp else 0.dp, Color.White, CircleShape)
                                .clickable { viewModel.updateRecipeAccentColor(hexStr) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = VoidBlack, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Row: Save Preset & Copy Code
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.Bookmark, contentDescription = null, tint = GlowingAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save Preset", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            val promptText = PromptBuilder.buildRecipePrompt(selectedRecipe)
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Recipe Code", promptText))
                            Toast.makeText(context, "Recipe code copied!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy Code", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 5. Main Action Button
        NeonButton(
            text = "Transform Selfie (1 Credit)",
            onClick = {
                viewModel.startGeneration()
                onNavigateToReveal()
            },
            enabled = activePhoto != null && wallet.balance >= 1
        )

        Spacer(modifier = Modifier.height(30.dp))
    }

    // Save Preset Modal Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Custom Preset", color = TextPrimary) },
            text = {
                Column {
                    Text("Enter a name for your custom recipe:", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customRecipeName,
                        onValueChange = { customRecipeName = it },
                        placeholder = { Text("e.g. My Cyber Samurai", color = TextMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCustomRecipe(customRecipeName)
                        showSaveDialog = false
                        customRecipeName = ""
                        Toast.makeText(context, "Saved to My Presets!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                ) {
                    Text("Save Preset", color = VoidBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = DarkSurface
        )
    }
}
