package com.github.wohaopa.myCtmLib.compat.forestry;

import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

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
        boolean split = hint && name.contains("_");
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x, y, zLevel);
            if (split) GL11.glScalef(0.5F, 0.5F, 0.5F);
            if (!render(bee, 0, 0, 0, hint ? 0xFF8B8B8B : 0xFFFFFFFF)) return false;
        } finally {
            GL11.glPopMatrix();
        }
        ItemIconOverlayRenderer.drawGuiIcon(icon, x, y, zLevel, 0xFFFFFFFF);
        return true;
    }

    public static boolean renderIcon(IIcon icon, int x, int y, float zLevel, int argb) {
        if (icon == null || !render(icon.getIconName(), x, y, zLevel, argb)) return false;
        ItemIconOverlayRenderer.drawGuiIcon(icon, x, y, zLevel, argb);
        return true;
    }

    public static boolean render(String iconName, int x, int y, float zLevel) {
        return render(iconName, x, y, zLevel, 0xFFFFFFFF);
    }

    private static boolean render(String iconName, int x, int y, float zLevel, int argb) {
        if (!BeeJsonModelPackState.INSTANCE.isGuiEnabled()) {
            return false;
        }
        ItemStack stack = ForestryIntegration.getGuiIconStack(iconName);
        return stack != null && BeeJsonModelItemRenderer.INSTANCE.renderGui(stack, x, y, zLevel, FILTER_TINTS, argb);
    }
}
