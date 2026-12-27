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

    public static void clearSpecies() {
        BeeVariantTextures.INSTANCE.clearSpecies();
    }

    public static boolean renderSpecies(String allele, int x, int y, float zLevel) {
        if (!BeeJsonModelPackState.INSTANCE.isGuiEnabled() || allele == null || allele.isEmpty()) return false;
        if (!(AlleleManager.alleleRegistry.getAllele(allele) instanceof IAlleleBeeSpecies species)) return false;
        // The filter already knows the species. Reuse the generic drone instead of building a genome per UID.
        var drone = ForestryIntegration.getGuiIconStack("forestry:analyzer/drone");
        return BeeGuiTexture.getLayout("forestry:analyzer/drone")
            .draw(drone, x, y, zLevel, 16, 16, 0xFFFFFFFF, species);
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
        return renderLayers(icon, bee, x, y, zLevel, 0xFFFFFFFF);
    }

    public static boolean renderIcon(IIcon icon, int x, int y, float zLevel, int argb) {
        return icon != null && renderLayers(icon, icon.getIconName(), x, y, zLevel, argb);
    }

    private static boolean renderLayers(IIcon icon, String bee, int x, int y, float zLevel, int iconColor) {
        var settings = BeeJsonModelPackState.INSTANCE;
        if (!settings.isGuiEnabled()) return false;
        ItemStack stack = ForestryIntegration.getGuiIconStack(bee);
        if (stack == null) return false;

        var renderer = BeeJsonModelItemRenderer.INSTANCE;
        var layout = BeeGuiTexture.getLayout(icon.getIconName());
        boolean front = layout.isInFront();
        if (front) {
            if (!renderer.canRenderOverlay(stack, ItemRenderType.INVENTORY)) return false;
            ItemIconOverlayRenderer.drawGuiIcon(icon, x, y, zLevel, iconColor);
            GL11.glPushAttrib(GL11.GL_TEXTURE_BIT);
        }
        boolean rendered;
        try {
            rendered = layout.draw(stack, x, y, zLevel, 16, 16, iconColor, null);
        } finally {
            if (front) GL11.glPopAttrib();
        }
        if (rendered && !front) ItemIconOverlayRenderer.drawGuiIcon(icon, x, y, zLevel, iconColor);
        return rendered || front;
    }

    public static boolean render(String iconName, int x, int y, float zLevel) {
        if (!BeeJsonModelPackState.INSTANCE.isGuiEnabled()) return false;
        ItemStack stack = ForestryIntegration.getGuiIconStack(iconName);
        return stack != null && BeeGuiTexture.getLayout(iconName)
            .draw(stack, x, y, zLevel, 16, 16, 0xFFFFFFFF, null);
    }
}
