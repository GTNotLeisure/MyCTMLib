package com.github.wohaopa.myCtmLib.compat.kubaTech;

import java.util.Set;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.render.item.JsonItemModelRenderer;
import com.github.wohaopa.myCtmLib.client.resource.ResourcePackFeatureGroup;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeFlightModel;
import com.gtnewhorizon.gtnhlib.client.model.loading.ModelRegistry;
import com.gtnewhorizon.gtnhlib.client.model.loading.ResourceLoc.ModelLoc;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class MegaApiaryBeeRenderer implements IResourceManagerReloadListener {

    public static final MegaApiaryBeeRenderer INSTANCE = new MegaApiaryBeeRenderer();

    private static final String FEATURE = "mega_industrial_apiary";
    private static final ModelLoc DRONE = new ModelLoc(MyCTMLib.MODID, "item/bees/drone");
    private static final int[] TINTS = { 0xFFFFFF, 0xFFDC16 };
    private static final double TAU = 2 * Math.PI;
    private static final int CYCLE_TICKS = 1800;

    private final ResourcePackFeatureGroup settings = new ResourcePackFeatureGroup(
        "enableKubaTechJsonModels",
        Set.of(FEATURE));
    private final JsonItemModelRenderer renderer = new JsonItemModelRenderer();
    private BeeFlightModel model;
    private boolean failed;

    @Override
    public void onResourceManagerReload(IResourceManager manager) {
        settings.onResourceManagerReload(manager);
        model = null;
        failed = false;
    }

    public boolean render(EntityFX particle, double originY, float partialTicks) {
        if (!settings.isEnabled(FEATURE) || failed) return false;
        if (model == null) {
            var json = ModelRegistry.getJSONModel(DRONE);
            if (json == null) return false;
            try {
                model = new BeeFlightModel(json);
            } catch (RuntimeException exception) {
                failed = true;
                MyCTMLib.LOG.warn("Cannot bake the mega apiary bee model, keeping the KubaTech particle", exception);
                return false;
            }
        }

        // KubaTech replaces its particle every 100 ticks. World time keeps the swarm in flight across replacements.
        long time = particle.worldObj.getTotalWorldTime();
        double cycle = (time % CYCLE_TICKS + partialTicks) * TAU / CYCLE_TICKS;
        double phase = (particle.posX * 0.37 + particle.posZ * 0.53) % TAU;
        float age = time % 65536 + partialTicks;
        float lightX = OpenGlHelper.lastBrightnessX;
        float lightY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_TEXTURE_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(
                particle.posX + 0.5 - RenderManager.renderPosX,
                originY - 0.6 - RenderManager.renderPosY,
                particle.posZ + 0.5 - RenderManager.renderPosZ);
            for (int i = 0; i < 4; i++) {
                drawBee(particle, cycle, phase + i * TAU / 4, age + i * 1.3F, originY - 0.6);
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
        }
        return true;
    }

    private void drawBee(EntityFX particle, double cycle, double phase, float age, double centerY) {
        double pace = cycle * 7 + phase;
        double turn = cycle * 5 + phase + 0.22 * Math.sin(pace);
        double drift = cycle * 13 + phase * 3;
        double lift = cycle * 11 + phase;
        double radius = 3.65 + 0.65 * Math.sin(drift);
        double height = 0.6 * Math.sin(lift) + 0.25 * Math.sin(drift);
        // The model faces negative Z. Orient it along the tangent of the varying-radius orbit.
        double radialSpeed = 0.65 * 13 * Math.cos(drift);
        double forwardSpeed = radius * (5 + 0.22 * 7 * Math.cos(pace));
        double verticalSpeed = 0.6 * 11 * Math.cos(lift) + 0.25 * 13 * Math.cos(drift);
        double yaw = Math.PI - turn + Math.atan2(radialSpeed, forwardSpeed);
        double pitch = Math.atan2(verticalSpeed, Math.hypot(forwardSpeed, radialSpeed));
        double x = radius * Math.cos(turn);
        double z = radius * Math.sin(turn);
        int light = particle.worldObj.getLightBrightnessForSkyBlocks(
            (int) Math.floor(particle.posX + 0.5 + x),
            (int) Math.floor(centerY + height),
            (int) Math.floor(particle.posZ + 0.5 + z),
            0);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 65535, light >>> 16);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(x, height, z);
            GL11.glRotatef((float) Math.toDegrees(yaw), 0, 1, 0);
            GL11.glRotatef((float) Math.toDegrees(pitch), 1, 0, 0);
            GL11.glRotatef((float) (8 + 5 * Math.sin(drift)), 0, 0, 1);
            GL11.glScalef(1.35F, 1.35F, 1.35F);
            renderer.renderCentered(model.pose(age), TINTS);
        } finally {
            GL11.glPopMatrix();
        }
    }
}
