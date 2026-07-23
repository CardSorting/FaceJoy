package com.facejoy.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.facejoy.app.data.model.PresetCategory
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

    var wizardStep by remember { mutableStateOf(1) } // 1: Art Style, 2: Outfit & Headwear, 3: Background World, 4: Mood & Glow
    var searchQuery by remember { mutableStateOf("") }
    var showSaveDialog by remember { mutableStateOf(false) }
    var customRecipeName by remember { mutableStateOf("") }

    val stepTitle = when (wizardStep) {
        1 -> "Step 1: Choose Art Style"
        2 -> "Step 2: Choose Outfit & Headwear"
        3 -> "Step 3: Choose Background World"
        else -> "Step 4: Choose Mood & Glow Effects"
    }

    val currentCategoryPresets: List<StylePreset> = when (wizardStep) {
        1 -> PresetLibrary.ART_STYLES
        2 -> PresetLibrary.ACCESSORIES
        3 -> PresetLibrary.BACKGROUNDS
        else -> PresetLibrary.VFX
    }.filter {
        searchQuery.isBlank() || it.label.contains(searchQuery, ignoreCase = true) || it.description.contains(searchQuery, ignoreCase = true)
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
        "4:5" to "4:5 Social Feed"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Title Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Style Mixer",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row {
                IconButton(onClick = { showSaveDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = "Save Custom Preset",
                        tint = GlowingAmber,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = { viewModel.randomizeMixologistRecipe() }) {
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = "Magic Randomizer",
                        tint = NeonCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        Text(
            text = "Mix and match components to build your custom avatar style",
            color = TextSecondary,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Aspect Ratio Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Crop, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Aspect Ratio", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                aspectRatios.forEach { (ratioKey, ratioLabel) ->
                    val isSelected = selectedRecipe.aspectRatio == ratioKey
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) NeonCyan else DarkSurface)
                            .clickable { viewModel.updateRecipeAspectRatio(ratioKey) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = ratioLabel,
                            color = if (isSelected) VoidBlack else TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4-Step Wizard Navigation Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                1 to "1. Art Style",
                2 to "2. Outfit",
                3 to "3. World",
                4 to "4. Glow"
            ).forEach { (stepNum, stepLabel) ->
                val isSelected = wizardStep == stepNum
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) NeonCyan else DarkSurface)
                        .clickable { wizardStep = stepNum }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stepLabel,
                        color = if (isSelected) VoidBlack else TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search style components...", color = TextMuted, fontSize = 13.sp) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = TextMuted) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = GlassBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Step Content Header
        Text(
            text = stepTitle,
            color = TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Choice Cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            currentCategoryPresets.forEach { preset ->
                val isSelected = when (wizardStep) {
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
                            when (wizardStep) {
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

        Spacer(modifier = Modifier.height(20.dp))

        // Transformation Intensity Slider
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Style Transformation Intensity",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${(selectedRecipe.styleIntensity * 100).roundToInt()}%",
                    color = NeonCyan,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Slider(
                value = selectedRecipe.styleIntensity,
                onValueChange = { viewModel.updateRecipeStyleIntensity(it) },
                valueRange = 0.2f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = NeonCyan,
                    activeTrackColor = NeonCyan,
                    inactiveTrackColor = DarkSurfaceVariant
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Accent Color Palette
        Text(
            text = "Accent Color Glow",
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            accentColors.forEach { (hexStr, composeColor) ->
                val isSelected = selectedRecipe.accentColor == hexStr
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(composeColor)
                        .border(if (isSelected) 3.dp else 0.dp, Color.White, CircleShape)
                        .clickable { viewModel.updateRecipeAccentColor(hexStr) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = VoidBlack, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Magic Style Summary
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = NeonPurple
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Magic Style Summary",
                    color = NeonPurple,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = {
                    val promptText = PromptBuilder.buildRecipePrompt(selectedRecipe)
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("FaceJoy Recipe", promptText)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "Recipe code copied to clipboard!", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy Recipe Code", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = PromptBuilder.buildRecipePrompt(selectedRecipe),
                color = TextPrimary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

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
