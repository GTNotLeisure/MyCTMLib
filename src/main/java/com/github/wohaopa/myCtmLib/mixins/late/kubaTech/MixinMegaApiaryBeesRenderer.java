package com.github.wohaopa.myCtmLib.mixins.late.kubaTech;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.compat.kubaTech.MegaApiaryBeeRenderer;

@Pseudo
@Mixin(targets = "kubatech.client.effect.MegaApiaryBeesRenderer", remap = false)
public abstract class MixinMegaApiaryBeesRenderer {

    @Unique
    private double myctmlib$originY;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void myctmlib$captureOrigin(CallbackInfo callback) {
        myctmlib$originY = ((EntityFX) (Object) this).posY;
    }

    @Inject(method = { "renderParticle", "func_70539_a" }, at = @At("HEAD"), cancellable = true, require = 0)
    private void myctmlib$drawSwarm(Tessellator tessellator, float partialTicks, float rotationX, float rotationXZ,
        float rotationZ, float rotationYZ, float rotationXY, CallbackInfo callback) {
        if (MegaApiaryBeeRenderer.INSTANCE.render((EntityFX) (Object) this, myctmlib$originY, partialTicks)) {
            callback.cancel();
        }
    }
}
