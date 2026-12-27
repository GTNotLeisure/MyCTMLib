package com.github.wohaopa.myCtmLib.mixins.late.buildCraftCompat;

import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiItemLayerRenderer;
import com.llamalad7.mixinextras.sugar.Local;

@Pseudo
@Mixin(targets = "buildcraft.compat.forestry.pipes.gui.GuiPropolisPipe$TypeFilterSlot", remap = false)
public abstract class MixinPropolisTypeSlot {

    @Inject(
        method = "draw",
        at = @At(
            value = "INVOKE",
            target = "Lbuildcraft/core/lib/gui/GuiBuildCraft;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"),
        cancellable = true,
        require = 0)
    private void myctmlib$drawBeeType(@Coerce Object gui, int guiX, int guiY, int mouseX, int mouseY,
        CallbackInfo callback, @Local IIcon icon) {
        var slot = (AccessorWidget) this;
        if (BeeGuiItemLayerRenderer
            .renderIcon(icon, guiX + slot.myctmlib$getX(), guiY + slot.myctmlib$getY(), 0, 0xFFFFFFFF)) {
            callback.cancel();
        }
    }
}
