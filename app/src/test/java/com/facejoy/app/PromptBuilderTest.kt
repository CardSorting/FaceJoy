package com.facejoy.app

import com.facejoy.app.data.model.VariationRecipe
import com.facejoy.app.domain.PromptBuilder
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptBuilderTest {

    @Test
    fun testRecipeToPromptSynthesis() {
        val recipe = VariationRecipe(
            artStyleId = "cyberpunk",
            compositionId = "headshot",
            backgroundId = "neon_void",
            expressionId = "confident",
            accessoryId = "cyber_goggles",
            vfxId = "glitch_light",
            accentColor = "#00F2FE"
        )

        val prompt = PromptBuilder.buildRecipePrompt(recipe, "Alex")

        assertTrue("Prompt should contain subject name", prompt.contains("Alex"))
        assertTrue("Prompt should contain Cyberpunk style", prompt.contains("Cyberpunk"))
        assertTrue("Prompt should contain background hint", prompt.contains("neon rim lighting"))
        assertTrue("Prompt should preserve exact face", prompt.contains("Preserve Alex's exact face"))
        assertTrue("Prompt should contain accent color", prompt.contains("#00F2FE"))
    }
}
