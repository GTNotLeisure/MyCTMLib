package com.github.wohaopa.myCtmLib.mixins.late.botania;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.compat.botania.BotaniaHourglassRenderer;

import vazkii.botania.client.render.tile.RenderTileHourglass;
import vazkii.botania.common.block.tile.TileHourglass;

@Mixin(RenderTileHourglass.class)
public abstract class MixinRenderTileHourglass {

    @Inject(method = "renderTileEntityAt", at = @At("HEAD"), cancellable = true, require = 1)
    private void myctmlib$renderHourglass(TileEntity tile, double x, double y, double z, float partialTicks,
        CallbackInfo callback) {
        if (BotaniaHourglassRenderer.render((TileHourglass) tile, x, y, z, partialTicks)) callback.cancel();
    }
}
