package com.github.wohaopa.myCtmLib.compat.forestry;

import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.resources.IResourceManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.client.render.item.ItemIconOverlayRenderer;
import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import lombok.Getter;

@SideOnly(Side.CLIENT)
public enum BeeGuiTexture {

    DRONE_SLOT("gregtech:textures/gui/overlay_slot/bee_drone.png", "forestry:analyzer/drone"),
    QUEEN_SLOT("gregtech:textures/gui/overlay_slot/bee_queen.png", "forestry:analyzer/queen"),
    BEE_LIST("kubatech:textures/gui/overlay_button/bee_list.png", "forestry:analyzer/drone"),
    BEES_TAB("vendingmachine:textures/gui/icons/bees.png", "forestry:analyzer/drone"),
    BEE_INFUSION("magicbees:textures/items/beeInfusion.png", "forestry:analyzer/queen"),
    BEEALYZER("forestry:textures/gui/beealyzer2.png", null),
    IMPRINTER("forestry:textures/gui/imprinter.png", null),
    FIELD_KIT("binniecore:textures/gui/breeding.png", null);

    private static final Map<ResourceLocation, BeeGuiTexture> TEXTURES = new HashMap<>();
    private static final Map<String, BeeGuiLayout> ICONS = new HashMap<>();
    private static final FloatBuffer THEME = BufferUtils.createFloatBuffer(16);

    static {
        // Atlas cells have their own draw calls. Never replace the complete analyzer or field kit sheet.
        for (var texture : values()) {
            if (texture.icon != null) TEXTURES.put(texture.location, texture);
        }
    }

    @Getter
    private final ResourceLocation location;
    private final String icon;
    private BeeGuiLayout layout = BeeGuiLayout.DEFAULT;

    private BeeGuiTexture(String path, String icon) {
        this.location = new ResourceLocation(path);
        this.icon = icon;
    }

    public static void reload(IResourceManager resources) {
        ICONS.clear();
        boolean enabled = BeeJsonModelPackState.INSTANCE.isGuiEnabled();
        for (var texture : values()) {
            texture.layout = enabled ? BeeGuiLayout.load(resources, texture.location) : BeeGuiLayout.DEFAULT;
        }
        if (!enabled) return;
        // Item atlas sprites use short names at draw time. Resolve the matching PNG only on reload.
        for (String type : new String[] { "bee", "drone", "item", "princess", "pure_breed", "queen" }) {
            loadIcon(resources, "forestry", "analyzer/" + type);
            loadIcon(resources, "buildcraftcompat", "propolisPipe/" + type);
        }
        for (String path : new String[] { "errors/noDrone", "errors/noQueen", "errors/noSpecimen",
            "triggers/missingDrone", "triggers/missingQueen" }) {
            loadIcon(resources, "forestry", path);
        }
        for (String hint : new String[] { "drone", "drone_pollen", "drone_sapling", "queen", "queen_sapling" }) {
            loadIcon(resources, "gendustry", "hints/" + hint);
        }
        loadIcon(resources, "opencomputers", "UpgradeBeekeeper");
    }

    public static BeeGuiLayout getLayout(String icon) {
        return ICONS.getOrDefault(icon, BeeGuiLayout.DEFAULT);
    }

    public static boolean isBeeInFront(String icon) {
        return getLayout(icon).isInFront();
    }

    private static void loadIcon(IResourceManager resources, String domain, String path) {
        var file = new ResourceLocation(domain, "textures/items/" + path + ".png");
        var layout = BeeGuiLayout.load(resources, file);
        if (layout != BeeGuiLayout.DEFAULT) ICONS.put(domain + ":" + path, layout);
    }

    public boolean renderRegion(ItemStack stack, float x, float y, float width, float height) {
        return stack != null && layout.draw(stack, x, y, 0, width, height, 0xFFFFFFFF, null);
    }

    public static boolean render(ResourceLocation location, float x, float y, float width, float height) {
        var texture = TEXTURES.get(location);
        if (texture == null || !BeeJsonModelPackState.INSTANCE.isGuiEnabled()) return false;
        var stack = ForestryIntegration.getGuiIconStack(texture.icon);
        return stack != null && texture.drawBee(stack, x, y, width, height);
    }

    public static boolean renderWithIcon(ResourceLocation location, float x, float y, float width, float height,
        float u0, float v0, float u1, float v1) {
        var texture = TEXTURES.get(location);
        if (texture == null || !BeeJsonModelPackState.INSTANCE.isGuiEnabled()) return false;
        var stack = ForestryIntegration.getGuiIconStack(texture.icon);
        if (stack == null) return false;
        if (texture.layout.isInFront()) {
            if (!BeeJsonModelItemRenderer.INSTANCE.canRenderOverlay(stack, ItemRenderType.INVENTORY)) return false;
            texture.drawIcon(x, y, width, height, u0, v0, u1, v1);
            GL11.glPushAttrib(GL11.GL_TEXTURE_BIT);
            try {
                texture.drawBee(stack, x, y, width, height);
            } finally {
                GL11.glPopAttrib();
            }
        } else {
            if (!texture.drawBee(stack, x, y, width, height)) return false;
            texture.drawIcon(x, y, width, height, u0, v0, u1, v1);
        }
        return true;
    }

    private boolean drawBee(ItemStack stack, float x, float y, float width, float height) {
        GL11.glGetFloat(GL11.GL_CURRENT_COLOR, THEME);
        int theme = Math.round(255 * THEME.get(3)) << 24 | Math.round(255 * THEME.get(0)) << 16
            | Math.round(255 * THEME.get(1)) << 8
            | Math.round(255 * THEME.get(2));
        return layout.draw(stack, x, y, 0, width, height, theme, null);
    }

    private void drawIcon(float x, float y, float width, float height, float u0, float v0, float u1, float v1) {
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x, y, 0);
            GL11.glScalef(width / 16F, height / 16F, 1);
            ItemIconOverlayRenderer.drawGuiTexture(location, u0, v0, u1, v1);
        } finally {
            GL11.glPopMatrix();
        }
    }
}
