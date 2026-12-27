package com.github.wohaopa.myCtmLib.mixins.late.galacticraft;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.client.render.block.RotatedTorchRenderer;

import micdoodle8.mods.galacticraft.core.client.render.block.BlockRendererUnlitTorch;

@Mixin(value = BlockRendererUnlitTorch.class, remap = false)
public abstract class MixinBlockRendererUnlitTorch {

    @Inject(method = "renderTorchAtAngle", at = @At("HEAD"), cancellable = true, require = 1)
    private static void myctmlib$renderRotatedTorch(RenderBlocks renderer, Block block, double x, double y, double z,
        double leanX, double leanZ, CallbackInfo ci) {
        if (RotatedTorchRenderer.render(renderer, block, 0, x, y, z, leanX, leanZ)) ci.cancel();
    }
}
