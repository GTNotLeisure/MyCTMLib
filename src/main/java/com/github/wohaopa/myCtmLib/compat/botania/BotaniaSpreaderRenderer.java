package com.github.wohaopa.myCtmLib.compat.botania;

import static com.github.wohaopa.myCtmLib.client.render.block.JsonBlockModelRenderer.draw;
import static com.github.wohaopa.myCtmLib.compat.botania.BotaniaTileRenderer.drawCentered;

import java.awt.Color;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel.BakedBlock;
import com.github.wohaopa.myCtmLib.client.render.item.JsonItemDisplayTransform;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaModels.Spreader;

import vazkii.botania.client.core.handler.ClientTickHandler;
import vazkii.botania.client.render.item.RenderLens;
import vazkii.botania.common.block.ModBlocks;
import vazkii.botania.common.block.tile.mana.TileSpreader;

public class BotaniaSpreaderRenderer implements IItemRenderer {

    public static void register() {
        ItemStack stack = new ItemStack(ModBlocks.spreader);
        for (ItemRenderType type : ItemRenderType.values()) {
            if (MinecraftForgeClient.getItemRenderer(stack, type) != null) return;
        }
        MinecraftForgeClient.registerItemRenderer(stack.getItem(), new BotaniaSpreaderRenderer());
    }

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        if (type != ItemRenderType.EQUIPPED && type != ItemRenderType.EQUIPPED_FIRST_PERSON) return false;
        var variant = variant(stack);
        return variant != null && variant.body() != null && variant.core() != null;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return helper == ItemRendererHelper.EQUIPPED_BLOCK || helper == ItemRendererHelper.BLOCK_3D;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        var variant = variant(stack);
        if (variant == null) return;
        var body = variant.body();
        var core = variant.core();
        if (body == null || core == null) return;
        GL11.glPushMatrix();
        pushRenderState();
        try {
            BotaniaTileRenderer.bindAtlas();
            JsonItemDisplayTransform.apply(
                type,
                body.item()
                    .model());
            GL11.glColor4f(1, 1, 1, 1);
            draw(core);
            tint(variant, ClientTickHandler.ticksInGame + ClientTickHandler.partialTicks);
            draw(body);
        } finally {
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }

    private static Spreader variant(ItemStack stack) {
        return switch (stack.getItemDamage()) {
            case 0 -> Spreader.MANA;
            case 1 -> Spreader.REDSTONE;
            case 2 -> Spreader.ELVEN;
            case 3 -> Spreader.GAIA;
            default -> null;
        };
    }

    private static void pushRenderState() {
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        // The housing and core use a cutout pass. The lens handles its own translucent glass.
        GL11.glDisable(GL11.GL_BLEND);
    }

    private static void tint(Spreader variant, float time) {
        if (variant == Spreader.GAIA) {
            int color = Color.HSBtoRGB(time % 180 / 180F, 0.4F, 0.9F);
            GL11.glColor3ub((byte) (color >> 16), (byte) (color >> 8), (byte) color);
        } else {
            GL11.glColor4f(1, 1, 1, 1);
        }
    }

    public static boolean render(TileSpreader tile, double x, double y, double z, float partialTicks) {
        Spreader variant = variant(tile);
        var body = variant.body();
        var core = variant.core();
        if (body == null || core == null) return false;
        var padding = BotaniaModels.padding(tile.paddingColor);
        if (tile.paddingColor != -1 && padding == null) return false;

        int phase = (tile.xCoord * 31 + tile.yCoord) * 31 + tile.zCoord;
        float time = ClientTickHandler.ticksInGame + partialTicks + Math.floorMod(phase, 360);
        var textures = Minecraft.getMinecraft()
            .getTextureManager();
        textures.bindTexture(TextureMap.locationBlocksTexture);
        pushRenderState();
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
            GL11.glRotatef(tile.rotationX + 90, 0, 1, 0);
            GL11.glRotatef(tile.rotationY, 1, 0, 0);
            tint(variant, time);
            drawCentered(body);
            if (padding != null) drawPadding(padding);
            GL11.glColor3f(1, 1, 1);
            drawCore(core, tile.hasWorldObj() ? time : 0);

            ItemStack lens = tile.getStackInSlot(0);
            if (lens != null) {
                textures.bindTexture(TextureMap.locationItemsTexture);
                // The new housing starts at z = 2/16. Seat the lens just outside the opening.
                GL11.glTranslatef(-0.375F, -0.375F, -0.376F);
                GL11.glScalef(0.75F, 0.75F, 0.75F);
                RenderLens.render(lens);
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            textures.bindTexture(TextureMap.locationBlocksTexture);
        }
        return true;
    }

    private static Spreader variant(TileSpreader tile) {
        // An ultra spreader also reports itself as dreamwood. The same accessors handle inventory flags.
        if (tile.isULTRA_SPREADER()) return Spreader.GAIA;
        if (tile.isDreamwood()) return Spreader.ELVEN;
        return tile.isRedstone() ? Spreader.REDSTONE : Spreader.MANA;
    }

    private static void drawCore(BakedBlock core, float time) {
        GL11.glPushMatrix();
        try {
            GL11.glRotatef(time % 360, 0, 1, 0);
            GL11.glTranslatef(0, (float) Math.sin(time / 20) * 0.05F, 0);
            drawCentered(core);
        } finally {
            GL11.glPopMatrix();
        }
    }

    private static void drawPadding(BakedBlock padding) {
        GL11.glPushMatrix();
        try {
            // Upstream padding faces up to preserve the wool UV orientation.
            GL11.glRotatef(-90, 1, 0, 0);
            GL11.glRotatef(180, 0, 1, 0);
            drawCentered(padding);
        } finally {
            GL11.glPopMatrix();
        }
    }
}
