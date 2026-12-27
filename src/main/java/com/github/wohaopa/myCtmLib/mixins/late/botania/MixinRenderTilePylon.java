package com.github.wohaopa.myCtmLib.mixins.late.botania;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.compat.botania.BotaniaTileRenderer;

import vazkii.botania.client.render.tile.RenderTilePylon;

@Mixin(RenderTilePylon.class)
public abstract class MixinRenderTilePylon {

    @Inject(method = "renderTileEntityAt", at = @At("HEAD"), cancellable = true, require = 1)
    private void myctmlib$renderPylon(TileEntity tile, double x, double y, double z, float partialTicks,
        CallbackInfo callback) {
        int meta = tile.hasWorldObj() ? tile.getBlockMetadata()
            : RenderTilePylon.pink ? 2 : RenderTilePylon.green ? 1 : 0;
        if (BotaniaTileRenderer.renderPylon(meta, tile, x, y, z, partialTicks)) callback.cancel();
    }
}
