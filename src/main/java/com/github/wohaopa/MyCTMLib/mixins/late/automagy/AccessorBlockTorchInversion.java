package com.github.wohaopa.myCtmLib.mixins.late.automagy;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "tuhljin.automagy.blocks.BlockTorchInversion", remap = false)
public interface AccessorBlockTorchInversion {

    @Accessor("isLit")
    boolean myctmlib$isLit();
}
