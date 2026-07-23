package com.facejoy.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.facejoy.app.data.model.RecipeThemePack
import com.facejoy.app.data.model.ThemeRecipeSpec
import com.facejoy.app.data.model.StylePreset
import com.facejoy.app.data.model.UserPhoto
import com.facejoy.app.data.model.VariationRecipe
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

    var isAutoMode by remember { mutableStateOf(true) }
    var autoWizardStep by remember { mutableStateOf(1) }
    var showSettingsDrawer by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.selectPhoto(it)
            if (autoWizardStep == 1) autoWizardStep = 2
        }
    }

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

        // Header Bar
        HeaderBar(
            activePhoto = activePhoto,
            accentColor = activeAccentComposeColor,
            isAutoMode = isAutoMode,
            credits = wallet.balance,
            onPickPhoto = { galleryLauncher.launch("image/*") },
            onNavigateToWallet = onNavigateToWallet
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Mode Switcher Bar
        ModeSwitcherBar(
            isAutoMode = isAutoMode,
            onToggleMode = { isAutoMode = it }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Central Stage Container with Smooth Animations & Unclipped Height
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 440.dp)
                .animateContentSize()
        ) {
            if (isAutoMode) {
                AutoWizardSection(
                    step = autoWizardStep,
                    activePhoto = activePhoto,
                    selectedRecipe = selectedRecipe,
                    accentColor = activeAccentComposeColor,
                    onStepChange = { autoWizardStep = it },
                    onPickPhoto = { galleryLauncher.launch("image/*") },
                    onSelectAspect = { aspect ->
                        viewModel.updateRecipeAspectRatio(aspect)
                        autoWizardStep = 3
                    }
                )
            } else {
                AdvancedFilterSection(
                    selectedRecipe = selectedRecipe,
                    onSelectStyle = { styleId -> viewModel.updateRecipeArtStyle(styleId) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Anchored Action Dock (Permanent Unchanging Y-Position)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val ctaText = when {
                isAutoMode && autoWizardStep == 1 -> if (activePhoto != null) "Next Step: Select Canvas Frame →" else "📷 Select Face Selfie Photo"
                isAutoMode && autoWizardStep == 2 -> "Next Step: Ready to Transform →"
                else -> "⚡ TRANSFORM SELFIE NOW (1 Credit)"
            }

            val ctaEnabled = when {
                isAutoMode && autoWizardStep == 1 -> activePhoto != null
                isAutoMode && autoWizardStep == 2 -> true
                else -> activePhoto != null && wallet.balance >= 1
            }

            NeonButton(
                text = ctaText,
                onClick = {
                    if (isAutoMode && autoWizardStep == 1) {
                        if (activePhoto == null) galleryLauncher.launch("image/*") else autoWizardStep = 2
                    } else if (isAutoMode && autoWizardStep == 2) {
                        autoWizardStep = 3
                    } else {
                        viewModel.startGeneration()
                        onNavigateToReveal()
                    }
                },
                enabled = ctaEnabled
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Action Pills (Preview Avatar & Canvas Frame)
            BottomActionBar(
                showDrawer = showSettingsDrawer,
                selectedRecipe = selectedRecipe,
                aspectRatios = aspectRatios,
                onToggleDrawer = { showSettingsDrawer = !showSettingsDrawer },
                onNavigateToGallery = onNavigateToGallery,
                onSelectAspectRatio = { viewModel.updateRecipeAspectRatio(it) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun HeaderBar(
    activePhoto: UserPhoto?,
    accentColor: Color,
    isAutoMode: Boolean,
    credits: Int,
    onPickPhoto: () -> Unit,
    onNavigateToWallet: () -> Unit
) {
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
                    .border(2.dp, accentColor, CircleShape)
                    .background(DarkSurfaceVariant)
                    .clickable { onPickPhoto() },
                contentAlignment = Alignment.Center
            ) {
                if (activePhoto != null) {
                    AsyncImage(
                        model = activePhoto.uri,
                        contentDescription = "Selfie",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(22.dp))
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text("GAL-X STUDIO", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text(
                    text = if (isAutoMode) "Auto Mode • 3-Step Wizard" else "Advanced Mode • Filter Array",
                    color = NeonCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        CreditPill(credits = credits, onClick = onNavigateToWallet)
    }
}

@Composable
private fun ModeSwitcherBar(
    isAutoMode: Boolean,
    onToggleMode: (Boolean) -> Unit
) {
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
                .clickable { onToggleMode(true) }
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = if (isAutoMode) VoidBlack else TextSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("⚡ Auto Step Wizard", color = if (isAutoMode) VoidBlack else TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (!isAutoMode) NeonCyan else Color.Transparent)
                .clickable { onToggleMode(false) }
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Grid3x3, contentDescription = null, tint = if (!isAutoMode) VoidBlack else TextSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("🎛️ Filter Array", color = if (!isAutoMode) VoidBlack else TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AutoWizardSection(
    step: Int,
    activePhoto: UserPhoto?,
    selectedRecipe: VariationRecipe,
    accentColor: Color,
    onStepChange: (Int) -> Unit,
    onPickPhoto: () -> Unit,
    onSelectAspect: (String) -> Unit
) {
    Column {
        // 3-Step Indicators Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(1 to "1. Selfie", 2 to "2. Frame", 3 to "3. Ready").forEach { (stepNum, stepLabel) ->
                val isSelected = step == stepNum
                val isCompleted = step > stepNum || (stepNum == 1 && activePhoto != null)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) NeonCyan else DarkSurface)
                        .border(1.dp, if (isCompleted && !isSelected) EmeraldGreen else Color.Transparent, RoundedCornerShape(12.dp))
                        .clickable { onStepChange(stepNum) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stepLabel, color = if (isSelected) VoidBlack else TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        if (isCompleted && !isSelected) {
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (step) {
            1 -> StepOneCard(activePhoto = activePhoto, accentColor = accentColor, onPickPhoto = onPickPhoto)
            2 -> StepTwoFrameCard(selectedRecipe = selectedRecipe, onSelectAspect = onSelectAspect)
            else -> StepThreeReadyCard(activePhoto = activePhoto, selectedRecipe = selectedRecipe)
        }
    }
}

@Composable
private fun StepOneCard(
    activePhoto: UserPhoto?,
    accentColor: Color,
    onPickPhoto: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Step 1: Upload Your Selfie Photo", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Select a clear front-facing face photo for optimal avatar AI generation", color = TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DarkSurfaceVariant)
                .border(2.dp, accentColor, RoundedCornerShape(20.dp))
                .clickable { onPickPhoto() },
            contentAlignment = Alignment.Center
        ) {
            if (activePhoto != null) {
                AsyncImage(model = activePhoto.uri, contentDescription = "Active Selfie", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.AddPhotoAlternate, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Tap to Choose Photo", color = NeonCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StepTwoFrameCard(
    selectedRecipe: VariationRecipe,
    onSelectAspect: (String) -> Unit
) {
    val aspectRatios = listOf("1:1" to "1:1 Avatar", "9:16" to "9:16 Story", "4:5" to "4:5 Social")

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Step 2: Select Canvas Frame Aspect Ratio", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Choose framing format for social media avatars or stories", color = TextSecondary, fontSize = 12.sp)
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
                        .clickable { onSelectAspect(ratioKey) }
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
    }
}

@Composable
private fun StepThreeReadyCard(
    activePhoto: UserPhoto?,
    selectedRecipe: VariationRecipe
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Step 3: Ready for Transformation!", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text("Canvas Frame: ${selectedRecipe.aspectRatio}", color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(DarkSurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (activePhoto != null) {
                AsyncImage(model = activePhoto.uri, contentDescription = "Ready Preview", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Text("Ready to Generate Avatar", color = TextSecondary, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun AdvancedFilterSection(
    selectedRecipe: VariationRecipe,
    onSelectStyle: (String) -> Unit
) {
    var currentPage by remember { mutableIntStateOf(0) }
    val pageSize = 4
    val totalPages = (PresetLibrary.ART_STYLES.size + pageSize - 1) / pageSize
    val currentStyles = PresetLibrary.ART_STYLES.drop(currentPage * pageSize).take(pageSize)

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Array of Style Filters (No Sliders)", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            
            // Interactive Header Pagination Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                IconButton(
                    onClick = { if (currentPage > 0) currentPage-- },
                    enabled = currentPage > 0,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Prev Page", tint = if (currentPage > 0) NeonCyan else TextSecondary.copy(alpha = 0.3f), modifier = Modifier.size(16.dp))
                }
                Text("Page ${currentPage + 1} of $totalPages", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                IconButton(
                    onClick = { if (currentPage < totalPages - 1) currentPage++ },
                    enabled = currentPage < totalPages - 1,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next Page", tint = if (currentPage < totalPages - 1) NeonCyan else TextSecondary.copy(alpha = 0.3f), modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            currentStyles.chunked(2).forEach { rowPresets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowPresets.forEach { preset ->
                        val isSelected = selectedRecipe.artStyleId == preset.id && selectedRecipe.themeRecipeSpec == null
                        val context = LocalContext.current
                        val drawableName = "filter_${preset.id}"
                        val previewResId = context.resources.getIdentifier(drawableName, "drawable", context.packageName)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) DarkSurfaceVariant else CardBackground)
                                .border(if (isSelected) 2.dp else 1.dp, if (isSelected) NeonCyan else GlassBorder, RoundedCornerShape(16.dp))
                                .clickable { onSelectStyle(preset.id) }
                                .padding(10.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(preset.label, color = if (isSelected) NeonCyan else TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    if (isSelected) {
                                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(NeonCyan), contentAlignment = Alignment.Center) {
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = VoidBlack, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                if (previewResId != 0) {
                                    androidx.compose.foundation.Image(
                                        painter = painterResource(id = previewResId),
                                        contentDescription = preset.label,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(96.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(96.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DarkSurface),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(32.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(preset.description, color = TextSecondary, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                    if (rowPresets.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Pagination Bar with Dots & Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { if (currentPage > 0) currentPage-- },
                enabled = currentPage > 0,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (currentPage > 0) NeonCyan else GlassBorder)
            ) {
                Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Prev", tint = if (currentPage > 0) NeonCyan else TextSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Prev", color = if (currentPage > 0) TextPrimary else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            // Page Indicator Dots
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (0 until totalPages).forEach { pageIdx ->
                    val isCurrent = pageIdx == currentPage
                    Box(
                        modifier = Modifier
                            .size(if (isCurrent) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (isCurrent) NeonCyan else TextSecondary.copy(alpha = 0.4f))
                    )
                }
            }

            OutlinedButton(
                onClick = { if (currentPage < totalPages - 1) currentPage++ },
                enabled = currentPage < totalPages - 1,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (currentPage < totalPages - 1) NeonCyan else GlassBorder)
            ) {
                Text("Next", color = if (currentPage < totalPages - 1) TextPrimary else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next", tint = if (currentPage < totalPages - 1) NeonCyan else TextSecondary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun BottomActionBar(
    showDrawer: Boolean,
    selectedRecipe: VariationRecipe,
    aspectRatios: List<Pair<String, String>>,
    onToggleDrawer: () -> Unit,
    onNavigateToGallery: () -> Unit,
    onSelectAspectRatio: (String) -> Unit
) {
    Column {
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
                Icon(imageVector = Icons.Default.Collections, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("PREVIEW AVATAR", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onToggleDrawer,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
            ) {
                Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("CANVAS FRAME", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        AnimatedVisibility(visible = showDrawer) {
            Column(modifier = Modifier.padding(top = 14.dp)) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Canvas Frame & Aspect Ratio", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        aspectRatios.forEach { (ratioKey, ratioLabel) ->
                            val isSelected = selectedRecipe.aspectRatio == ratioKey
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) NeonCyan else DarkSurfaceVariant)
                                    .clickable { onSelectAspectRatio(ratioKey) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(ratioLabel, color = if (isSelected) VoidBlack else TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
