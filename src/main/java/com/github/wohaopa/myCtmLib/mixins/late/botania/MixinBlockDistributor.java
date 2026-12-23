package com.github.wohaopa.myCtmLib.mixins.late.botania;

import static com.github.wohaopa.myCtmLib.compat.botania.BotaniaBlockRenderer.DISTRIBUTOR;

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

    @Override
    public boolean renderAsNormalBlock() {
        return !DISTRIBUTOR.isEnabled() && super.renderAsNormalBlock();
    }

    @Override
    public boolean func_149730_j() {
        // Block caches opacity in its constructor, before the resource pack can select the open model.
        return !DISTRIBUTOR.isEnabled() && super.func_149730_j();
    }

    @Override
    public int getLightOpacity() {
        return DISTRIBUTOR.isEnabled() ? 0 : super.getLightOpacity();
    }
}
