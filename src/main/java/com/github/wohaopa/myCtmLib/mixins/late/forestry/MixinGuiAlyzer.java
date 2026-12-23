package com.github.wohaopa.myCtmLib.mixins.late.forestry;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiItemLayerRenderer;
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
        // Only replace the bee cell. The butterfly uses the next row of the same layout.
        if (u != 60 || v != 240
            || width != 12
            || height != 8
            || !(gui instanceof GuiBeealyzer)
            || !BeeJsonModelPackState.INSTANCE.isGuiEnabled()) return true;
        GL11.glPushAttrib(GL11.GL_TEXTURE_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x + width * 0.5F, y + height * 0.5F, 0);
            GL11.glScalef(0.5F, 0.5F, 1F);
            return !BeeGuiItemLayerRenderer.render("forestry:analyzer/drone", -8, -8, 0);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
