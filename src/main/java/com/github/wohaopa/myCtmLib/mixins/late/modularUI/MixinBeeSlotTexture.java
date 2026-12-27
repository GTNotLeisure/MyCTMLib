package com.github.wohaopa.myCtmLib.mixins.late.modularUI;

import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiTexture;

@Pseudo
@Mixin(
    targets = { "com.gtnewhorizons.modularui.api.drawable.UITexture", "com.cleanroommc.modularui.drawable.UITexture" },
    remap = false)
public abstract class MixinBeeSlotTexture {

    @Shadow(remap = false)
    @Final
    public ResourceLocation location;

    @Shadow(remap = false)
    @Final
    public float u0, v0, u1, v1;

    @Inject(method = "draw(FFFF)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void myctmlib$drawBeeSlot(float x, float y, float width, float height, CallbackInfo callback) {
        if (BeeGuiTexture.renderWithIcon(location, x, y, width, height, u0, v0, u1, v1)) callback.cancel();
    }
}
