package com.github.wohaopa.myCtmLib.client.render.item;

import java.util.Arrays;
import java.util.function.IntPredicate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.client.model.JsonItemModel.BakedItem;
import com.gtnewhorizon.gtnhlib.client.renderer.cel.model.quad.ModelQuadView;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class JsonItemModelRenderer {

    private static final int UNTINTED = 0xFFFFFF;
    private static final int[] NO_TINTS = new int[0];

    private int[] tintColors = NO_TINTS;
    private final ItemIconOverlayRenderer overlayRenderer = new ItemIconOverlayRenderer();

    public void render(ItemRenderType type, ItemStack stack, BakedItem model) {
        renderModel(stack, model, null, () -> JsonItemDisplayTransform.apply(type, model.model()));
    }

    public void render(ItemRenderType type, ItemStack stack, BakedItem model, int[] tints) {
        renderModel(stack, model, tints, () -> JsonItemDisplayTransform.apply(type, model.model()));
    }

    public void render(ItemRenderType type, ItemStack stack, BakedItem model, Runnable modelTransform) {
        renderModel(stack, model, null, () -> {
            JsonItemDisplayTransform.apply(type, model.model());
            modelTransform.run();
        });
    }

    public void renderCentered(BakedItem model, int[] tints) {
        renderModel(null, model, tints == null ? NO_TINTS : tints, () -> GL11.glTranslatef(-0.5F, -0.5F, -0.5F));
    }

    public void renderWithOverlay(ItemRenderType type, ItemStack stack, BakedItem model, IIcon overlay) {
        if (type != ItemRenderType.INVENTORY) overlayRenderer.renderUnderlay(type, model, overlay);
        render(type, stack, model);
        if (type == ItemRenderType.INVENTORY) ItemIconOverlayRenderer.drawGuiIcon(overlay, 0, 0, 0, 0xFFFFFFFF);
    }

    public void renderGui(ItemStack stack, BakedItem model, int x, int y, float zLevel) {
        renderGui(stack, model, x, y, zLevel, null, 0xFFFFFFFF, null, 1.0F);
    }

    public void renderGui(ItemStack stack, BakedItem model, int x, int y, float zLevel, int[] tints, int argb,
        IntPredicate preserveColor) {
        renderGui(stack, model, x, y, zLevel, tints, argb, preserveColor, 1.0F);
    }

    public void renderGui(ItemStack stack, BakedItem model, int x, int y, float zLevel, int[] tints, int argb,
        IntPredicate preserveColor, float scale) {
        renderGui(stack, model, x, y, zLevel, tints, argb, preserveColor, scale, null);
    }

    public void renderGui(ItemStack stack, BakedItem model, int x, int y, float zLevel, int[] tints, int argb,
        IntPredicate preserveColor, float scale, IntPredicate backgroundPass) {
        renderModel(stack, model, tints, argb, preserveColor, false, backgroundPass, () -> {
            // Keep the model beside the slot layer so the original species texture can remain the top pass.
            // Depth testing is disabled below because container backgrounds may already occupy this depth.
            GL11.glTranslatef(x + 8.0F, y + 8.0F, zLevel + 0.01F);
            GL11.glScalef(16.0F, -16.0F, 16.0F);
            GL11.glScalef(scale, scale, scale);
            JsonItemDisplayTransform.applyGui(model.model());
        });
    }

    private void renderModel(ItemStack stack, BakedItem model, int[] tints, Runnable transform) {
        renderModel(stack, model, tints, 0xFFFFFFFF, null, true, null, transform);
    }

    private void renderModel(ItemStack stack, BakedItem model, int[] tints, int argb, IntPredicate preserveColor,
        boolean depthTest, IntPredicate backgroundPass, Runnable transform) {
        Tessellator tessellator = Tessellator.instance;
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glPushMatrix();
        try {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(TextureMap.locationBlocksTexture);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            if (depthTest) {
                GL11.glEnable(GL11.GL_CULL_FACE);
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDepthMask(true);
                GL11.glDepthFunc(GL11.GL_LEQUAL);
            } else {
                // GUI slots are already clipped by their container. Depth testing here cuts wings and antennae
                // against the slot background, especially when a resource pack rotates the bee display pose.
                GL11.glDisable(GL11.GL_CULL_FACE);
                GL11.glDisable(GL11.GL_DEPTH_TEST);
                GL11.glDepthMask(false);
            }
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            transform.run();
            if (tints == null) {
                prepareTintColors(stack, model.tintIndices());
            }
            int[] colors = tints == null ? tintColors : tints;
            tessellator.startDrawingQuads();

            ModelQuadView[] quads = model.quads();
            float[] shades = model.shades();
            for (int pass = 0; pass < (backgroundPass == null ? 1 : 2); pass++) {
                for (int index = 0; index < quads.length; index++) {
                    if (backgroundPass != null && backgroundPass.test(index) != (pass == 0)) continue;
                    int modulation = preserveColor != null && preserveColor.test(index) ? argb | 0xFFFFFF : argb;
                    renderQuad(tessellator, quads[index], shades[index], colors, modulation);
                }
            }

            tessellator.draw();
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private void prepareTintColors(ItemStack stack, int[] tintIndices) {
        int passes = stack.getItem()
            .getRenderPasses(stack.getItemDamage());
        int required = 0;
        for (int tintIndex : tintIndices) {
            if (tintIndex >= 0 && tintIndex < passes) required = Math.max(required, tintIndex + 1);
        }
        if (tintColors.length != required) {
            tintColors = new int[required];
        }
        Arrays.fill(tintColors, UNTINTED);
        for (int tintIndex : tintIndices) {
            if (tintIndex >= 0 && tintIndex < passes) {
                tintColors[tintIndex] = stack.getItem()
                    .getColorFromItemStack(stack, tintIndex);
            }
        }
    }

    private void renderQuad(Tessellator tessellator, ModelQuadView quad, float shade, int[] colors, int argb) {
        int tintIndex = quad.getColorIndex();
        int color = tintIndex >= 0 && tintIndex < colors.length ? colors[tintIndex] : UNTINTED;
        float red = ((color >> 16) & 255) / 255F * shade;
        float green = ((color >> 8) & 255) / 255F * shade;
        float blue = (color & 255) / 255F * shade;
        if (argb == 0xFFFFFFFF) {
            tessellator.setColorOpaque_F(red, green, blue);
        } else {
            tessellator.setColorRGBA_F(
                red * ((argb >> 16) & 255) / 255F,
                green * ((argb >> 8) & 255) / 255F,
                blue * (argb & 255) / 255F,
                (argb >>> 24) / 255F);
        }

        for (int index = 0; index < 4; index++) {
            tessellator.addVertexWithUV(
                quad.getX(index),
                quad.getY(index),
                quad.getZ(index),
                quad.getTexU(index),
                quad.getTexV(index));
        }
    }
}
