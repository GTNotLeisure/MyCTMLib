package com.github.wohaopa.myCtmLib.client.render.item;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.client.model.JsonItemModel.BakedItem;
import com.gtnewhorizon.gtnhlib.client.renderer.cel.model.quad.ModelQuadView;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ItemIconOverlayRenderer {

    private BakedItem cachedModel;
    private float backZ;

    public static void drawGuiIcon(IIcon icon, float x, float y, float z, int argb) {
        if (icon == null) return;
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_CURRENT_BIT);
        try {
            GL11.glTranslatef(x, y, z);
            GL11.glColor4ub((byte) (argb >> 16), (byte) (argb >> 8), (byte) argb, (byte) (argb >>> 24));
            drawGuiTexture(
                TextureMap.locationItemsTexture,
                icon.getMinU(),
                icon.getMinV(),
                icon.getMaxU(),
                icon.getMaxV());
        } finally {
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }

    public static void drawGuiTexture(ResourceLocation texture, float u0, float v0, float u1, float v1) {
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        try {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(texture);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            tessellator.addVertexWithUV(0, 16, 0, u0, v1);
            tessellator.addVertexWithUV(16, 16, 0, u1, v1);
            tessellator.addVertexWithUV(16, 0, 0, u1, v0);
            tessellator.addVertexWithUV(0, 0, 0, u0, v0);
            tessellator.draw();
        } finally {
            GL11.glPopAttrib();
        }
    }

    public void renderUnderlay(ItemRenderType type, BakedItem model, IIcon icon) {
        if (icon == null) {
            return;
        }
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glPushMatrix();
        boolean depthWrite = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        try {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(TextureMap.locationItemsTexture);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

            if (type == ItemRenderType.INVENTORY) {
                GL11.glDisable(GL11.GL_DEPTH_TEST);
                GL11.glDepthMask(false);
                GL11.glDisable(GL11.GL_CULL_FACE);
                drawQuad(icon, 0.0F, 16.0F, 16.0F, 0.0F, 0.0F, false);
            } else {
                updateBounds(model);
                JsonItemDisplayTransform.apply(type, model.model());
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDepthFunc(GL11.GL_LEQUAL);
                GL11.glEnable(GL11.GL_CULL_FACE);
                drawQuad(icon, 0.0F, 1.0F, 0.0F, 1.0F, backZ, false);
                drawQuad(icon, 1.0F, 0.0F, 0.0F, 1.0F, backZ, true);
            }
        } finally {
            GL11.glDepthMask(depthWrite);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private void updateBounds(BakedItem model) {
        if (cachedModel == model) {
            return;
        }
        float minZ = 0.0F;
        for (ModelQuadView quad : model.quads()) {
            for (int vertex = 0; vertex < 4; vertex++) {
                minZ = Math.min(minZ, quad.getZ(vertex));
            }
        }
        backZ = minZ - 0.001F;
        cachedModel = model;
    }

    private void drawQuad(IIcon icon, float left, float right, float bottom, float top, float z, boolean back) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        tessellator.setNormal(0.0F, 0.0F, back ? -1.0F : 1.0F);
        tessellator.addVertexWithUV(left, bottom, z, icon.getMinU(), icon.getMaxV());
        tessellator.addVertexWithUV(right, bottom, z, icon.getMaxU(), icon.getMaxV());
        tessellator.addVertexWithUV(right, top, z, icon.getMaxU(), icon.getMinV());
        tessellator.addVertexWithUV(left, top, z, icon.getMinU(), icon.getMinV());
        tessellator.draw();
    }
}
