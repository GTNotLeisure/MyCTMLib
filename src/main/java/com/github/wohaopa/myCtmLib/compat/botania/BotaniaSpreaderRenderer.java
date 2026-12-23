package com.github.wohaopa.myCtmLib.compat.botania;

import static com.github.wohaopa.myCtmLib.client.render.block.JsonBlockModelRenderer.draw;

import java.awt.Color;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel.BakedBlock;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaModels.Spreader;

import vazkii.botania.client.core.handler.ClientTickHandler;
import vazkii.botania.client.render.item.RenderLens;
import vazkii.botania.common.block.tile.mana.TileSpreader;

public class BotaniaSpreaderRenderer {

    public static boolean render(TileSpreader tile, double x, double y, double z, float partialTicks) {
        Spreader variant = variant(tile);
        var body = variant.body();
        var core = variant.core();
        if (body == null || core == null) return false;
        var padding = BotaniaModels.padding(tile.paddingColor);
        if (tile.paddingColor != -1 && padding == null) return false;

        float time = ClientTickHandler.ticksInGame + partialTicks;
        var textures = Minecraft.getMinecraft()
            .getTextureManager();
        textures.bindTexture(TextureMap.locationBlocksTexture);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
            GL11.glRotatef(tile.rotationX + 90, 0, 1, 0);
            GL11.glRotatef(tile.rotationY, 1, 0, 0);
            if (variant == Spreader.GAIA) {
                int phase = (tile.xCoord * 31 + tile.yCoord) * 31 + tile.zCoord;
                int color = Color.HSBtoRGB((time * 2 + Math.floorMod(phase, 360)) % 360 / 360F, 0.4F, 0.9F);
                GL11.glColor3ub((byte) (color >> 16), (byte) (color >> 8), (byte) color);
            } else {
                GL11.glColor3f(1, 1, 1);
            }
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

    private static void drawCentered(BakedBlock model) {
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        draw(model);
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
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
