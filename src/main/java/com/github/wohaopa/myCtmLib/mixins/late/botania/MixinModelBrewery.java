package com.github.wohaopa.myCtmLib.mixins.late.botania;

import net.minecraft.client.model.ModelRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.github.wohaopa.myCtmLib.compat.botania.BotaniaModels;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaTileRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import vazkii.botania.client.core.handler.ClientTickHandler;
import vazkii.botania.client.model.ModelBrewery;

@Mixin(value = ModelBrewery.class, remap = false)
public abstract class MixinModelBrewery {

    @Shadow
    private ModelRenderer Pole;

    @Shadow
    private ModelRenderer Plate;

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 1)
    private double myctmlib$animateInventory(double time) {
        // The legacy inventory renderer passes -1 to freeze the stand and all trays.
        if (time != -1 || BotaniaModels.get("brewery") == null || BotaniaModels.get("brewery_plate") == null)
            return time;
        return ClientTickHandler.ticksInGame + ClientTickHandler.partialTicks;
    }

    @WrapOperation(
        method = "render",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelRenderer;render(F)V", remap = true),
        require = 4)
    private void myctmlib$drawPart(ModelRenderer part, float scale, Operation<Void> original) {
        var stand = BotaniaModels.get("brewery");
        var plate = BotaniaModels.get("brewery_plate");
        if (stand == null || plate == null) {
            original.call(part, scale);
        } else if (part == Pole) {
            // The stand includes both end caps. Botania still positions all ingredients and trays.
            BotaniaTileRenderer.renderModelBase(stand, 0);
        } else if (part == Plate) {
            BotaniaTileRenderer.renderModelBase(plate, part.rotateAngleY);
        }
    }
}
