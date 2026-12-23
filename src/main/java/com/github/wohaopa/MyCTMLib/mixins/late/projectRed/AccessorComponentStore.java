package com.github.wohaopa.myCtmLib.mixins.late.projectRed;

import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import mrtjp.projectred.integration.ComponentStore$;

@Mixin(value = ComponentStore$.class, remap = false)
public interface AccessorComponentStore {

    @Accessor("redstoneTorchIcons")
    void myctmlib$setRedstoneTorchIcons(IIcon[] icons);
}
