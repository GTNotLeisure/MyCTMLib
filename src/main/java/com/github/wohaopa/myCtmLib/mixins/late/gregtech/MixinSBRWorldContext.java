package com.github.wohaopa.myCtmLib.mixins.late.gregtech;

import net.minecraft.util.IIcon;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.github.wohaopa.myCtmLib.client.ctm.LayeredFaceRender;
import com.github.wohaopa.myCtmLib.client.ctm.Textures;
import com.github.wohaopa.myCtmLib.compat.gregtech.GTNHIntegrationHelper;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import gregtech.api.interfaces.ITexture;
import gregtech.api.render.ISBRWorldContext;
import gregtech.common.render.SBRWorldContext;

@Mixin(value = SBRWorldContext.class, remap = false)
public abstract class MixinSBRWorldContext {

    @WrapMethod(method = "renderNegativeYFacing")
    private void myctmlib$renderDown(ITexture[] textures, Operation<Void> original) {
        myctmlib$renderLayers(textures, original, ForgeDirection.DOWN);
    }

    @WrapMethod(method = "renderPositiveYFacing")
    private void myctmlib$renderUp(ITexture[] textures, Operation<Void> original) {
        myctmlib$renderLayers(textures, original, ForgeDirection.UP);
    }

    @WrapMethod(method = "renderNegativeZFacing")
    private void myctmlib$renderNorth(ITexture[] textures, Operation<Void> original) {
        myctmlib$renderLayers(textures, original, ForgeDirection.NORTH);
    }

    @WrapMethod(method = "renderPositiveZFacing")
    private void myctmlib$renderSouth(ITexture[] textures, Operation<Void> original) {
        myctmlib$renderLayers(textures, original, ForgeDirection.SOUTH);
    }

    @WrapMethod(method = "renderNegativeXFacing")
    private void myctmlib$renderWest(ITexture[] textures, Operation<Void> original) {
        myctmlib$renderLayers(textures, original, ForgeDirection.WEST);
    }

    @WrapMethod(method = "renderPositiveXFacing")
    private void myctmlib$renderEast(ITexture[] textures, Operation<Void> original) {
        myctmlib$renderLayers(textures, original, ForgeDirection.EAST);
    }

    @Unique
    private void myctmlib$renderLayers(ITexture[] textures, Operation<Void> original, ForgeDirection direction) {
        try (LayeredFaceRender ignored = myctmlib$beginCtmFace((ISBRWorldContext) this, textures, direction)) {
            original.call((Object) textures);
        }
    }

    @Unique
    private LayeredFaceRender myctmlib$beginCtmFace(ISBRWorldContext context, ITexture[] textures,
        ForgeDirection direction) {
        if (textures == null || context.getRenderBlocks()
            .hasOverrideBlockTexture()) return null;
        // All layers on a CTM face must share both its perimeter and its tessellation.
        boolean connected = false;
        boolean split = false;
        for (ITexture texture : textures) {
            if (texture == null || !texture.isValidTexture()) {
                continue;
            }
            IIcon icon = GTNHIntegrationHelper.resolveTextureIcon(texture, direction);
            if (Textures.findConnectionManager(icon) == null) continue;
            connected = true;
            if (Textures.facePlansQuadrantSplit(
                context.getBlockAccess(),
                context.getX(),
                context.getY(),
                context.getZ(),
                icon,
                direction)) {
                split = true;
                break;
            }
        }
        return connected
            ? LayeredFaceRender
                .begin(context.getRenderBlocks(), direction, context.getX(), context.getY(), context.getZ(), split)
            : null;
    }
}
