package com.github.wohaopa.MyCTMLib.mixins.early.angelica;

import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.github.wohaopa.MyCTMLib.client.ctm.Textures;
import com.github.wohaopa.MyCTMLib.compat.angelica.CtmPackPriority;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.prupe.mcpatcher.ctm.RenderBlockState;
import com.prupe.mcpatcher.ctm.TileOverride;
import com.prupe.mcpatcher.ctm.TileOverrideIterator;

@Mixin(value = TileOverrideIterator.class, remap = false)
public abstract class MixinTileOverrideIterator {

    @Shadow
    protected IIcon currentIcon;

    @WrapOperation(
        method = "go",
        at = @At(
            value = "INVOKE",
            target = "Lcom/prupe/mcpatcher/ctm/TileOverrideIterator;getTile(Lcom/prupe/mcpatcher/ctm/TileOverride;Lcom/prupe/mcpatcher/ctm/RenderBlockState;Lnet/minecraft/util/IIcon;)Lnet/minecraft/util/IIcon;"),
        require = 1)
    private IIcon myctmlib$selectTile(TileOverrideIterator iterator, TileOverride rule, RenderBlockState state,
        IIcon originalIcon, Operation<IIcon> original) {
        if (Textures.findConnectionManager(currentIcon) != null
            || !CtmPackPriority.allows(rule.properties.getResource(), originalIcon, currentIcon)) {
            return null;
        }
        return original.call(iterator, rule, state, originalIcon);
    }
}
