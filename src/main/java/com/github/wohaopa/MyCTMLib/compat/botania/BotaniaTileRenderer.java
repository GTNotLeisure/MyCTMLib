package com.github.wohaopa.myCtmLib.compat.botania;

import static com.github.wohaopa.myCtmLib.client.render.block.JsonBlockModelRenderer.draw;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel.BakedBlock;

import vazkii.botania.client.core.handler.ClientTickHandler;
import vazkii.botania.client.core.handler.MultiblockRenderHandler;

public class BotaniaTileRenderer {

    private static void bindAtlas() {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
    }

    public static void renderBasin(BakedBlock model) {
        renderModelBase(model, 0);
    }

    public static void renderModelBase(BakedBlock model, float angleRadians) {
        bindAtlas();
        GL11.glPushMatrix();
        try {
            // Legacy ModelBase coordinates start 24 pixels above the floor.
            if (angleRadians != 0) GL11.glRotatef((float) Math.toDegrees(angleRadians), 0, 1, 0);
            GL11.glScalef(1, -1, -1);
            GL11.glTranslatef(-0.5F, -1.5F, -0.5F);
            draw(model);
        } finally {
            GL11.glPopMatrix();
        }
    }

    public static boolean renderPump(float stroke) {
        var body = BotaniaModels.get("pump");
        var head = BotaniaModels.get("pump_head");
        if (body == null || head == null) return false;
        bindAtlas();
        GL11.glPushMatrix();
        try {
            // Legacy facing is already applied. Its local head starts at -Z with Y pointing down.
            GL11.glScalef(-1, -1, 1);
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            draw(body);
            GL11.glTranslatef(0, 0, stroke / 14F);
            draw(head);
        } finally {
            GL11.glPopMatrix();
        }
        return true;
    }

    public static boolean renderPylon(int meta, TileEntity tile, double x, double y, double z, float partialTicks) {
        var crystal = BotaniaModels.get(switch (meta) {
            case 1 -> "natura_pylon";
            case 2 -> "gaia_pylon";
            default -> "mana_pylon";
        });
        if (crystal == null) return false;
        var ring = BotaniaModels.get(switch (meta) {
            case 1 -> "natura_pylon_ring";
            case 2 -> "gaia_pylon_ring";
            default -> "mana_pylon_ring";
        });
        if (ring == null) return false;

        boolean world = tile.hasWorldObj();
        int phase = (tile.xCoord * 31 + tile.yCoord) * 31 + tile.zCoord;
        float time = world ? ClientTickHandler.ticksInGame + partialTicks + Math.floorMod(phase, 360) : 0;
        float wave = (float) Math.sin(time / 20F);
        float alpha = MultiblockRenderHandler.rendering ? 0.6F : 1F;
        float lightX = OpenGlHelper.lastBrightnessX;
        float lightY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glPushMatrix();
        try {
            bindAtlas();
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1, 1, 1, alpha);
            GL11.glTranslated(x + 0.5, y + (world ? 0.5 : 0.7), z + 0.5);
            GL11.glPushMatrix();
            try {
                GL11.glRotatef(-time * 1.5F, 0, 1, 0);
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                draw(ring);
            } finally {
                GL11.glPopMatrix();
            }

            GL11.glTranslatef(0, -wave / 17.5F, 0);
            GL11.glRotatef(time, 0, 1, 0);
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            draw(crystal);

            // The old shader samples a standalone texture. Keep the glow inside the stitched sprite.
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glColor4f(1, 1, 1, alpha * (0.43F + wave * 0.25F));
            GL11.glTranslatef(-0.05F, -0.05F, -0.05F);
            GL11.glScalef(1.1F, 1.1F, 1.1F);
            draw(crystal);
        } finally {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
        return true;
    }
}
