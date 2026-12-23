package com.github.wohaopa.myCtmLib.mixins.late.botania;

import static com.github.wohaopa.myCtmLib.compat.botania.BotaniaBlockRenderer.ANCIENT_EYE;

import net.minecraft.block.material.Material;

import org.spongepowered.asm.mixin.Mixin;

import vazkii.botania.common.block.BlockForestEye;
import vazkii.botania.common.block.BlockModContainer;
import vazkii.botania.common.block.tile.TileForestEye;

@Mixin(value = BlockForestEye.class, remap = false)
public abstract class MixinBlockForestEye extends BlockModContainer<TileForestEye> {

    protected MixinBlockForestEye(Material material) {
        super(material);
    }

    @Override
    public int getRenderType() {
        return ANCIENT_EYE.isEnabled() ? ANCIENT_EYE.getRenderId() : super.getRenderType();
    }
}
