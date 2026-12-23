package com.github.wohaopa.myCtmLib.mixins.late.binnie;

import net.minecraft.inventory.IInventory;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiItemLayerRenderer;

import binnie.core.craftgui.CraftGUI;
import binnie.core.craftgui.WindowFieldKit;
import binnie.core.craftgui.geometry.IArea;
import binnie.genetics.gui.ControlChromosome;
import forestry.api.apiculture.BeeManager;

@Mixin(value = ControlChromosome.class, remap = false)
public abstract class MixinControlChromosome {

    @Inject(
        method = "onRenderBackground",
        at = @At(
            value = "INVOKE",
            target = "Lbinnie/genetics/gui/ControlChromosome;getTypeTexture()Lbinnie/core/craftgui/resource/Texture;"),
        cancellable = true,
        require = 0)
    private void myctmlib$drawBeeBackground(CallbackInfo callback) {
        if (!BeeJsonModelPackState.INSTANCE.isGuiEnabled()) return;
        var control = (ControlChromosome) (Object) this;
        if (control.getRoot() != BeeManager.beeRoot || !(control.getSuperParent() instanceof WindowFieldKit kit))
            return;
        IInventory inventory = kit.getWindowInventory();
        var bee = inventory.getStackInSlot(0);
        if (bee == null) return;

        // CraftGUI already translated to this widget. Clip the halo here, before the chromosome pickers draw.
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT | GL11.GL_TEXTURE_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            CraftGUI.render.limitArea(new IArea(control.getAbsolutePosition(), control.size()));
            float scale = Math.min(control.w(), control.h()) / 16F;
            GL11.glTranslatef(control.w() * 0.5F, control.h() * 0.5F, 0);
            GL11.glScalef(scale, scale, 1F);
            if (BeeGuiItemLayerRenderer.render(bee, -8, -8, 0)) callback.cancel();
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
