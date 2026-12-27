package com.github.wohaopa.myCtmLib.mixins.late.botania;

import net.minecraft.client.model.ModelEnderCrystal;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.github.wohaopa.myCtmLib.compat.botania.BotaniaTileRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import vazkii.botania.client.render.tile.RenderTileCorporeaIndex;

@Mixin(RenderTileCorporeaIndex.class)
public abstract class MixinRenderTileCorporeaIndex {

    @WrapOperation(
        method = "renderTileEntityAt",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelEnderCrystal;render(Lnet/minecraft/entity/Entity;FFFFFF)V"),
        require = 1)
    private void myctmlib$renderIndex(ModelEnderCrystal model, Entity entity, float limb, float angle, float lift,
        float yaw, float pitch, float scale, Operation<Void> original, TileEntity tile) {
        if (!BotaniaTileRenderer.renderIndex(lift, !tile.hasWorldObj())) {
            original.call(model, entity, limb, angle, lift, yaw, pitch, scale);
        }
    }
}
