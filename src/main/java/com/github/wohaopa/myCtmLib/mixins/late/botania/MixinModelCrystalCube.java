package com.github.wohaopa.myCtmLib.mixins.late.botania;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.compat.botania.BotaniaModels;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaTileRenderer;

import vazkii.botania.client.model.ModelCrystalCube;

@Mixin(value = ModelCrystalCube.class, remap = false)
public abstract class MixinModelCrystalCube {

    @Inject(method = "renderBase", at = @At("HEAD"), cancellable = true, require = 1)
    private void myctmlib$renderBase(CallbackInfo callback) {
        var base = BotaniaModels.get("corporea_crystal_cube");
        if (base == null || BotaniaModels.get("corporea_crystal_cube_glass") == null) return;
        BotaniaTileRenderer.renderModelBase(base, 0);
        callback.cancel();
    }

    @Inject(method = "renderCube", at = @At("HEAD"), cancellable = true, require = 1)
    private void myctmlib$renderGlass(CallbackInfo callback) {
        var glass = BotaniaModels.get("corporea_crystal_cube_glass");
        if (glass == null || BotaniaModels.get("corporea_crystal_cube") == null) return;
        GL11.glPushMatrix();
        try {
            // The new glass texture carries its own alpha and sits four pixels above the base.
            GL11.glColor4f(1, 1, 1, 1);
            GL11.glTranslatef(0, -0.25F, 0);
            BotaniaTileRenderer.renderModelBase(glass, 0);
        } finally {
            GL11.glPopMatrix();
        }
        callback.cancel();
    }
}
