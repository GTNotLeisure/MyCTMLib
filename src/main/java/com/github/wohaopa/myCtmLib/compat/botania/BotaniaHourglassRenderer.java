package com.github.wohaopa.myCtmLib.compat.botania;

import static com.github.wohaopa.myCtmLib.client.render.block.JsonBlockModelRenderer.draw;
import static com.github.wohaopa.myCtmLib.compat.botania.BotaniaTileRenderer.drawCentered;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel.BakedBlock;

import vazkii.botania.client.core.handler.ClientTickHandler;
import vazkii.botania.common.block.tile.TileHourglass;

public class BotaniaHourglassRenderer {

    public static boolean render(TileHourglass tile, double x, double y, double z, float partialTicks) {
        var frame = BotaniaModels.get("hovering_hourglass");
        var glass = BotaniaModels.get("hovering_hourglass_glass");
        var sand = BotaniaModels.get("hovering_hourglass_sand");
        if (frame == null || glass == null || sand == null) return false;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glPushMatrix();
        try {
            BotaniaTileRenderer.bindAtlas();
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_NORMALIZE);
            GL11.glColor4f(1, 1, 1, 1);
            GL11.glTranslated(x + 0.5, y + 0.55, z + 0.5);
            if (tile.hasWorldObj()) animate(tile, partialTicks);
            drawCentered(frame);

            int duration = tile.getTotalTime();
            if (duration > 0) {
                float elapsed = Math.min(1, tile.timeFraction + (tile.move ? partialTicks / duration : 0));
                int color = tile.getColor();
                GL11.glColor3ub((byte) (color >> 16), (byte) (color >> 8), (byte) color);
                // Keep the fill level anchored to the floor of each chamber when the frame inverts.
                if (tile.flip) GL11.glRotatef(180, 0, 0, 1);
                drawSand(sand, -5, elapsed);
                drawSand(sand, 1, 1 - elapsed);
                if (tile.flip) GL11.glRotatef(180, 0, 0, 1);
                GL11.glColor4f(1, 1, 1, 1);
            }
            drawCentered(glass);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
        return true;
    }

    private static void animate(TileHourglass tile, float partialTicks) {
        int phase = (tile.xCoord * 31 + tile.yCoord) * 31 + tile.zCoord;
        double time = ClientTickHandler.ticksInGame + partialTicks + Math.floorMod(phase, 360);
        GL11.glTranslated(Math.cos(time * 0.05) * 0.025, Math.sin(time * 0.04) * 0.05, Math.sin(time * 0.05) * 0.025);
        float angle = tile.flip ? 180 : 0;
        if (tile.flipTicks > 0) angle += (tile.flip ? -1 : 1) * (tile.flipTicks - partialTicks) * 45;
        GL11.glRotatef(angle, 0, 0, 1);
    }

    private static void drawSand(BakedBlock sand, int floor, float fraction) {
        if (fraction <= 0) return;
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(-0.5F, floor / 16F, -0.5F);
            GL11.glScalef(1, fraction, 1);
            draw(sand);
        } finally {
            GL11.glPopMatrix();
        }
    }
}
