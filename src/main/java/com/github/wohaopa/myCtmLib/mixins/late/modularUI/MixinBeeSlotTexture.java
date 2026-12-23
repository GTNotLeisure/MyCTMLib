package com.github.wohaopa.myCtmLib.mixins.late.modularUI;

import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.client.render.item.ItemIconOverlayRenderer;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiTexture;

@Pseudo
@Mixin(
    targets = { "com.gtnewhorizons.modularui.api.drawable.UITexture", "com.cleanroommc.modularui.drawable.UITexture" },
    remap = false)
public abstract class MixinBeeSlotTexture {

    @Shadow
    @Final
    public ResourceLocation location;

    @Shadow
    @Final
    public float u0, v0, u1, v1;

    @Inject(method = "draw(FFFF)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void myctmlib$drawBeeSlot(float x, float y, float width, float height, CallbackInfo callback) {
        if (!BeeGuiTexture.render(location, x, y, width, height)) return;
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x, y, 0);
            GL11.glScalef(width / 16F, height / 16F, 1);
            // Keep the entire original icon above the model, including any surrounding artwork.
            ItemIconOverlayRenderer.drawGuiTexture(location, u0, v0, u1, v1);
            callback.cancel();
        } finally {
            GL11.glPopMatrix();
        }
    }
}
