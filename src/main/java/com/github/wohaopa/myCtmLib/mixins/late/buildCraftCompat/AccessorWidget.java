package com.github.wohaopa.myCtmLib.mixins.late.buildCraftCompat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "buildcraft.core.lib.gui.widgets.Widget", remap = false)
public interface AccessorWidget {

    @Accessor("x")
    int myctmlib$getX();

    @Accessor("y")
    int myctmlib$getY();
}
