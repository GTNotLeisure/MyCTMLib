package com.github.wohaopa.MyCTMLib.core;

import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

public enum Mixins implements IMixins {

    MINECRAFT_CLIENT(new MixinBuilder("Client texture mixins")
        .addClientMixins(
            "AccessorTextureAtlasSprite",
            "AccessorTextureMap",
            "AccessorMinecraft",
            "AccessorSimpleResource",
            "MixinItemRenderer",
            "MixinRenderBlocks",
            "MixinRenderBlocksComparator",
            "MixinRenderBlocksRepeater",
            "MixinRenderBlocksTorch",
            "MixinTextureMap",
            "MixinSimpleReloadableResourceManager")
        .setPhase(Phase.EARLY)),

    INDUSTRIAL_CRAFT_2(new MixinBuilder("IndustrialCraft 2 compatibility mixin").addCommonMixins("MixinBlockMetaData")
        .setPhase(Phase.EARLY)
        .addRequiredMod(Mods.IndustrialCraft2)),

    FORESTRY(new MixinBuilder("Forestry bee GUI item layer mixin").addClientMixins("MixinForestryLedger")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.Forestry)),

    APPLIED_ENERGISTICS_2(new MixinBuilder("AE2 JSON device models")
        .addClientMixins(
            "MixinRenderDrive",
            "MixinRenderMEChest",
            "MixinRenderBlockWireless",
            "MixinRenderBlockCharger",
            "MixinRenderBlockInscriber",
            "MixinRenderBlockAssembler",
            "MixinRenderBlockCrank",
            "MixinRenderTinyTNT",
            "MixinRenderQuartzTorch",
            "MixinRenderBlockSkyChest",
            "MixinModelCompass",
            "MixinBaseBlockRender",
            "AccessorAEBaseBlock")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.AppliedEnergistics2)),

    LOGISTICS_PIPES(new MixinBuilder("LogisticsPipes bee GUI item layer mixins")
        .addClientMixins("MixinGuiApiaristSinkTypeSlot", "MixinGuiApiaristSink")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.LogisticsPipes)),

    GENDUSTRY(
        new MixinBuilder("gendustry bee GUI item layer mixin").addClientMixins("MixinGendustryWidgetContainerWindow")
            .setPhase(Phase.LATE)
            .addRequiredMod(Mods.Gendustry)),

    GREGTECH(new MixinBuilder("GregTech compatibility mixins")
        .addCommonMixins("AccessorGTSidedTextureRender", "AccessorGTMultiTextureRender")
        .addClientMixins("MixinSBRWorldContext")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.Gregtech)),

    PROJECT_RED_INTEGRATION(
        new MixinBuilder("ProjectRed lit torch JSON model mixin").addClientMixins("MixinSingleComponentModel")
            .setPhase(Phase.LATE)
            .addRequiredMod(Mods.ProjectRedIntegration)),

    PROJECT_RED(new MixinBuilder("ProjectRed torch texture mixin").addClientMixins("MixinRenderFButton")
        .setPhase(Phase.LATE)
        .addRequiredMod(Mods.ProjectRedIllumination)),

    ANGELICA(new MixinBuilder("Angelica connected texture priority mixin")
        .addClientMixins(
            "MixinCTMUtils",
            "MixinCtmResourceReload",
            "MixinTileOverrideIterator",
            "MixinAtlasPBRLoader",
            "MixinCtmPbrFrames")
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
