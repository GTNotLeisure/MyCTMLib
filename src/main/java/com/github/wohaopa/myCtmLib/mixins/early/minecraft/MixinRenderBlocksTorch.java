package com.github.wohaopa.myCtmLib.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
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
    private void myctmlib$renderRotatedTorch(Block block, double x, double y, double z, double leanX, double leanZ,
        int metadata, CallbackInfo ci) {
        RenderBlocks renderer = (RenderBlocks) (Object) this;
        if (RotatedTorchRenderer.render(renderer, block, metadata, x, y, z, leanX, leanZ)) ci.cancel();
    }
}
