package com.github.wohaopa.myCtmLib.core;

import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

public enum Mixins implements IMixins {

    MINECRAFT_CLIENT(new MixinBuilder("Client texture mixins")
        .addClientMixins(
            "minecraft.AccessorTextureAtlasSprite",
            "minecraft.AccessorTextureMap",
            "minecraft.AccessorMinecraft",
            "minecraft.AccessorAbstractResourcePack",
            "minecraft.AccessorFileResourcePack",
            "minecraft.AccessorSimpleResource",
            "minecraft.MixinGuiBeeHint",
            "minecraft.MixinItemRenderer",
            "minecraft.MixinRenderBlocks",
            "minecraft.MixinRenderBlocksComparator",
            "minecraft.MixinRenderBlocksRepeater",
            "minecraft.MixinRenderBlocksTorch",
            "minecraft.MixinTextureMap",
            "minecraft.MixinSimpleReloadableResourceManager")
        .setPhase(Phase.EARLY)),

    INDUSTRIAL_CRAFT_2(
        new MixinBuilder("IndustrialCraft 2 compatibility mixin").addCommonMixins("ic2.MixinBlockMetaData")
            .setPhase(Phase.EARLY)
            .addRequiredMod(Mods.IndustrialCraft2)),

    FORESTRY(new MixinBuilder("Forestry client mixins")
        .addClientMixins(
            "forestry.MixinForestryLedger",
            "forestry.MixinGuiAlyzer",
            "forestry.MixinGuiImprinter",
            "forestry.MixinRenderCandleBlock",
            "forestry.AccessorTileForestry")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.Forestry)),

    MAGIC_BEES_RESEARCH(
        new MixinBuilder("Magic Bees research icons").addClientMixins("thaumcraft.MixinGuiResearchBrowser")
            .setPhase(Phase.LATE)
            .addRequiredMod(Mods.Thaumcraft)
            .addRequiredMod(Mods.MagicBees)
            .addRequiredMod(Mods.Forestry)),

    ASPECT_RECIPE_INDEX(
        new MixinBuilder("Magic Bees research icons in NEI").addClientMixins("aspectrecipeindex.MixinResearchInfo")
            .setPhase(Phase.LATE)
            .addRequiredMod(Mods.AspectRecipeIndex)
            .addRequiredMod(Mods.Thaumcraft)
            .addRequiredMod(Mods.MagicBees)
            .addRequiredMod(Mods.Forestry)),

    BINNIE_FORESTRY(new MixinBuilder("Binnie field kit bee background").addClientMixins("binnie.MixinControlChromosome")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.BinnieCore)
        .addRequiredMod(Mods.Forestry)),

    BUILDCRAFT_FORESTRY(new MixinBuilder("BuildCraft Compat propolis pipe bee icons")
        .addClientMixins(
            "buildCraftCompat.AccessorWidget",
            "buildCraftCompat.MixinPropolisTypeSlot",
            "buildCraftCompat.MixinPropolisSpeciesSlot")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.BuildCraftCompat)
        .addRequiredMod(Mods.Forestry)),

    GREGTECH_FORESTRY(new MixinBuilder("GregTech bee icons and mega apiary flight")
        .addClientMixins("modularUI.MixinBeeSlotTexture", "kubaTech.MixinMegaApiaryBeesRenderer")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.Gregtech)
        .addRequiredMod(Mods.Forestry)),

    BOTANIA(new MixinBuilder("Botania JSON block models")
        .addClientMixins(
            "botania.MixinBlockRuneAltar",
            "botania.MixinBlockDistributor",
            "botania.MixinBlockForestEye",
            "botania.MixinModelBrewery",
            "botania.MixinModelSpawnerClaw",
            "botania.MixinModelCrystalCube",
            "botania.MixinRenderTileAvatar",
            "botania.MixinRenderTileCorporeaIndex",
            "botania.MixinRenderTileHourglass",
            "botania.MixinRenderTileSpreader",
            "botania.MixinRenderTileAltar",
            "botania.MixinRenderTilePool",
            "botania.MixinRenderTilePump",
            "botania.MixinRenderTilePylon")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.Botania)),

    APPLIED_ENERGISTICS_2(new MixinBuilder("AE2 JSON device models")
        .addClientMixins(
            "appliedEnergistics.MixinRenderDrive",
            "appliedEnergistics.MixinRenderMEChest",
            "appliedEnergistics.MixinRenderBlockWireless",
            "appliedEnergistics.MixinRenderBlockCharger",
            "appliedEnergistics.MixinRenderBlockInscriber",
            "appliedEnergistics.MixinRenderBlockAssembler",
            "appliedEnergistics.MixinRenderBlockCrank",
            "appliedEnergistics.MixinRenderTinyTNT",
            "appliedEnergistics.MixinRenderQuartzTorch",
            "appliedEnergistics.MixinRenderBlockSkyChest",
            "appliedEnergistics.MixinModelCompass",
            "appliedEnergistics.MixinBaseBlockRender",
            "appliedEnergistics.AccessorAEBaseBlock")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.AppliedEnergistics2)),

    LOGISTICS_PIPES(new MixinBuilder("LogisticsPipes bee GUI item layer mixins")
        .addClientMixins("logisticsPipes.MixinGuiApiaristSinkTypeSlot", "logisticsPipes.MixinGuiApiaristSink")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.LogisticsPipes)
        .addRequiredMod(Mods.Forestry)),

    GENDUSTRY(new MixinBuilder("gendustry bee GUI item layer mixin")
        .addClientMixins("gendustry.MixinGendustryWidgetContainerWindow")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.Gendustry)
        .addRequiredMod(Mods.Forestry)),

    GREGTECH(new MixinBuilder("GregTech compatibility mixins")
        .addCommonMixins("gregtech.AccessorGTSidedTextureRender", "gregtech.AccessorGTMultiTextureRender")
        .addClientMixins("gregtech.MixinSBRWorldContext")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.Gregtech)),

    AUTOMAGY(new MixinBuilder("Automagy client models").addClientMixins("automagy.AccessorBlockTorchInversion")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.Automagy)),

    GALACTICRAFT(new MixinBuilder("Galacticraft client models")
        .addClientMixins(
            "galacticraft.MixinRenderTier1Rocket",
            "galacticraft.MixinItemRendererTier1Rocket",
            "galacticraft.MixinBlockRendererUnlitTorch")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.Galacticraft)),

    GALACTICRAFT_PLANETS(new MixinBuilder("GalacticraftPlanets client models")
        .addClientMixins(
            "galacticraftPlanets.MixinRenderTier3Rocket",
            "galacticraftPlanets.MixinItemRendererTier3Rocket")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.GalacticraftPlanets)),

    GALAXY_SPACE(
        new MixinBuilder("GalaxySpace client models").addClientMixins("galaxySpace.MixinGalaxySpaceRocketRenderer")
            .setPhase(Phase.LATE)
            .addRequiredMod(Mods.GalaxySpace)),

    SG_CRAFT(new MixinBuilder("SG Craft stargate base faces")
        .addClientMixins("sgCraft.AccessorSGRenderTarget", "sgCraft.MixinSGBaseModel")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.SGCraft)),

    PROJECT_RED_FABRICATION(
        new MixinBuilder("ProjectRedFabrication client models").addClientMixins("projectRed.AccessorICComponentStore")
            .setPhase(Phase.LATE)
            .addRequiredMod(Mods.ProjectRedFabrication)),

    PROJECT_RED_INTEGRATION(new MixinBuilder("ProjectRed lit torch JSON model mixin")
        .addClientMixins("projectRed.MixinSingleComponentModel", "projectRed.AccessorComponentStore")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.ProjectRedIntegration)),

    PROJECT_RED(new MixinBuilder("ProjectRed torch texture mixin").addClientMixins("projectRed.MixinRenderFButton")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.ProjectRedIllumination)),

    ANGELICA(new MixinBuilder("Angelica connected texture priority mixin")
        .addClientMixins(
            "angelica.MixinCTMUtils",
            "angelica.MixinCtmResourceReload",
            "angelica.MixinTileOverrideIterator",
            "angelica.MixinAtlasPBRLoader",
            "angelica.MixinCtmPbrFrames")
        .setPhase(Phase.EARLY)
        .addRequiredMod(Mods.Angelica));

    private final MixinBuilder builder;

    private Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Override
    public MixinBuilder getBuilder() {
        return builder;
    }
}
