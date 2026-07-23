package com.facejoy.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Grid3x3
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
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
    onNavigateToReveal: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToGallery: () -> Unit
) {
    val activePhoto by viewModel.activePhoto.collectAsState()
    val wallet by viewModel.wallet.collectAsState()
    val selectedRecipe by viewModel.selectedRecipe.collectAsState()

    var isAutoMode by remember { mutableStateOf(true) } // true: Auto Step Wizard, false: Advanced Filters Array (No Sliders)
    var autoWizardStep by remember { mutableStateOf(1) } // 1: Selfie, 2: Vibe, 3: Frame, 4: Ready
    var showSettingsDrawer by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.selectPhoto(it)
            if (autoWizardStep == 1) autoWizardStep = 2 // Auto advance to Step 2!
        }
    }

    val themePacks = PresetLibrary.THEME_RECIPES
    val artStylePresets = PresetLibrary.ART_STYLES

    val aspectRatios = listOf(
        "1:1" to "1:1 Avatar",
        "9:16" to "9:16 Story",
        "4:5" to "4:5 Social"
    )

    val activeAccentComposeColor = try {
        Color(android.graphics.Color.parseColor(selectedRecipe.accentColor ?: "#00F2FE"))
    } catch (e: Exception) { NeonCyan }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // 1. Top Header Bar (Avatar Circle + Title + Credit Pill)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(2.dp, activeAccentComposeColor, CircleShape)
                        .background(DarkSurfaceVariant)
                        .clickable { galleryLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (activePhoto != null) {
                        AsyncImage(
                            model = activePhoto!!.uri,
                            contentDescription = "Active Subject Selfie",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = "LIVE STYLE CHANGER",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (isAutoMode) "Auto Mode • Step Wizard" else "Advanced Mode • Filter Array",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            CreditPill(
                credits = wallet.balance,
                onClick = onNavigateToWallet
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Mode Selector Bar: Auto Wizard vs Advanced Array
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkSurface)
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isAutoMode) NeonCyan else Color.Transparent)
                    .clickable { isAutoMode = true }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = if (isAutoMode) VoidBlack else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "⚡ Auto Step Wizard",
                        color = if (isAutoMode) VoidBlack else TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (!isAutoMode) NeonCyan else Color.Transparent)
                    .clickable { isAutoMode = false }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Grid3x3,
                        contentDescription = null,
                        tint = if (!isAutoMode) VoidBlack else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "🎛️ Filter Array",
                        color = if (!isAutoMode) VoidBlack else TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. AUTO MODE STEP WIZARD PIPELINE
        if (isAutoMode) {
            // Step Wizard Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    1 to "1. Selfie",
                    2 to "2. Vibe",
                    3 to "3. Frame",
                    4 to "4. Transform"
                ).forEach { (stepNum, stepLabel) ->
                    val isSelected = autoWizardStep == stepNum
                    val isCompleted = autoWizardStep > stepNum || (stepNum == 1 && activePhoto != null)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) NeonCyan else DarkSurface)
                            .border(
                                width = if (isCompleted && !isSelected) 1.dp else 0.dp,
                                color = if (isCompleted && !isSelected) EmeraldGreen else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { autoWizardStep = stepNum }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stepLabel,
                                color = if (isSelected) VoidBlack else TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (isCompleted && !isSelected) {
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Step Content Display
            when (autoWizardStep) {
                1 -> {
                    // Step 1: Pick Selfie
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Step 1: Upload Your Selfie Photo",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Select a clear front-facing face photo for optimal avatar AI generation",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(DarkSurfaceVariant)
                                .border(2.dp, activeAccentComposeColor, RoundedCornerShape(20.dp))
                                .clickable { galleryLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            if (activePhoto != null) {
                                AsyncImage(
                                    model = activePhoto!!.uri,
                                    contentDescription = "Active Selfie",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = NeonCyan,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Tap to Choose Photo", color = NeonCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { autoWizardStep = 2 },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = activePhoto != null,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                        ) {
                            Text("Next Step: Pick Vibe Style →", color = VoidBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                2 -> {
                    // Step 2: Pick 1-Tap Vibe Collection
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Step 2: Choose 1-Tap Vibe Style",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { viewModel.randomizeMixologistRecipe() }) {
                                Icon(imageVector = Icons.Default.Casino, contentDescription = "Surprise Me", tint = NeonCyan)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            themePacks.forEach { theme ->
                                val isSelected = selectedRecipe.themeRecipeSpec?.id == theme.id
                                val badgeColor = try { Color(android.graphics.Color.parseColor(theme.rarity.badgeColorHex)) } catch (e: Exception) { NeonCyan }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSelected) DarkSurfaceVariant else CardBackground)
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) NeonCyan else GlassBorder,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            viewModel.applyThemeRecipe(theme)
                                            autoWizardStep = 3 // Auto advance to Step 3!
                                        }
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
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
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = theme.title,
                                                    color = TextPrimary,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = theme.costumeDesc,
                                                color = TextSecondary,
                                                fontSize = 12.sp
                                            )
                                        }

                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(NeonCyan),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = VoidBlack,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { autoWizardStep = 3 },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                        ) {
                            Text("Next Step: Select Canvas Frame →", color = VoidBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                3 -> {
                    // Step 3: Select Canvas Frame
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Step 3: Select Canvas Frame Aspect Ratio",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Choose framing format for social media avatars or stories",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            aspectRatios.forEach { (ratioKey, ratioLabel) ->
                                val isSelected = selectedRecipe.aspectRatio == ratioKey
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isSelected) DarkSurfaceVariant else CardBackground)
                                        .border(if (isSelected) 2.dp else 1.dp, if (isSelected) NeonCyan else GlassBorder, RoundedCornerShape(14.dp))
                                        .clickable {
                                            viewModel.updateRecipeAspectRatio(ratioKey)
                                            autoWizardStep = 4
                                        }
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(imageVector = Icons.Default.Crop, contentDescription = null, tint = NeonCyan)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(ratioLabel, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                        if (isSelected) Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = NeonCyan)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { autoWizardStep = 4 },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                        ) {
                            Text("Next Step: Ready to Transform →", color = VoidBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                else -> {
                    // Step 4: Ready to Transform
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Step 4: Ready for Transformation!",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Style: ${PromptBuilder.getRecipeStyleName(selectedRecipe)} (${selectedRecipe.aspectRatio} Frame)",
                            color = NeonCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        NeonButton(
                            text = "⚡ TRANSFORM SELFIE NOW (1 Credit)",
                            onClick = {
                                viewModel.startGeneration()
                                onNavigateToReveal()
                            },
                            enabled = activePhoto != null && wallet.balance >= 1
                        )
                    }
                }
            }
        } else {
            // ADVANCED MODE: Clean Filter Array without Sliders!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Array of Style Filters (No Sliders)",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap to apply",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                artStylePresets.chunked(2).forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowPresets.forEach { preset ->
                            val isSelected = selectedRecipe.artStyleId == preset.id && selectedRecipe.themeRecipeSpec == null

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) DarkSurfaceVariant else CardBackground)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) NeonCyan else GlassBorder,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { viewModel.updateRecipeArtStyle(preset.id) }
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = preset.label,
                                            color = if (isSelected) NeonCyan else TextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(NeonCyan),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = VoidBlack,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = preset.description,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        lineHeight = 14.sp
                                    )
                                }
                            }
                        }
                        if (rowPresets.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            NeonButton(
                text = "🎨 SAVE STYLE TO AVATAR (1 Credit)",
                onClick = {
                    viewModel.startGeneration()
                    onNavigateToReveal()
                },
                enabled = activePhoto != null && wallet.balance >= 1
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Bottom Control Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onNavigateToGallery,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
            ) {
                Icon(
                    imageVector = Icons.Default.Collections,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "PREVIEW AVATAR",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = { showSettingsDrawer = !showSettingsDrawer },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "CANVAS FRAME",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Expandable Filter Settings Panel
        AnimatedVisibility(visible = showSettingsDrawer) {
            Column(modifier = Modifier.padding(top = 14.dp)) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Canvas Frame & Aspect Ratio",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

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
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}
