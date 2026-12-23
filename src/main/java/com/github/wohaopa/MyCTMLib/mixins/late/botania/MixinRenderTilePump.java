package com.github.wohaopa.MyCTMLib.mixins.late.botania;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.github.wohaopa.MyCTMLib.compat.botania.BotaniaTileRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import vazkii.botania.client.model.ModelPump;
import vazkii.botania.client.render.tile.RenderTilePump;

@Mixin(RenderTilePump.class)
public abstract class MixinRenderTilePump {

    @WrapOperation(
        method = "renderTileEntityAt",
        at = @At(value = "INVOKE", target = "Lvazkii/botania/client/model/ModelPump;render(F)V", remap = false),
        require = 1)
    private void myctmlib$renderPump(ModelPump model, float stroke, Operation<Void> original) {
        if (!BotaniaTileRenderer.renderPump(stroke)) original.call(model, stroke);
    }
}
