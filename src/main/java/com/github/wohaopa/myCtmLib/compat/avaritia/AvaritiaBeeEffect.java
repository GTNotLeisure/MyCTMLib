package com.github.wohaopa.myCtmLib.compat.avaritia;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.model.JsonItemModel.BakedItem;
import com.github.wohaopa.myCtmLib.client.render.item.ItemIconOverlayRenderer;
import com.github.wohaopa.myCtmLib.client.render.item.JsonItemDisplayTransform;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeVariantTextures.Effect;
import com.gtnewhorizon.gtnhlib.client.renderer.postprocessing.shaders.UniversiumShader;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fox.spiteful.avaritia.Config;
import fox.spiteful.avaritia.items.LudicrousItems;
import fox.spiteful.avaritia.render.CosmicRenderShenanigans;
import fox.spiteful.avaritia.render.ICosmicRenderItem;
import fox.spiteful.avaritia.render.IHaloRenderItem;

@SideOnly(Side.CLIENT)
public class AvaritiaBeeEffect implements Effect, ICosmicRenderItem, IHaloRenderItem {

    private final IIcon body;
    private final boolean infinity;
    private final IIcon halo;
    private boolean shaderFailed;

    public static Effect create(String bodyTexture, boolean infinity) {
        return new AvaritiaBeeEffect(bodyTexture, infinity);
    }

    private AvaritiaBeeEffect(String bodyTexture, boolean infinity) {
        this.infinity = infinity;
        body = Minecraft.getMinecraft()
            .getTextureMapBlocks()
            .getAtlasSprite(bodyTexture);
        // Use the animated item atlas sprite supplied by Avaritia's corresponding ingot.
        var ingot = new ItemStack(LudicrousItems.resource, 1, infinity ? 6 : 4);
        halo = ((IHaloRenderItem) ingot.getItem()).getHaloTexture(ingot);
    }

    @Override
    public IIcon getMaskTexture(ItemStack stack, EntityPlayer player) {
        return body;
    }

    @Override
    public float getMaskMultiplier(ItemStack stack, EntityPlayer player) {
        return infinity ? 0.22F : 0.58F;
    }

    @Override
    public boolean drawHalo(ItemStack stack) {
        return halo != null;
    }

    @Override
    public IIcon getHaloTexture(ItemStack stack) {
        return halo;
    }

    @Override
    public int getHaloSize(ItemStack stack) {
        return infinity ? 3 : 5;
    }

    @Override
    public boolean drawPulseEffect(ItemStack stack) {
        return infinity && Config.flashyAnimations;
    }

    @Override
    public int getHaloColour(ItemStack stack) {
        if (!infinity) return 0x889EBBFF;
        int alpha = 88;
        if (drawPulseEffect(stack)) {
            alpha += (int) (18 * Math.sin(Minecraft.getSystemTime() % 3600 * Math.PI / 1800));
        }
        return alpha << 24 | 0xFFDFA4;
    }

    @Override
    public void drawHaloAt(ItemStack stack, int x, int y, float z, float scale) {
        if (!drawHalo(stack)) return;
        float size = scale * (1F + getHaloSize(stack) / 8F);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x + 8, y + 8, z);
            GL11.glScalef(size, size, 1);
            ItemIconOverlayRenderer.drawGuiIcon(getHaloTexture(stack), -8, -8, 0, getHaloColour(stack));
        } finally {
            GL11.glPopMatrix();
        }
    }

    @Override
    public void drawStars(ItemStack stack, ItemRenderType type, BakedItem pose, int x, int y, float z, float scale) {
        drawStars(stack, type, pose, x, y, z, scale, false);
    }

    @Override
    public void drawGuiStars(ItemStack stack, BakedItem pose, int x, int y, float z, float scale) {
        drawStars(stack, ItemRenderType.INVENTORY, pose, x, y, z, scale, true);
    }

    private void drawStars(ItemStack stack, ItemRenderType type, BakedItem pose, int x, int y, float z, float scale,
        boolean gui) {
        if (shaderFailed || !GLContext.getCapabilities().OpenGL20 || GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM) != 0)
            return;
        boolean inventory = type == ItemRenderType.INVENTORY;
        var player = Minecraft.getMinecraft().thePlayer;
        if (!inventory && player == null) return;
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_CURRENT_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT);
        GL11.glPushMatrix();
        try {
            var shader = UniversiumShader.getInstance();
            if (shader.getProgram() == 0) {
                shaderFailed = true;
                return;
            }
            if (infinity) {
                shader.setBackgroundColor(0.26F, 0.11F, 0.34F)
                    .setStarColor(1.7F);
            } else {
                shader.setBackgroundColor(0.01F, 0.02F, 0.05F)
                    .setStarColor(0.25F, 0.35F, 0.55F, 0.3F, 0.5F, 0.8F);
            }
            boolean previousInventory = CosmicRenderShenanigans.inventoryRender;
            float previousOpacity = CosmicRenderShenanigans.cosmicOpacity;
            try {
                CosmicRenderShenanigans.inventoryRender = inventory;
                CosmicRenderShenanigans.cosmicOpacity = getMaskMultiplier(stack, player);
                CosmicRenderShenanigans.useShader();
                Minecraft.getMinecraft()
                    .getTextureManager()
                    .bindTexture(TextureMap.locationBlocksTexture);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glDisable(GL11.GL_ALPHA_TEST);
                GL11.glDisable(GL11.GL_LIGHTING);
                GL11.glEnable(GL11.GL_CULL_FACE);
                GL11.glDepthMask(false);
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDepthFunc(GL11.GL_LEQUAL);
                if (gui) {
                    JsonItemDisplayTransform.applyGui(pose.model(), x, y, z, scale);
                } else {
                    JsonItemDisplayTransform.apply(type, pose.model());
                }
                drawMask(pose, getMaskTexture(stack, player));
            } finally {
                CosmicRenderShenanigans.inventoryRender = previousInventory;
                CosmicRenderShenanigans.cosmicOpacity = previousOpacity;
                CosmicRenderShenanigans.releaseShader();
            }
        } catch (RuntimeException | LinkageError error) {
            shaderFailed = true;
            MyCTMLib.LOG.warn("Cannot render Avaritia bee stars, keeping the textured bee", error);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private static void drawMask(BakedItem pose, IIcon mask) {
        // Reuse the posed body UVs. Eyes, stripes, crown and wings keep their original pixels.
        var tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorOpaque_F(1, 1, 1);
        for (var quad : pose.quads()) {
            if (quad.celeritas$getSprite() != mask) continue;
            for (int v = 0; v < 4; v++) {
                tessellator.addVertexWithUV(quad.getX(v), quad.getY(v), quad.getZ(v), quad.getTexU(v), quad.getTexV(v));
            }
        }
        tessellator.draw();
    }
}
