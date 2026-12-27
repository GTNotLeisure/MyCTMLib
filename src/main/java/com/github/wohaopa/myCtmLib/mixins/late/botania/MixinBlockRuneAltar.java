package com.github.wohaopa.myCtmLib.mixins.late.botania;

import static com.github.wohaopa.myCtmLib.compat.botania.BotaniaBlockRenderer.RUNIC_ALTAR;

import net.minecraft.block.material.Material;

import org.spongepowered.asm.mixin.Mixin;

import vazkii.botania.common.block.BlockModContainer;
import vazkii.botania.common.block.mana.BlockRuneAltar;
import vazkii.botania.common.block.tile.TileRuneAltar;

@Mixin(value = BlockRuneAltar.class, remap = false)
public abstract class MixinBlockRuneAltar extends BlockModContainer<TileRuneAltar> {

    protected MixinBlockRuneAltar(Material material) {
        super(material);
    }

    @Override
    public int getRenderType() {
        return RUNIC_ALTAR.isEnabled() ? RUNIC_ALTAR.getRenderId() : super.getRenderType();
    }
}
