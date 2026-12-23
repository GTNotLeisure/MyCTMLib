package com.github.wohaopa.myCtmLib.compat.forestry;

import java.io.IOException;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javax.imageio.ImageIO;

import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;

@SideOnly(Side.CLIENT)
public enum BeeGuiTexture {

    DRONE_SLOT("gregtech:textures/gui/overlay_slot/bee_drone.png", "forestry:analyzer/drone"),
    QUEEN_SLOT("gregtech:textures/gui/overlay_slot/bee_queen.png", "forestry:analyzer/queen"),
    BEE_LIST("kubatech:textures/gui/overlay_button/bee_list.png", 6F / 16F, 9.5F / 16F, 10F / 16F),
    BEES_TAB("vendingmachine:textures/gui/icons/bees.png", 5F / 20F, 9.5F / 16F, 10F / 16F);

    private static final int DEFAULT_SLOT_COLOR = 0xC7C7C7;
    private static final float SLOT_BRIGHTNESS = 0.7F;
    private static final Map<ResourceLocation, BeeGuiTexture> TEXTURES = new HashMap<>();
    private static final FloatBuffer THEME = BufferUtils.createFloatBuffer(16);

    static {
        for (var texture : values()) TEXTURES.put(texture.location, texture);
    }

    private final ResourceLocation location;
    private final String icon;
    private final float centerX;
    private final float centerY;
    private final float size;
    private final boolean slot;
    private final int[] tints;
    private int lightColor = DEFAULT_SLOT_COLOR;
    private int darkColor = DEFAULT_SLOT_COLOR;
    private boolean darkUi;

    private BeeGuiTexture(String path, String icon) {
        this.location = new ResourceLocation(path);
        this.icon = icon;
        this.centerX = this.centerY = 0.5F;
        this.size = 16F / 18F;
        this.slot = true;
        this.tints = new int[] { 0xFFFFFF, 0xFFFFFF };
    }

    private BeeGuiTexture(String path, float centerX, float centerY, float size) {
        this.location = new ResourceLocation(path);
        this.icon = "forestry:analyzer/drone";
        this.centerX = centerX;
        this.centerY = centerY;
        this.size = size;
        this.slot = false;
        this.tints = new int[] { 0x19D0EC, 0xFFDC16 };
    }

    public static void reload(IResourceManager resources) {
        if (!BeeJsonModelPackState.INSTANCE.isGuiEnabled()) return;
        for (var texture : values()) {
            if (!texture.slot) continue;
            int detectedColor = texture.readSlotColor(resources);
            texture.darkUi = luminance(detectedColor) < 128;
            String key = texture.name()
                .toLowerCase(Locale.ROOT);
            texture.lightColor = colorSetting(key, false, detectedColor);
            texture.darkColor = colorSetting(key, true, multiply(texture.lightColor, 0.7F));
        }
    }

    private static int colorSetting(String key, boolean dark, int fallback) {
        Integer color = BeeJsonModelPackState.getBeeGuiColor(key, dark);
        if (color == null && key.endsWith("_slot")) {
            color = BeeJsonModelPackState.getBeeGuiColor(key.substring(0, key.length() - 5), dark);
        }
        return color == null ? fallback : color;
    }

    private int readSlotColor(IResourceManager resources) {
        try (var stream = resources.getResource(location)
            .getInputStream()) {
            var image = ImageIO.read(stream);
            if (image == null) return DEFAULT_SLOT_COLOR;
            // Prefer the body over small details such as the queen's crown.
            var weights = new Int2IntOpenHashMap();
            int best = 0;
            int color = DEFAULT_SLOT_COLOR;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int pixel = image.getRGB(x, y);
                    int alpha = pixel >>> 24;
                    if (alpha == 0) continue;
                    int rgb = pixel & 0xFFFFFF;
                    int weight = weights.addTo(rgb, alpha) + alpha;
                    if (weight > best) {
                        color = rgb;
                        best = weight;
                    }
                }
            }
            return color;
        } catch (IOException ignored) {
            return DEFAULT_SLOT_COLOR;
        }
    }

    public static boolean render(ResourceLocation location, float x, float y, float width, float height) {
        var texture = TEXTURES.get(location);
        if (texture == null || !BeeJsonModelPackState.INSTANCE.isGuiEnabled()) return false;
        var stack = ForestryIntegration.getGuiIconStack(texture.icon);
        if (stack == null) return false;
        float scale = Math.min(width, height) * texture.size / 16F;
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x + width * texture.centerX, y + height * texture.centerY, 0);
            GL11.glScalef(scale, scale, scale);
            return BeeJsonModelItemRenderer.INSTANCE.renderGui(stack, -8, -8, 0, texture.tints, texture.themeColor());
        } finally {
            GL11.glPopMatrix();
        }
    }

    private int themeColor() {
        GL11.glGetFloat(GL11.GL_CURRENT_COLOR, THEME);
        int color = slot ? (darkUi ? darkColor : lightColor) : 0xFFFFFF;
        float brightness = slot ? SLOT_BRIGHTNESS : 1F;
        int red = Math.round(((color >> 16) & 255) * brightness * THEME.get(0));
        int green = Math.round(((color >> 8) & 255) * brightness * THEME.get(1));
        int blue = Math.round((color & 255) * brightness * THEME.get(2));
        int alpha = Math.round(255 * THEME.get(3));
        return alpha << 24 | red << 16 | green << 8 | blue;
    }

    private static int multiply(int color, float factor) {
        int red = Math.round(((color >> 16) & 255) * factor);
        int green = Math.round(((color >> 8) & 255) * factor);
        int blue = Math.round((color & 255) * factor);
        return red << 16 | green << 8 | blue;
    }

    private static int luminance(int color) {
        return Math.round(((color >> 16 & 255) * 0.2126F) + ((color >> 8 & 255) * 0.7152F) + ((color & 255) * 0.0722F));
    }
}
