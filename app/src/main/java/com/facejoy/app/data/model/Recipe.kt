package com.facejoy.app.data.model

enum class RecipeRarity(val label: String, val badgeColorHex: String) {
    MYTHIC("MYTHIC", "#FFB300"),
    LEGENDARY("LEGENDARY", "#FF2A85"),
    EPIC("EPIC", "#7F00FF"),
    RARE("RARE", "#00F2FE")
}

enum class RecipeThemePack(val displayName: String, val description: String) {
    MYTHIC_BEASTS("Mythic Beasts", "Legendary creatures of dragon flame, sky, and primal myth"),
    CYBERPUNK_NEO("Cyberpunk Neo", "Holographic netrunners, chrome techwear, and neon cityscapes"),
    CELESTIAL_GODS("Celestial Pantheon", "Solar archons, starlight weavers, and cosmic deity portraits"),
    ANIME_FANTASY("Anime Fantasy", "Polished cel-shaded heroes, spirit summoners, and elemental mages"),
    GOTHIC_DARK("Gothic & Dark", "Vampire monarchs, blood moon sirens, and shadowy eldritch aesthetics"),
    STEAMPUNK("Steampunk Alchemy", "Brass gears, clockwork monocles, and alchemy steam haze")
}

data class ThemeRecipeSpec(
    val id: String,
    val title: String,
    val themePack: RecipeThemePack,
    val rarity: RecipeRarity,
    val backgroundDesc: String,
    val costumeDesc: String,
    val primaryAccessory: String,
    val secondaryAccessory: String? = null,
    val microDetails: String? = null,
    val materialNotes: String? = null,
    val vfxDesc: String,
    val additionalElements: String? = null,
    val expressionDesc: String,
    val accentColorHex: String = "#00F2FE",
    val artStyleId: String = "anime_clean",
    val iconDrawableResName: String = "vibe_dragon"
)

data class StylePreset(
    val id: String,
    val label: String,
    val description: String,
    val recipeHint: String,
    val category: PresetCategory,
    val iconName: String = "auto_awesome"
)

enum class PresetCategory(val displayName: String) {
    ART_STYLE("Art Style"),
    COMPOSITION("Composition"),
    BACKGROUND("Background"),
    EXPRESSION("Expression"),
    ACCESSORY("Accessory"),
    VFX("Visual Effects")
}

data class VariationRecipe(
    val id: String = java.util.UUID.randomUUID().toString(),
    val artStyleId: String = "anime_clean",
    val compositionId: String = "headshot",
    val backgroundId: String = "gradient_soft",
    val expressionId: String = "confident",
    val accessoryId: String? = null,
    val vfxId: String? = null,
    val accentColor: String? = null,
    val customPromptExtra: String? = null,
    val themeRecipeSpec: ThemeRecipeSpec? = null,
    val customName: String? = null,
    val isCustomSaved: Boolean = false,
    val styleIntensity: Float = 0.8f,
    val aspectRatio: String = "1:1"
)
