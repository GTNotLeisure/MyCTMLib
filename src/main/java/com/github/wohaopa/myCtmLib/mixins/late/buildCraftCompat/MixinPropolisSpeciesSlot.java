package com.github.wohaopa.myCtmLib.mixins.late.buildCraftCompat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiItemLayerRenderer;

import forestry.api.genetics.IAlleleSpecies;

@Pseudo
@Mixin(targets = "buildcraft.compat.forestry.pipes.gui.GuiPropolisPipe$SpeciesFilterSlot", remap = false)
public abstract class MixinPropolisSpeciesSlot {

    @Shadow
    public abstract IAlleleSpecies getSpecies();

    @Inject(method = "draw", at = @At("HEAD"), cancellable = true, require = 0)
    private void myctmlib$drawSpecies(@Coerce Object gui, int guiX, int guiY, int mouseX, int mouseY,
        CallbackInfo callback) {
        var species = getSpecies();
        if (species == null) return;
        var slot = (AccessorWidget) this;
        if (BeeGuiItemLayerRenderer
            .renderSpecies(species.getUID(), guiX + slot.myctmlib$getX(), guiY + slot.myctmlib$getY(), 0)) {
            callback.cancel();
        }
    }
}
