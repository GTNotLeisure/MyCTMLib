package com.github.wohaopa.myCtmLib.mixins.late.forestry;

import net.minecraft.client.gui.inventory.GuiContainer;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiTexture;
import com.github.wohaopa.myCtmLib.compat.forestry.ForestryIntegration;

import forestry.apiculture.gui.GuiImprinter;
import forestry.apiculture.inventory.ItemInventoryImprinter;

@Mixin(GuiImprinter.class)
public abstract class MixinGuiImprinter {

    @Shadow(remap = false)
    private int startX;

    @Shadow(remap = false)
    private int startY;

    @Inject(method = "drawGuiContainerBackgroundLayer", at = @At("TAIL"))
    private void myctmlib$drawEmptyBeeSlots(float partialTicks, int mouseX, int mouseY, CallbackInfo callback) {
        if (!BeeJsonModelPackState.INSTANCE.isGuiEnabled()) return;
        var container = ((GuiContainer) (Object) this).inventorySlots;
        // Forestry appends its two slots after the player inventory. Use their live positions and contents.
        for (int i = container.inventorySlots.size() - 1; i >= 0; i--) {
            var slot = container.getSlot(i);
            if (!(slot.inventory instanceof ItemInventoryImprinter)) break;
            if (slot.getHasStack()) continue;
            var bee = ForestryIntegration.getGuiIconStack("forestry:analyzer/drone");
            GL11.glPushAttrib(GL11.GL_TEXTURE_BIT);
            try {
                BeeGuiTexture.IMPRINTER
                    .renderRegion(bee, startX + slot.xDisplayPosition, startY + slot.yDisplayPosition, 16, 16);
            } finally {
                GL11.glPopAttrib();
            }
        }
    }
}
