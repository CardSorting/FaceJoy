package com.facejoy.app.domain

import com.facejoy.app.data.model.PresetCategory
import com.facejoy.app.data.model.RecipeRarity
import com.facejoy.app.data.model.RecipeThemePack
import com.facejoy.app.data.model.StylePreset
import com.facejoy.app.data.model.ThemeRecipeSpec

object PresetLibrary {

    // Curated 1-Tap Style Packs (Human-friendly consumer names & clear descriptions)
    val THEME_RECIPES = listOf(
        ThemeRecipeSpec(
            id = "pfp_dragon_sovereign",
            title = "Dragon Sovereign",
            themePack = RecipeThemePack.MYTHIC_BEASTS,
            rarity = RecipeRarity.MYTHIC,
            backgroundDesc = "volcanic cavern glow with drifting ember ash and molten rock reflections",
            costumeDesc = "scaled obsidian pauldrons and high collar of burnished dragon-scale mail along neckline and shoulders",
            primaryAccessory = "curved dragon horn crown fragment resting against the temple",
            secondaryAccessory = "gold dragon-claw ear cuff clasping the ear rim",
            microDetails = "faint golden scale freckles scattered along the cheekbones",
            materialNotes = "obsidian scale, molten gold, charred leather",
            vfxDesc = "embers spiraling from jawline with heat-shimmer distortion across cheeks",
            additionalElements = "faint spectral dragon silhouette coiling in background haze",
            expressionDesc = "regal predatory calm, slit-pupil golden eyes, faint smoke curling from nostrils",
            accentColorHex = "#FFB300",
            artStyleId = "anime_clean",
            iconDrawableResName = "vibe_dragon"
        ),
        ThemeRecipeSpec(
            id = "pfp_phoenix_reborn",
            title = "Phoenix Reborn",
            themePack = RecipeThemePack.MYTHIC_BEASTS,
            rarity = RecipeRarity.LEGENDARY,
            backgroundDesc = "sunrise sky gradient bleeding from deep amber into rose gold with feather-light bokeh",
            costumeDesc = "feathered flame collar with iridescent plume trim along shoulders and neckline",
            primaryAccessory = "phoenix-feather hair pin glowing softly at the temple",
            secondaryAccessory = "flame-motif ear cuff with warm amber crystal",
            microDetails = "golden ember freckles scattered across the cheeks",
            materialNotes = "iridescent feather, molten glass, warm gold",
            vfxDesc = "soft rebirth flame aura washing across the face without obscuring features",
            additionalElements = "floating ash feathers dissolving into light near the temples",
            expressionDesc = "serene reborn confidence, luminous amber eyes, gentle radiant smile",
            accentColorHex = "#FF2A85",
            artStyleId = "fantasy_epic",
            iconDrawableResName = "vibe_phoenix"
        ),
        ThemeRecipeSpec(
            id = "pfp_cyber_netrunner",
            title = "Cyber Netrunner",
            themePack = RecipeThemePack.CYBERPUNK_NEO,
            rarity = RecipeRarity.MYTHIC,
            backgroundDesc = "neon-soaked rainy cyber alley with glowing Japanese holo-billboards and dark puddle reflections",
            costumeDesc = "high-tech LED tactical jacket collar with glowing circuit trim along neck",
            primaryAccessory = "holographic neon visor projected over brow line",
            secondaryAccessory = "cybernetic chrome jack-in port behind left ear",
            microDetails = "subtle glowing code glyph tattoos on neck and jawline",
            materialNotes = "carbon fiber, illuminated neon tubing, matte black synth-leather",
            vfxDesc = "digital chromatic aberration glitch trails and floating holo-code data stream",
            additionalElements = "glowing neon halo UI ring hovering behind head",
            expressionDesc = "intense focused netrunner stare, neon cyan cybernetic iris glow",
            accentColorHex = "#00F2FE",
            artStyleId = "cyberpunk",
            iconDrawableResName = "vibe_cyberpunk"
        ),
        ThemeRecipeSpec(
            id = "pfp_chrome_cyborg",
            title = "Chrome Valkyrie",
            themePack = RecipeThemePack.CYBERPUNK_NEO,
            rarity = RecipeRarity.LEGENDARY,
            backgroundDesc = "dark cyberpunk void illuminated by dramatic cyan and magenta rim light",
            costumeDesc = "polished liquid-chrome armor collar with glowing energy conduits",
            primaryAccessory = "angled cybernetic winged crown resting on forehead",
            secondaryAccessory = "laser-etched ear communicator piece",
            microDetails = "micro-panel lines along temple and cheek contour",
            materialNotes = "mirror-finish chrome, glowing laser filaments",
            vfxDesc = "volumetric cyan energy rim glow and prismatic light flares",
            additionalElements = "floating holographic wing silhouettes behind shoulders",
            expressionDesc = "unyielding heroic cyborg calm, luminous steel-blue gaze",
            accentColorHex = "#00F2FE",
            artStyleId = "cyberpunk",
            iconDrawableResName = "vibe_cyberpunk"
        ),
        ThemeRecipeSpec(
            id = "pfp_solar_archon",
            title = "Solar Archon",
            themePack = RecipeThemePack.CELESTIAL_GODS,
            rarity = RecipeRarity.MYTHIC,
            backgroundDesc = "golden celestial temple realm with radial sunlight rays and shimmering star dust",
            costumeDesc = "divine golden plate mantle with radiant solar sunburst collar",
            primaryAccessory = "floating triple-tiered golden halo crown suspended above head",
            secondaryAccessory = "sunstone ear pendant emitting warm light",
            microDetails = "sacred geometry golden tattoos along forehead and cheekbones",
            materialNotes = "pure sun-forged gold, radiant white silk",
            vfxDesc = "blinding solar halo aura and floating starlight sparks",
            additionalElements = "sacred celestial sun disc floating behind shoulders",
            expressionDesc = "transcendent divine serenity, radiant golden eyes, gentle knowing smile",
            accentColorHex = "#FFB300",
            artStyleId = "fantasy_epic",
            iconDrawableResName = "vibe_celestial"
        ),
        ThemeRecipeSpec(
            id = "pfp_star_weaver",
            title = "Star Weaver",
            themePack = RecipeThemePack.CELESTIAL_GODS,
            rarity = RecipeRarity.LEGENDARY,
            backgroundDesc = "deep space cosmic galaxy nebula filled with glittering constellations and violet dust clouds",
            costumeDesc = "midnight-blue velvet robes embroidered with glowing constellation maps along collar",
            primaryAccessory = "crescent moon and star tiara crafted from starlight silver",
            secondaryAccessory = "orbital planet ear cuffs with tiny floating moons",
            microDetails = "glittering galaxy freckles scattered across nose and cheekbones",
            materialNotes = "midnight velvet, starlight silver, cosmic crystal",
            vfxDesc = "trailing comet dust sparkles and starlight aura surrounding head",
            additionalElements = "glowing cosmic constellation lines connecting in background",
            expressionDesc = "mysterious celestial gaze, deep galaxy irises reflecting starlight",
            accentColorHex = "#7F00FF",
            artStyleId = "watercolor",
            iconDrawableResName = "vibe_celestial"
        ),
        ThemeRecipeSpec(
            id = "pfp_celestial_samurai",
            title = "Spirit Samurai",
            themePack = RecipeThemePack.ANIME_FANTASY,
            rarity = RecipeRarity.LEGENDARY,
            backgroundDesc = "cherry blossom garden at twilight with glowing spirit lanterns and falling petals",
            costumeDesc = "lacquered red and gold samurai cuirass collar with high woven neckband",
            primaryAccessory = "ornate horned demon-oni mask pushed up onto side of head",
            secondaryAccessory = "golden tassel ear cord with carved jade magatama",
            microDetails = "subtle cherry blossom petal marking below left eye",
            materialNotes = "lacquered wood, gold leaf, silk cord, jade",
            vfxDesc = "swirling pink cherry blossom petals and blue spirit flame aura",
            additionalElements = "ethereal katana blade glare reflection across cheek",
            expressionDesc = "determined warrior calm, sharp glowing blue eyes, stoic posture",
            accentColorHex = "#FF2A85",
            artStyleId = "anime_clean",
            iconDrawableResName = "vibe_anime"
        ),
        ThemeRecipeSpec(
            id = "pfp_vampire_monarch",
            title = "Vampire Monarch",
            themePack = RecipeThemePack.GOTHIC_DARK,
            rarity = RecipeRarity.MYTHIC,
            backgroundDesc = "gothic cathedral interior with stained glass bathed in crimson blood-moon light",
            costumeDesc = "high folded velvet vampire collar with silver filigree and ruby brocade mantle",
            primaryAccessory = "gothic obsidian tiara set with blood-red rubies",
            secondaryAccessory = "silver bat-wing ear cuff with dangling garnet drop",
            microDetails = "pale aristocratic skin tone with subtle red eyeliner contour",
            materialNotes = "black velvet, crimson silk, tarnished silver, ruby",
            vfxDesc = "crimson mist haze and floating bat silhouettes near shoulders",
            additionalElements = "ornate gothic window arch frame glowing in background",
            expressionDesc = "enigmatic seductive predatory gaze, glowing crimson eyes, subtle smirk",
            accentColorHex = "#FF2A85",
            artStyleId = "vintage_noir",
            iconDrawableResName = "vibe_gothic"
        ),
        ThemeRecipeSpec(
            id = "pfp_steampunk_alchemist",
            title = "Clockwork Alchemist",
            themePack = RecipeThemePack.STEAMPUNK,
            rarity = RecipeRarity.EPIC,
            backgroundDesc = "workshop wall lined with brass gears, steam pipes, and glowing alchemy vials",
            costumeDesc = "leather alchemist coat with brass gear buckles and high padded collar",
            primaryAccessory = "brass clockwork monocle with magnifying lenses over left eye",
            secondaryAccessory = "miniature gear mechanism ear wrap",
            microDetails = "faint smudge of copper alchemy dust on cheekbone",
            materialNotes = "burnished brass, polished copper, aged leather",
            vfxDesc = "wisps of amber steam rising past jawline with gear spark flashes",
            additionalElements = "interlocking clockwork gears turning in background blur",
            expressionDesc = "curious eccentric intelligence, sharp amber gaze behind lens",
            accentColorHex = "#FFB300",
            artStyleId = "comic_ink",
            iconDrawableResName = "vibe_steampunk"
        )
    )

    val ART_STYLES = listOf(
        StylePreset("anime_clean", "Clean Anime", "Polished cel-shaded anime portrait", "clean anime cel-shading, soft highlights, crisp linework", PresetCategory.ART_STYLE),
        StylePreset("cyberpunk", "Cyberpunk", "Neon-lit futuristic edge", "cyberpunk neon accents, holographic UI glow, techwear details", PresetCategory.ART_STYLE),
        StylePreset("fantasy_epic", "Fantasy Epic", "High-fantasy heroic portrait", "epic fantasy lighting, ornate magical accents, painterly depth", PresetCategory.ART_STYLE),
        StylePreset("retro_pixel", "Retro Pixel", "16-bit arcade pixel art PFP", "retro pixel art style, limited color palette, chunky pixels", PresetCategory.ART_STYLE),
        StylePreset("watercolor", "Watercolor Wash", "Soft hand-painted pastel wash", "delicate watercolor washes, paper texture, soft edges", PresetCategory.ART_STYLE),
        StylePreset("comic_ink", "Comic Book Ink", "Bold inked graphic novel style", "bold comic ink outlines, halftone dot shading, dynamic contrast", PresetCategory.ART_STYLE),
        StylePreset("synthwave", "Synthwave 80s", "Outrun chrome neon palette", "retro 80s synthwave aesthetic, laser neon glow, sunset gradient", PresetCategory.ART_STYLE),
        StylePreset("sculpted_3d", "Sculpted 3D", "Pixar-style vinyl 3D render", "high quality 3D clay render, smooth studio lighting", PresetCategory.ART_STYLE),
        StylePreset("vintage_noir", "Vintage Noir", "Moody monochrome film noir", "monochrome film noir, dramatic chiaroscuro, cinematic shadows", PresetCategory.ART_STYLE)
    )

    val COMPOSITIONS = listOf(
        StylePreset("headshot", "Tight Headshot", "Centered close-up face crop", "tight headshot crop, face centered, minimal shoulders", PresetCategory.COMPOSITION),
        StylePreset("bust", "Bust Portrait", "Head and shoulders visible", "head-and-shoulders bust portrait, both shoulders visible", PresetCategory.COMPOSITION),
        StylePreset("three_quarter", "3/4 Angle", "Slight turn for added depth", "three-quarter angle portrait, subtle depth, turned towards viewer", PresetCategory.COMPOSITION),
        StylePreset("profile", "Side Profile", "Clean side profile silhouette", "clean side profile portrait, strong silhouette contour", PresetCategory.COMPOSITION)
    )

    val BACKGROUNDS = listOf(
        StylePreset("gradient_soft", "Studio Glow", "Smooth neutral gradient backdrop", "smooth soft gradient background, studio portrait feel", PresetCategory.BACKGROUND),
        StylePreset("neon_void", "Neon Abyss", "Dark backdrop with neon halo lighting", "dark void background with neon rim lighting", PresetCategory.BACKGROUND),
        StylePreset("nature_bokeh", "Dreamy Forest", "Soft blurred greenery and warm light spheres", "soft nature bokeh background, dreamy depth of field", PresetCategory.BACKGROUND),
        StylePreset("city_night", "Cyber Metropolis", "Metropolis night skyline with glowing neon signs", "blurred cyber city night skyline background with glowing signs", PresetCategory.BACKGROUND),
        StylePreset("cosmic_nebula", "Cosmic Galaxy", "Deep space galaxy with glittering starlight", "deep space cosmic nebula background, glowing stars", PresetCategory.BACKGROUND)
    )

    val EXPRESSIONS = listOf(
        StylePreset("confident", "Confident Smile", "Assured look with subtle knowing smile", "confident expression, subtle knowing smile", PresetCategory.EXPRESSION),
        StylePreset("mysterious", "Mysterious Gaze", "Enigmatic gaze with calm posture", "mysterious half-lidded gaze, enigmatic calm", PresetCategory.EXPRESSION),
        StylePreset("fierce", "Fierce Heroic", "Intense focused eyes with determined jawline", "fierce determined expression, intense focused eyes", PresetCategory.EXPRESSION),
        StylePreset("playful", "Playful Grin", "Bright energetic warmth and subtle sparkle", "playful bright grin, energetic warmth", PresetCategory.EXPRESSION)
    )

    val ACCESSORIES = listOf(
        StylePreset("cyber_goggles", "Cyber Visor", "Holographic glowing LED eyewear", "futuristic cyber visor rested on forehead, neon LED glow", PresetCategory.ACCESSORY),
        StylePreset("golden_crown", "Celestial Crown", "Ornate golden tiara with floating gems", "delicate golden tiara crown, glowing floating gem accents", PresetCategory.ACCESSORY),
        StylePreset("samurai_mask", "Samurai Collar", "Traditional metallic armor neck piece", "ornate samurai armor collar, metallic golden trim", PresetCategory.ACCESSORY),
        StylePreset("none", "Natural Look", "Clean neck area with no extra headwear", "clean natural neck area, no extra accessories", PresetCategory.ACCESSORY)
    )

    val VFX = listOf(
        StylePreset("aura_glow", "Energy Aura", "Radiant glowing particle aura outline", "radiant energy aura outline, particle embers around shoulders", PresetCategory.VFX),
        StylePreset("glitch_light", "Prism Glitch", "RGB chromatic aberration light flare", "chromatic aberration glitch light effect, prismatic flare", PresetCategory.VFX),
        StylePreset("magic_runes", "Arcane Runes", "Floating illuminated rune circles", "glowing arcane rune circles floating behind shoulder", PresetCategory.VFX),
        StylePreset("none", "Clean & Crisp", "No extra visual effects", "clean crisp image, no extra particle effects", PresetCategory.VFX)
    )

    fun findThemeRecipe(id: String): ThemeRecipeSpec? {
        return THEME_RECIPES.find { it.id == id }
    }

    fun getRandomThemeRecipe(): ThemeRecipeSpec {
        return THEME_RECIPES.random()
    }
}
