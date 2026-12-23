package com.github.wohaopa.myCtmLib.compat.forestry;

import java.io.IOException;

import net.minecraft.client.resources.IResourceManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.client.resource.MyCTMLibMetadataSectionSerializer.MyCTMLibMetadataSection;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import forestry.api.apiculture.IAlleleBeeSpecies;

@SideOnly(Side.CLIENT)
public class BeeGuiLayout {

    public static final BeeGuiLayout DEFAULT = new BeeGuiLayout(new MyCTMLibMetadataSection(new JsonObject()));

    private final float centerX;
    private final float centerY;
    private final float size;
    private final boolean inFront;
    private final int[] tints;
    private final int color;

    private BeeGuiLayout(MyCTMLibMetadataSection metadata) {
        JsonObject json = metadata.getJson();
        // Convert source texels to fractions once, including atlas cells and non-square icons.
        float[] region = tuple(json.get("beeRegion"), 4);
        if (region == null || region[2] <= 0 || region[3] <= 0) region = new float[] { 0, 0, 16, 16 };
        float[] center = tuple(json.get("beeCenter"), 2);
        float x = center == null ? 0.5F : (center[0] - region[0]) / region[2];
        float y = center == null ? 0.5F : (center[1] - region[1]) / region[3];
        centerX = Float.isFinite(x) ? x : 0.5F;
        centerY = Float.isFinite(y) ? y : 0.5F;
        float edge = Math.min(region[2], region[3]);
        float ratio = positive(json.get("beeSize"), edge) / edge * positive(json.get("beeScale"), 1F);
        size = Float.isFinite(ratio) && ratio > 0 ? ratio : 1F;
        inFront = Boolean.TRUE.equals(metadata.getBooleanSetting("beeInFront"));

        Integer outline = MyCTMLibMetadataSection.parseColor(json.get("beeOutlineColor"));
        Integer body = MyCTMLibMetadataSection.parseColor(json.get("beeBodyColor"));
        tints = outline == null && body == null ? null
            : new int[] { outline == null ? 0xFFFFFF : outline, body == null ? 0xFFFFFF : body };
        Integer tint = MyCTMLibMetadataSection.parseColor(json.get("beeColor"));
        int rgb = tint == null ? 0xFFFFFF : tint;
        float brightness = number(json.get("beeBrightness"));
        if (!Float.isFinite(brightness) || brightness < 0) brightness = 1F;
        color = channel(rgb >> 16, brightness) << 16 | channel(rgb >> 8, brightness) << 8 | channel(rgb, brightness);
    }

    public static BeeGuiLayout load(IResourceManager resources, ResourceLocation location) {
        if (!resources.getResourceDomains()
            .contains(location.getResourceDomain())) return DEFAULT;
        try {
            var resource = resources.getResource(location);
            try (var stream = resource.getInputStream()) {
                if (resource.getMetadata("myctmlib") instanceof MyCTMLibMetadataSection metadata)
                    return new BeeGuiLayout(metadata);
            }
        } catch (IOException | RuntimeException ignored) {
            // Missing optional textures and malformed sidecars use the centered layout.
        }
        return DEFAULT;
    }

    private static float number(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()
            || !element.getAsJsonPrimitive()
                .isNumber())
            return Float.NaN;
        return element.getAsFloat();
    }

    private static float positive(JsonElement element, float fallback) {
        float value = number(element);
        return Float.isFinite(value) && value > 0 ? value : fallback;
    }

    private static float[] tuple(JsonElement element, int length) {
        if (element == null || !element.isJsonArray()) return null;
        var array = element.getAsJsonArray();
        if (array.size() != length) return null;
        float[] result = new float[length];
        for (int i = 0; i < length; i++) {
            result[i] = number(array.get(i));
            if (!Float.isFinite(result[i])) return null;
        }
        return result;
    }

    private static int channel(int rgb, float factor) {
        return Math.min(255, Math.round((rgb & 255) * factor));
    }

    private int modulate(int argb) {
        if (color == 0xFFFFFF) return argb;
        return (argb & 0xFF000000) | channel(color >> 16, (argb >> 16 & 255) / 255F) << 16
            | channel(color >> 8, (argb >> 8 & 255) / 255F) << 8
            | channel(color, (argb & 255) / 255F);
    }

    public boolean isInFront() {
        return inFront;
    }

    public boolean draw(ItemStack stack, float x, float y, float z, float width, float height, int argb,
        IAlleleBeeSpecies species) {
        float scale = Math.min(width, height) * size / 16F;
        var renderer = BeeJsonModelItemRenderer.INSTANCE;
        // A species filter borrows the drone placement but retains the selected species' colors.
        int[] colors = species == null ? tints : null;
        int tint = species == null ? modulate(argb) : argb;
        if (width == 16 && height == 16 && centerX == 0.5F && centerY == 0.5F && x == (int) x && y == (int) y)
            return renderer.renderGui(stack, (int) x, (int) y, z, colors, tint, species, scale);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x + width * centerX, y + height * centerY, z);
            return renderer.renderGui(stack, -8, -8, 0, colors, tint, species, scale);
        } finally {
            GL11.glPopMatrix();
        }
    }
}
