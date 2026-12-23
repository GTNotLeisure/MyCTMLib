package com.github.wohaopa.MyCTMLib.mixins.late.botania;

import static com.github.wohaopa.MyCTMLib.compat.botania.BotaniaBlockRenderer.DISTRIBUTOR;

import net.minecraft.block.material.Material;

import org.spongepowered.asm.mixin.Mixin;

import vazkii.botania.common.block.BlockModContainer;
import vazkii.botania.common.block.mana.BlockDistributor;
import vazkii.botania.common.block.tile.mana.TileDistributor;

@Mixin(value = BlockDistributor.class, remap = false)
public abstract class MixinBlockDistributor extends BlockModContainer<TileDistributor> {

    protected MixinBlockDistributor(Material material) {
        super(material);
    }

    @Override
    public int getRenderType() {
        return DISTRIBUTOR.isEnabled() ? DISTRIBUTOR.getRenderId() : super.getRenderType();
    }

    @Override
    public boolean isOpaqueCube() {
        return !DISTRIBUTOR.isEnabled() && super.isOpaqueCube();
    }
}
