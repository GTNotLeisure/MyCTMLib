package com.github.wohaopa.myCtmLib.mixins.late.botania;

import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.github.wohaopa.myCtmLib.compat.botania.BotaniaModels;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaTileRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import vazkii.botania.client.model.ModelPool;
import vazkii.botania.client.render.tile.RenderTilePool;

@Mixin(RenderTilePool.class)
public abstract class MixinRenderTilePool {

    @WrapOperation(
        method = "renderTileEntityAt",
        at = @At(value = "INVOKE", target = "Lvazkii/botania/client/model/ModelPool;render()V", remap = false),
        require = 1)
    private void myctmlib$renderPool(ModelPool model, Operation<Void> original, TileEntity tile) {
        var baked = BotaniaModels.pool(myctmlib$meta(tile));
        if (baked == null) original.call(model);
        else BotaniaTileRenderer.renderBasin(baked);
    }

    @Unique
    private static int myctmlib$meta(TileEntity tile) {
        return tile.hasWorldObj() ? tile.getBlockMetadata() : RenderTilePool.forceMeta;
    }

    @WrapOperation(
        method = "renderTileEntityAt",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", ordinal = 1, remap = false),
        require = 1)
    private void myctmlib$overlay(float x, float y, float z, Operation<Void> original, TileEntity tile) {
        myctmlib$surface(tile, original, x, y, z, true);
    }

    @WrapOperation(
        method = "renderTileEntityAt",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", ordinal = 2, remap = false),
        require = 1)
    private void myctmlib$mana(float x, float y, float z, Operation<Void> original, TileEntity tile) {
        myctmlib$surface(tile, original, x, y, z, false);
    }

    @Unique
    private static void myctmlib$surface(TileEntity tile, Operation<Void> original, float x, float y, float z,
        boolean overlay) {
        int meta = myctmlib$meta(tile);
        if (BotaniaModels.pool(meta) == null) {
            original.call(x, y, z);
            return;
        }

        // Legacy mana occupies a 14-pixel square and rises by 0.4 blocks from y = 0.07.
        float inset = (meta == 2 ? 1 : 2) / 16F;
        float bottom = inset + 0.001F;
        float top = (meta == 2 ? 5 : meta == 1 ? 9 : 7) / 16F;
        float fill = overlay ? 0 : Math.max(0, Math.min(1, (y + 1.43F) / 0.4F));
        float offset = inset - 0.5F;
        original.call(offset, bottom + fill * (top - bottom) - 1.5F, offset);
        float scale = (1 - 2 * inset) / (overlay ? 1 : 14 / 16F);
        GL11.glScalef(scale, 1, scale);
    }
}
