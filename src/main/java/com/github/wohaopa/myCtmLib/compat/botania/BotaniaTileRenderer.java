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

    public static void bindAtlas() {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
    }

    public static void drawCentered(BakedBlock model) {
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        draw(model);
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }

    public static boolean renderIndex(float lift, boolean inventory) {
        var ring = BotaniaModels.get("corporea_index");
        var cube = BotaniaModels.get("corporea_index_cube");
        if (ring == null || cube == null) return false;
        float angle = (ClientTickHandler.ticksInGame + ClientTickHandler.partialTicks) * 2 % 360;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glPushMatrix();
        try {
            bindAtlas();
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glColor4f(1, 1, 1, 1);
            // Undo the legacy Ender Crystal scale and center the inventory pose.
            float scale = inventory ? 1.3F / (0.6F * 1.4F) : 1 / 0.6F;
            if (inventory) GL11.glTranslatef(-0.2F / 0.84F, 0.3F / 0.84F, -0.2F / 0.84F);
            GL11.glScalef(scale, scale, scale);
            if (!inventory) GL11.glTranslatef(0, 0.5F + lift / 2, 0);
            GL11.glRotatef(angle, 0, 1, 0);
            GL11.glRotatef(60, 1, 0, 1);
            GL11.glScalef(1, -1, -1);
            drawCentered(ring);
            for (int layer = 0; layer < 2; layer++) {
                GL11.glScalef(0.875F, 0.875F, 0.875F);
                GL11.glRotatef(60, 1, 0, -1);
                GL11.glRotatef(-angle, 0, 1, 0);
                drawCentered(layer == 0 ? ring : cube);
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
        return true;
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
        float ticks = ClientTickHandler.ticksInGame + (world ? partialTicks : ClientTickHandler.partialTicks);
        float time = world ? ticks + Math.floorMod(phase, 360) : 0;
        float wave = (float) Math.sin(time / 20F);
        float alpha = MultiblockRenderHandler.rendering ? 0.6F : 1F;
        float lightX = OpenGlHelper.lastBrightnessX;
        float lightY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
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
            drawPulsingCrystal(crystal, ticks, alpha);
        } finally {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
        return true;
    }

    private static void drawPulsingCrystal(BakedBlock crystal, float ticks, float alpha) {
        // The shader uses separate cycles for intensity and opacity, even in the inventory.
        float brightness = (float) Math.sin(ticks / 20F) * 0.5F + 0.15F;
        float opacity = Math.min(1, (float) Math.sin(ticks / 30F) * 0.5F + 0.75F) * alpha;
        float base = 1 + Math.min(0, brightness);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.01F);
        GL11.glColor4f(base, base, base, opacity);
        draw(crystal);
        if (brightness <= 0) return;

        // Approximate the squared texture contribution without sampling adjacent atlas sprites.
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDepthMask(false);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE);
        float gain = (float) Math.sqrt(brightness * opacity * 1.152F);
        GL11.glColor4f(gain, gain, gain, 1);
        draw(crystal);
    }
}
