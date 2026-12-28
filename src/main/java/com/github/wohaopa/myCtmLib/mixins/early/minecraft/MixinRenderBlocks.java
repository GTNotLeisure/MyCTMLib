package com.github.wohaopa.myCtmLib.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.github.wohaopa.myCtmLib.client.ctm.CtmFaceRenderer;
import com.github.wohaopa.myCtmLib.client.ctm.CtmIconManager;
import com.github.wohaopa.myCtmLib.client.ctm.LayeredFaceRender;
import com.github.wohaopa.myCtmLib.client.ctm.PaneCtmRenderer;
import com.github.wohaopa.myCtmLib.client.ctm.Textures;
import com.github.wohaopa.myCtmLib.compat.angelica.AngelicaCtmBridge;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(value = RenderBlocks.class, priority = 1100, remap = true)
public abstract class MixinRenderBlocks {

    @Unique
    private static final double myctmlib$edgeOverlap = 1.0D / 1024.0D;

    @Unique
    private boolean myctmlib$extendEdges;

    @Shadow(remap = true)
    public IBlockAccess blockAccess;

    @Shadow(remap = true)
    public abstract boolean hasOverrideBlockTexture();

    @WrapMethod(method = "renderFaceYNeg")
    private void renderFaceYNeg(Block block, double x, double y, double z, IIcon icon, Operation<Void> original) {
        renderCtmFace(block, x, y, z, icon, ForgeDirection.DOWN, original);
    }

    @WrapMethod(method = "renderFaceYPos")
    private void renderFaceYPos(Block block, double x, double y, double z, IIcon icon, Operation<Void> original) {
        renderCtmFace(block, x, y, z, icon, ForgeDirection.UP, original);
    }

    @WrapMethod(method = "renderFaceZNeg")
    private void renderFaceZNeg(Block block, double x, double y, double z, IIcon icon, Operation<Void> original) {
        renderCtmFace(block, x, y, z, icon, ForgeDirection.NORTH, original);
    }

    @WrapMethod(method = "renderFaceZPos")
    private void renderFaceZPos(Block block, double x, double y, double z, IIcon icon, Operation<Void> original) {
        renderCtmFace(block, x, y, z, icon, ForgeDirection.SOUTH, original);
    }

    @WrapMethod(method = "renderFaceXNeg")
    private void renderFaceXNeg(Block block, double x, double y, double z, IIcon icon, Operation<Void> original) {
        renderCtmFace(block, x, y, z, icon, ForgeDirection.WEST, original);
    }

    @WrapMethod(method = "renderFaceXPos")
    private void renderFaceXPos(Block block, double x, double y, double z, IIcon icon, Operation<Void> original) {
        renderCtmFace(block, x, y, z, icon, ForgeDirection.EAST, original);
    }

    @WrapMethod(method = "getBlockIconFromSideAndMetadata")
    private IIcon getBlockIconFromSideAndMetadata(Block block, int side, int metadata, Operation<IIcon> original) {
        IIcon icon = block.getIcon(side, metadata);
        return Textures.findConnectionManager(icon) == null ? original.call(block, side, metadata) : icon;
    }

    @WrapMethod(method = "getBlockIconFromSide")
    private IIcon getBlockIconFromSide(Block block, int side, Operation<IIcon> original) {
        IIcon icon = block.getBlockTextureFromSide(side);
        return Textures.findConnectionManager(icon) == null ? original.call(block, side) : icon;
    }

    @Inject(method = "renderBlockPane", at = @At("HEAD"), cancellable = true)
    private void renderMyCtmPane(BlockPane pane, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (blockAccess == null || hasOverrideBlockTexture()) {
            return;
        }

        IIcon icon = pane.getIcon(ForgeDirection.DOWN.ordinal(), blockAccess.getBlockMetadata(x, y, z));
        CtmIconManager manager = Textures.findConnectionManager(icon);
        if (manager == null) {
            return;
        }
        boolean handled = pane.getClass() == BlockPane.class
            ? PaneCtmRenderer.renderThin((RenderBlocks) (Object) this, blockAccess, pane, x, y, z, icon, manager)
            : PaneCtmRenderer.renderThick((RenderBlocks) (Object) this, blockAccess, pane, x, y, z, icon, manager);
        if (handled) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "renderBlockStainedGlassPane", at = @At("HEAD"), cancellable = true)
    private void renderMyCtmStainedPane(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (!(block instanceof BlockPane pane) || blockAccess == null || hasOverrideBlockTexture()) {
            return;
        }

        IIcon icon = pane.getIcon(ForgeDirection.DOWN.ordinal(), blockAccess.getBlockMetadata(x, y, z));
        CtmIconManager manager = Textures.findConnectionManager(icon);
        if (manager != null
            && PaneCtmRenderer.renderThick((RenderBlocks) (Object) this, blockAccess, pane, x, y, z, icon, manager)) {
            cir.setReturnValue(true);
        }
    }

    @Unique
    private void renderCtmFace(Block block, double x, double y, double z, IIcon icon, ForgeDirection direction,
        Operation<Void> original) {
        if (icon == null || hasOverrideBlockTexture()) {
            original.call(block, x, y, z, icon);
            return;
        }

        RenderBlocks renderer = (RenderBlocks) (Object) this;
        CtmIconManager manager = Textures.findConnectionManager(icon);
        if (blockAccess == null) {
            if (manager == null || !Textures.renderInventoryBlock(renderer, block, x, y, z, icon, manager, direction)) {
                original.call(block, x, y, z, icon);
            }
            return;
        }

        if (manager == null && !LayeredFaceRender.isActive(renderer, direction, x, y, z)) {
            original.call(block, x, y, z, icon);
            return;
        }

        boolean previous = myctmlib$extendEdges;
        myctmlib$extendEdges = myctmlib$isSolidCube(renderer, x, y, z);
        try {
            if (manager != null) {
                AngelicaCtmBridge.dropQueuedFace();
                if (Textures.renderWorldBlock(renderer, blockAccess, block, x, y, z, icon, manager, direction)) {
                    return;
                }
            }
            if (LayeredFaceRender.needsQuadrantSplit(renderer, direction, x, y, z)) {
                AngelicaCtmBridge.dropQueuedFace();
                CtmFaceRenderer.renderMatchingSplitLayer(renderer, block, x, y, z, icon, direction, original::call);
                return;
            }
            original.call(block, x, y, z, icon);
        } finally {
            myctmlib$extendEdges = previous;
        }
    }

    @Unique
    private boolean myctmlib$isSolidCube(RenderBlocks renderer, double x, double y, double z) {
        // GregTech nudges each layer along its normal with nextUp/nextDown before drawing the face.
        return (float) renderer.renderMinX == 0 && (float) renderer.renderMinY == 0
            && (float) renderer.renderMinZ == 0
            && (float) renderer.renderMaxX == 1
            && (float) renderer.renderMaxY == 1
            && (float) renderer.renderMaxZ == 1
            && ForgeHooksClient.getWorldRenderPass() == 0
            && blockAccess.getBlock((int) x, (int) y, (int) z)
                .isOpaqueCube();
    }

    @Unique
    private double myctmlib$extendEdge(double bound) {
        if (!myctmlib$extendEdges) return bound;
        if (bound == 0) return -myctmlib$edgeOverlap;
        if (bound == 1) return 1 + myctmlib$edgeOverlap;
        return bound;
    }

    // Only readjust in-plane positions after UV calculation. Leave the face depth, shared midpoints and
    // bounds already extended by another renderer intact.
    @ModifyExpressionValue(
        method = { "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg", "renderFaceZPos" },
        slice = @Slice(from = @At(value = "INVOKE:LAST", target = "Lnet/minecraft/util/IIcon;getInterpolatedV(D)F")),
        at = { @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderMinX:D"),
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderMaxX:D") },
        require = 8)
    private double myctmlib$extendX(double bound) {
        return myctmlib$extendEdge(bound);
    }

    @ModifyExpressionValue(
        method = { "renderFaceXNeg", "renderFaceXPos", "renderFaceZNeg", "renderFaceZPos" },
        slice = @Slice(from = @At(value = "INVOKE:LAST", target = "Lnet/minecraft/util/IIcon;getInterpolatedV(D)F")),
        at = { @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderMinY:D"),
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderMaxY:D") },
        require = 8)
    private double myctmlib$extendY(double bound) {
        return myctmlib$extendEdge(bound);
    }

    @ModifyExpressionValue(
        method = { "renderFaceXNeg", "renderFaceXPos", "renderFaceYNeg", "renderFaceYPos" },
        slice = @Slice(from = @At(value = "INVOKE:LAST", target = "Lnet/minecraft/util/IIcon;getInterpolatedV(D)F")),
        at = { @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderMinZ:D"),
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderMaxZ:D") },
        require = 8)
    private double myctmlib$extendZ(double bound) {
        return myctmlib$extendEdge(bound);
    }
}
