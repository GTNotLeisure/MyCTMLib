package com.github.wohaopa.myCtmLib.mixins.late.logisticsPipes;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiItemLayerRenderer;

@Pseudo
@Mixin(targets = "logisticspipes.gui.modules.GuiApiaristSink", remap = false)
public abstract class MixinGuiApiaristSink {

    @Inject(method = "renderForestryBeeAt", at = @At("HEAD"), cancellable = true, require = 0)
    private void renderBeeItemLayer(Minecraft minecraft, int x, int y, float zLevel, String alleleId,
        CallbackInfo callbackInfo) {
        if (BeeGuiItemLayerRenderer.renderSpecies(alleleId, x, y, zLevel)) {
            callbackInfo.cancel();
        }
    }
}
