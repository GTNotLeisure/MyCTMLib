package com.github.wohaopa.myCtmLib.client.render.block;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.github.wohaopa.myCtmLib.client.model.AutomagyTorchModel;
import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel.Geometry;
import com.github.wohaopa.myCtmLib.core.Mods;
import com.github.wohaopa.myCtmLib.mixins.late.automagy.AccessorBlockTorchInversion;

public class AutomagyTorchRenderer {

    private static final int[] NO_TINTS = new int[0];
    private static final ThreadLocal<JsonBlockModelRenderer> RENDERERS = ThreadLocal
        .withInitial(JsonBlockModelRenderer::new);

    private AutomagyTorchRenderer() {}

    public static boolean render(Block block, IBlockAccess world, int x, int y, int z, RenderBlocks renderer) {
        if (!Mods.Automagy.isModLoaded() || !(block instanceof AccessorBlockTorchInversion torch)) return false;
        if (world.getBlock(x, y, z) != block || renderer.overrideBlockTexture != null) return false;
        if (!AutomagyTorchModel.FEATURE.isEnabled("redstone_inversion_torch")) return false;
        boolean lit = torch.myctmlib$isLit();
        int metadata = world.getBlockMetadata(x, y, z) & 7;
        if (!lit && (metadata < 1 || metadata > 4)) return false;
        AutomagyTorchModel.Snapshot snapshot = AutomagyTorchModel.INSTANCE.getSnapshot();
        if (snapshot == null) return false;

        Geometry geometry = snapshot.geometry(metadata);
        if (geometry == null) return false;
        IIcon override = lit ? null : block.getIcon(0, 0);
        JsonBlockModelRenderer context = RENDERERS.get();
        context.prepare(block, world, x, y, z, renderer);
        context.render(geometry, x, y, z, 0, 0, 0, 0xFFFFFF, NO_TINTS, false, override);
        return true;
    }
}
