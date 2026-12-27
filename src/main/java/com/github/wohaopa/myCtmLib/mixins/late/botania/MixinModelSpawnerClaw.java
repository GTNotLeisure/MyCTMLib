package com.github.wohaopa.myCtmLib.mixins.late.botania;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.compat.botania.BotaniaModels;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaTileRenderer;

import vazkii.botania.client.model.ModelSpawnerClaw;

@Mixin(value = ModelSpawnerClaw.class, remap = false)
public abstract class MixinModelSpawnerClaw {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 1)
    private void myctmlib$renderImbuer(CallbackInfo callback) {
        var model = BotaniaModels.get("life_imbuer");
        if (model == null) return;
        BotaniaTileRenderer.renderModelBase(model, 0);
        callback.cancel();
    }
}
