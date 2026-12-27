package com.github.wohaopa.myCtmLib.compat.botania;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.client.render.block.JsonBlockModelRenderer;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;

public class BotaniaBlockRenderer implements ISimpleBlockRenderingHandler {

    public static final BotaniaBlockRenderer RUNIC_ALTAR = new BotaniaBlockRenderer("runic_altar");
    public static final BotaniaBlockRenderer DISTRIBUTOR = new BotaniaBlockRenderer("mana_distributor");
    public static final BotaniaBlockRenderer ANCIENT_EYE = new BotaniaBlockRenderer("eye_of_the_ancients");

    private static final int[] NO_TINTS = {};
    private static final ThreadLocal<JsonBlockModelRenderer> RENDERER = ThreadLocal
        .withInitial(JsonBlockModelRenderer::new);

    private final String model;
    private final int id = RenderingRegistry.getNextAvailableRenderId();

    private BotaniaBlockRenderer(String model) {
        this.model = model;
    }

    public static void register() {
        RenderingRegistry.registerBlockHandler(RUNIC_ALTAR);
        RenderingRegistry.registerBlockHandler(DISTRIBUTOR);
        RenderingRegistry.registerBlockHandler(ANCIENT_EYE);
    }

    public boolean isEnabled() {
        return BotaniaModels.get(model) != null;
    }

    @Override
    public int getRenderId() {
        return id;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        var baked = BotaniaModels.get(model);
        if (baked == null) return;
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            JsonBlockModelRenderer.draw(baked);
        } finally {
            GL11.glPopMatrix();
        }
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        var baked = BotaniaModels.get(model);
        if (baked == null) return false;
        var target = RENDERER.get();
        target.prepare(block, world, x, y, z, renderer);
        target.render(
            baked.orientations()[BotaniaModels.UNROTATED],
            x,
            y,
            z,
            0,
            0,
            0,
            0xFFFFFF,
            NO_TINTS,
            false,
            renderer.overrideBlockTexture);
        return true;
    }
}
