package com.github.wohaopa.myCtmLib.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.github.wohaopa.myCtmLib.client.render.block.AutomagyTorchRenderer;
import com.github.wohaopa.myCtmLib.client.render.block.RedstoneTorchRenderer;
import com.github.wohaopa.myCtmLib.client.render.block.RotatedTorchRenderer;

@Mixin(value = RenderBlocks.class, priority = 1100, remap = true)
public abstract class MixinRenderBlocksTorch {

    @Shadow(remap = true)
    public IBlockAccess blockAccess;

    @Inject(method = "renderBlockTorch", at = @At("HEAD"), cancellable = true, require = 1)
    private void myctmlib$renderRedstoneTorch(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (blockAccess == null) return;
        if (AutomagyTorchRenderer.render(block, blockAccess, x, y, z, (RenderBlocks) (Object) this)) {
            cir.setReturnValue(true);
            return;
        }
        if (RedstoneTorchRenderer.render(block, blockAccess, x, y, z, (RenderBlocks) (Object) this)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "renderTorchAtAngle", at = @At("HEAD"), cancellable = true, require = 1)
    private void myctmlib$renderRotatedTorch(Block block, double x, double y, double z, double a, double b, int metadata,
        CallbackInfo ci) {
        if (a == 0.0D && b == 0.0D) return;
        RenderBlocks renderer = (RenderBlocks) (Object) this;
        IIcon icon = renderer.getBlockIconFromSideAndMetadata(block, 0, metadata);
        if (renderer.hasOverrideBlockTexture()) icon = renderer.overrideBlockTexture;
        if (icon == null) return;
        if (RotatedTorchRenderer.render(icon, x, y, z, a, b)) ci.cancel();
    }
}
