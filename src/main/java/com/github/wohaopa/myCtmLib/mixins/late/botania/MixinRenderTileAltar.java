package com.github.wohaopa.myCtmLib.mixins.late.botania;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel.BakedBlock;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaModels;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaTileRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import vazkii.botania.client.model.ModelAltar;
import vazkii.botania.client.render.tile.RenderTileAltar;
import vazkii.botania.common.block.tile.TileAltar;

@Mixin(RenderTileAltar.class)
public abstract class MixinRenderTileAltar {

    @WrapOperation(
        method = "renderTileEntityAt",
        at = @At(value = "INVOKE", target = "Lvazkii/botania/client/model/ModelAltar;render()V", remap = false),
        require = 1)
    private void myctmlib$renderAltar(ModelAltar model, Operation<Void> original, TileEntity tile) {
        var baked = myctmlib$model(tile);
        if (baked == null) original.call(model);
        else BotaniaTileRenderer.renderBasin(baked);
    }

    @Unique
    private static BakedBlock myctmlib$model(TileEntity tile) {
        int meta = RenderTileAltar.forceMeta == -1 ? tile.getBlockMetadata() : RenderTileAltar.forceMeta;
        return BotaniaModels.apothecary(meta, ((TileAltar) tile).isMossy);
    }

    @ModifyConstant(method = "renderTileEntityAt", constant = @Constant(floatValue = -0.3F), require = 1)
    private float myctmlib$fluidHeight(float original, TileEntity tile, double x, double y, double z,
        float partialTicks) {
        return myctmlib$model(tile) == null ? original : 15 / 16F - 1.5F;
    }

    @ModifyConstant(method = "renderTileEntityAt", constant = @Constant(floatValue = -0.5F), require = 1)
    private float myctmlib$petalHeight(float original, TileEntity tile, double x, double y, double z,
        float partialTicks) {
        return myctmlib$model(tile) == null ? original : 0.87F - 1.5F;
    }
}
