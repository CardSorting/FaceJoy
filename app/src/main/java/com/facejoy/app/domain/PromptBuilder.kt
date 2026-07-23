package com.facejoy.app.domain

import com.facejoy.app.data.model.VariationRecipe

object PromptBuilder {

    /**
     * Synthesizes a high-precision multi-layered recipe prompt.
     * Ports the exact section-based sentence synthesis logic from avatar-no-main/src/lib/gacha/recipes.ts.
     */
    fun buildRecipePrompt(
        recipe: VariationRecipe,
        subjectName: String = "the subject"
    ): String {
        val themeSpec = recipe.themeRecipeSpec
        val sentences = mutableListOf<String>()

        if (themeSpec != null) {
            val styleName = themeSpec.title
            sentences.add("Transform this portrait into $styleName gacha collectible PFP style.")
            sentences.add("Preserve $subjectName's exact face, bone structure, eye shape, hairstyle, and pose from the reference image.")
            sentences.add("Edit scope: apply recipe costume, accessories, VFX, micro-details, and background only — do not replace or genericize the subject.")

            sentences.add(naturalSentence("Background", themeSpec.backgroundDesc))
            sentences.add(naturalSentence("Costume", themeSpec.costumeDesc))

            val accText = buildString {
                append(themeSpec.primaryAccessory)
                if (!themeSpec.secondaryAccessory.isNullOrBlank()) append(", ${themeSpec.secondaryAccessory}")
            }
            sentences.add(naturalSentence("Accessories", accText))

            themeSpec.microDetails?.let { if (it.isNotBlank()) sentences.add(naturalSentence("Micro Details", it)) }
            themeSpec.materialNotes?.let { if (it.isNotBlank()) sentences.add(naturalSentence("Materials", it)) }
            sentences.add(naturalSentence("VFX", themeSpec.vfxDesc))
            themeSpec.additionalElements?.let { if (it.isNotBlank()) sentences.add(naturalSentence("Additional Elements", it)) }
            sentences.add(naturalSentence("Facial Expression", themeSpec.expressionDesc))
            sentences.add("Accent Color Palette: Highlights in ${themeSpec.accentColorHex}.")
        } else {
            val artStyle = PresetLibrary.ART_STYLES.find { it.id == recipe.artStyleId }
            val comp = PresetLibrary.COMPOSITIONS.find { it.id == recipe.compositionId }
            val bg = PresetLibrary.BACKGROUNDS.find { it.id == recipe.backgroundId }
            val expr = PresetLibrary.EXPRESSIONS.find { it.id == recipe.expressionId }
            val acc = PresetLibrary.ACCESSORIES.find { it.id == recipe.accessoryId }
            val vfx = PresetLibrary.VFX.find { it.id == recipe.vfxId }

            val styleName = artStyle?.label ?: "Custom Avatar"

            sentences.add("Transform this portrait into $styleName collectible PFP style.")
            sentences.add("Preserve $subjectName's exact face, bone structure, eye shape, hairstyle, and pose from the reference image.")
            sentences.add("Edit scope: apply recipe styling, costume, accessories, VFX, and background only — do not replace or genericize the subject.")

            artStyle?.let { sentences.add(naturalSentence("Art Style", it.recipeHint)) }
            comp?.let { sentences.add(naturalSentence("Composition", it.recipeHint)) }
            bg?.let { sentences.add(naturalSentence("Background", it.recipeHint)) }
            expr?.let { sentences.add(naturalSentence("Facial Expression", it.recipeHint)) }
            acc?.let { if (it.id != "none") sentences.add(naturalSentence("Accessories", it.recipeHint)) }
            vfx?.let { if (it.id != "none") sentences.add(naturalSentence("VFX", it.recipeHint)) }

            recipe.accentColor?.let { sentences.add("Accent Color Palette: Highlights in $it.") }
            recipe.customPromptExtra?.let { extra -> if (extra.isNotBlank()) sentences.add("Extra details: $extra.") }
        }

        sentences.add("Square 1:1 solo avatar portrait, masterpiece, best quality, highly detailed.")

        return sentences.joinToString(" ")
    }

    fun getRecipeStyleName(recipe: VariationRecipe): String {
        return recipe.themeRecipeSpec?.title
            ?: PresetLibrary.ART_STYLES.find { it.id == recipe.artStyleId }?.label
            ?: "Custom Edit"
    }

    private fun naturalSentence(label: String, text: String): String {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return ""
        val key = label.lowercase()
        val sentenceStr = when {
            key == "background" && !trimmed.lowercase().startsWith("background") -> "Background featuring $trimmed"
            key == "costume" && !trimmed.lowercase().startsWith("wearing") -> "Wearing costume: $trimmed"
            key == "accessories" && !trimmed.lowercase().startsWith("accessories") -> "Accessories include $trimmed"
            key == "micro details" -> "Micro details: $trimmed"
            key == "materials" -> "Materials: $trimmed"
            key == "vfx" && !trimmed.lowercase().startsWith("vfx") -> "Visual effects: $trimmed"
            key == "facial expression" && !trimmed.lowercase().startsWith("facial") -> "Facial expression showing $trimmed"
            key == "additional elements" && !trimmed.lowercase().startsWith("additional") -> "Additional elements include $trimmed"
            else -> trimmed
        }
        return if (sentenceStr.endsWith(".")) sentenceStr else "$sentenceStr."
    }
}
