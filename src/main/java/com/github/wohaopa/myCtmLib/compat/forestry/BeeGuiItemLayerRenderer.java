package com.github.wohaopa.myCtmLib.compat.forestry;

import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.client.render.item.ItemIconOverlayRenderer;
import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import forestry.api.apiculture.IAlleleBeeSpecies;
import forestry.api.genetics.AlleleManager;

@SideOnly(Side.CLIENT)
public class BeeGuiItemLayerRenderer {

    private static final int[] FILTER_TINTS = { 0xFFFFFF, 0xFFDC16 };

    public static void clearSpecies() {
        BeeVariantTextures.INSTANCE.clearSpecies();
    }

    public static boolean renderSpecies(String allele, int x, int y, float zLevel) {
        if (!BeeJsonModelPackState.INSTANCE.isGuiEnabled() || allele == null || allele.isEmpty()) return false;
        if (!(AlleleManager.alleleRegistry.getAllele(allele) instanceof IAlleleBeeSpecies species)) return false;
        // The filter already knows the species. Reuse the generic drone instead of building a genome per UID.
        var drone = ForestryIntegration.getGuiIconStack("forestry:analyzer/drone");
        return BeeJsonModelItemRenderer.INSTANCE.renderGui(drone, x, y, zLevel, null, 0xFFFFFFFF, species);
    }

    public static boolean render(ItemStack stack, int x, int y, float zLevel) {
        return BeeJsonModelItemRenderer.INSTANCE.renderGui(stack, x, y, zLevel);
    }

    public static boolean renderHint(IIcon icon, int x, int y, float zLevel) {
        String name = icon.getIconName();
        if (name == null) return false;
        String bee = switch (name) {
            case "forestry:triggers/missingQueen", "gendustry:hints/queen", "gendustry:hints/queen_sapling" -> "forestry:analyzer/queen";
            case "forestry:triggers/missingDrone", "gendustry:hints/drone", "gendustry:hints/drone_pollen", "gendustry:hints/drone_sapling" -> "forestry:analyzer/drone";
            default -> null;
        };
        if (bee == null) return false;
        boolean hint = name.startsWith("gendustry:");
        return renderLayers(
            icon,
            bee,
            x,
            y,
            zLevel,
            0xFFFFFFFF,
            hint ? 0xFF8B8B8B : 0xFFFFFFFF,
            hint && name.contains("_"));
    }

    public static boolean renderIcon(IIcon icon, int x, int y, float zLevel, int argb) {
        return icon != null && renderLayers(icon, icon.getIconName(), x, y, zLevel, argb, argb, false);
    }

    private static boolean renderLayers(IIcon icon, String bee, int x, int y, float zLevel, int iconColor, int beeColor,
        boolean split) {
        var settings = BeeJsonModelPackState.INSTANCE;
        if (!settings.isGuiEnabled()) return false;
        ItemStack stack = ForestryIntegration.getGuiIconStack(bee);
        if (stack == null) return false;

        var renderer = BeeJsonModelItemRenderer.INSTANCE;
        boolean front = BeeGuiTexture.isBeeInFront(icon.getIconName());
        if (front) {
            if (!renderer.canRenderOverlay(stack, ItemRenderType.INVENTORY)) return false;
            ItemIconOverlayRenderer.drawGuiIcon(icon, x, y, zLevel, iconColor);
            GL11.glPushAttrib(GL11.GL_TEXTURE_BIT);
        }
        boolean rendered;
        try {
            if (split) {
                // Only the bee occupies the top-left quadrant. The icon always spans the full slot.
                GL11.glPushMatrix();
                GL11.glTranslatef(x, y, zLevel);
                GL11.glScalef(0.5F, 0.5F, 0.5F);
            }
            rendered = renderer
                .renderGui(stack, split ? 0 : x, split ? 0 : y, split ? 0 : zLevel, FILTER_TINTS, beeColor);
        } finally {
            if (split) GL11.glPopMatrix();
            if (front) GL11.glPopAttrib();
        }
        if (rendered && !front) ItemIconOverlayRenderer.drawGuiIcon(icon, x, y, zLevel, iconColor);
        return rendered || front;
    }

    public static boolean render(String iconName, int x, int y, float zLevel) {
        if (!BeeJsonModelPackState.INSTANCE.isGuiEnabled()) return false;
        ItemStack stack = ForestryIntegration.getGuiIconStack(iconName);
        return stack != null
            && BeeJsonModelItemRenderer.INSTANCE.renderGui(stack, x, y, zLevel, FILTER_TINTS, 0xFFFFFFFF);
    }
}
