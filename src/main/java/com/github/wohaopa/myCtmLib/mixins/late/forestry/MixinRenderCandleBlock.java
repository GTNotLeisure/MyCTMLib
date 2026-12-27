package com.github.wohaopa.myCtmLib.mixins.late.forestry;

import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.client.render.block.RotatedTorchRenderer;

import forestry.apiculture.render.RenderCandleBlock;

@Mixin(value = RenderCandleBlock.class, remap = false)
public abstract class MixinRenderCandleBlock {

    @Inject(
        method = "renderCandleAtAngle(Lnet/minecraft/util/IIcon;DDDDDI)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 1)
    private static void myctmlib$renderRotatedCandle(IIcon icon, double x, double y, double z, double a, double b,
        int color, CallbackInfo ci) {
        if (a == 0.0D && b == 0.0D) return;
        if (RotatedTorchRenderer.render(icon, x, y, z, a, b, color)) ci.cancel();
    }
}
