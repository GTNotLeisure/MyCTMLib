package com.github.wohaopa.myCtmLib.mixins.early.minecraft;

import net.minecraft.client.gui.Gui;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiItemLayerRenderer;
import com.github.wohaopa.myCtmLib.core.Mods;

@Mixin(Gui.class)
public abstract class MixinGuiBeeHint {

    @Shadow
    protected float zLevel;

    @Inject(method = "drawTexturedModelRectFromIcon", at = @At("HEAD"), cancellable = true)
    private void myctmlib$drawBeeHint(int x, int y, IIcon icon, int width, int height, CallbackInfo callback) {
        if (width != 16 || height != 16 || icon == null || !BeeJsonModelPackState.INSTANCE.isGuiEnabled()) return;
        if (Mods.Forestry.isModLoaded() && BeeGuiItemLayerRenderer.renderHint(icon, x, y, zLevel)) callback.cancel();
    }
}
