package com.github.wohaopa.myCtmLib.mixins.late.forestry;

import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import forestry.core.tiles.TileForestry;

@Mixin(value = TileForestry.class, remap = false)
public interface AccessorTileForestry {

    @Invoker("getOrientation")
    ForgeDirection myctmlib$getOrientation();
}
