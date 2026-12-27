package com.github.wohaopa.myCtmLib.mixins.late.forestry;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiTexture;
import com.github.wohaopa.myCtmLib.compat.forestry.ForestryIntegration;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import forestry.apiculture.gui.GuiBeealyzer;
import forestry.core.gui.GuiAlyzer;

@Mixin(value = GuiAlyzer.class, remap = false)
public abstract class MixinGuiAlyzer {

    @WrapWithCondition(
        method = "drawFertilityInfo",
        at = @At(
            value = "INVOKE",
            target = "Lforestry/core/gui/GuiAlyzer;drawTexturedModalRect(IIIIII)V",
            remap = true),
        require = 1)
    private boolean myctmlib$drawFertilityIcon(GuiAlyzer gui, int x, int y, int u, int v, int width, int height) {
        // Only the Beealyzer uses this call for bees. Other analyzers keep their own symbols.
        if (!(gui instanceof GuiBeealyzer) || !BeeJsonModelPackState.INSTANCE.isGuiEnabled()) return true;
        var drone = ForestryIntegration.getGuiIconStack("forestry:analyzer/drone");
        GL11.glPushAttrib(GL11.GL_TEXTURE_BIT);
        try {
            return !BeeGuiTexture.BEEALYZER.renderRegion(drone, x, y, width, height);
        } finally {
            GL11.glPopAttrib();
        }
    }
}
