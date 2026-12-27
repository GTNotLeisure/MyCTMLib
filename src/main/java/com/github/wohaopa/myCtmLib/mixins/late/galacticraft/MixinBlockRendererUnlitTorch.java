package com.github.wohaopa.myCtmLib.mixins.late.galacticraft;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;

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
        double a, double b, CallbackInfo ci) {
        if (a == 0.0D && b == 0.0D) return;
        IIcon icon = renderer.getBlockIconFromSideAndMetadata(block, 0, 0);
        if (renderer.hasOverrideBlockTexture()) icon = renderer.overrideBlockTexture;
        if (icon == null) return;
        if (RotatedTorchRenderer.render(icon, x, y, z, a, b)) ci.cancel();
    }
}
