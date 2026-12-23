package com.github.wohaopa.myCtmLib.mixins.late.botania;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.compat.botania.BotaniaSpreaderRenderer;

import vazkii.botania.client.render.tile.RenderTileSpreader;
import vazkii.botania.common.block.tile.mana.TileSpreader;

@Mixin(RenderTileSpreader.class)
public abstract class MixinRenderTileSpreader {

    @Inject(method = "renderTileEntityAt", at = @At("HEAD"), cancellable = true, require = 1)
    private void myctmlib$renderSpreader(TileEntity tile, double x, double y, double z, float partialTicks,
        CallbackInfo callback) {
        if (BotaniaSpreaderRenderer.render((TileSpreader) tile, x, y, z, partialTicks)) callback.cancel();
    }
}
