package com.github.wohaopa.myCtmLib.mixins.late.projectRed;

import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import mrtjp.projectred.fabrication.ICComponentStore$;

@Mixin(value = ICComponentStore$.class, remap = false)
public interface AccessorICComponentStore {

    @Accessor("torchOffIcon")
    void myctmlib$setTorchOffIcon(IIcon icons);

    @Accessor("torchOnIcon")
    void myctmlib$setTorchOnIcon(IIcon icons);
}
