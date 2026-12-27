package com.github.wohaopa.myCtmLib.compat.avaritia;

import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.client.render.item.ItemIconOverlayRenderer;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeVariantTextures.Effect;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fox.spiteful.avaritia.Config;
import fox.spiteful.avaritia.items.LudicrousItems;
import fox.spiteful.avaritia.render.IHaloRenderItem;

@SideOnly(Side.CLIENT)
public class AvaritiaBeeEffect implements Effect, IHaloRenderItem {

    private final IIcon halo;

    public static Effect create(boolean infinity) {
        return infinity ? new InfinityEffect() : new AvaritiaBeeEffect();
    }

    private AvaritiaBeeEffect() {
        // Use the animated item atlas sprite supplied by Avaritia's corresponding ingot.
        var ingot = new ItemStack(LudicrousItems.resource, 1, 4);
        halo = ((IHaloRenderItem) ingot.getItem()).getHaloTexture(ingot);
    }

    @Override
    public boolean drawHalo(ItemStack stack) {
        return halo != null;
    }

    @Override
    public IIcon getHaloTexture(ItemStack stack) {
        return halo;
    }

    @Override
    public int getHaloSize(ItemStack stack) {
        return 5;
    }

    @Override
    public boolean drawPulseEffect(ItemStack stack) {
        return false;
    }

    @Override
    public int getHaloColour(ItemStack stack) {
        return 0x889EBBFF;
    }

    // FancyHaloRenderer draws the item itself, so use its ingot settings with the posed bee instead.
    private static final class InfinityEffect implements Effect {

        private final ItemStack ingot = new ItemStack(LudicrousItems.resource, 1, 6);
        private final IHaloRenderItem settings = (IHaloRenderItem) ingot.getItem();

        @Override
        public void drawHaloAt(ItemStack stack, int x, int y, float z, float scale) {
            if (!settings.drawHalo(ingot)) return;
            drawHaloIcon(
                settings.getHaloTexture(ingot),
                settings.getHaloColour(ingot),
                settings.getHaloSize(ingot),
                x,
                y,
                z,
                scale);
        }

        @Override
        public float pulseScale() {
            if (!Config.flashyAnimations || !settings.drawPulseEffect(ingot)) return 0F;
            return (float) (0.95 + ThreadLocalRandom.current()
                .nextGaussian() * 0.15);
        }
    }

    @Override
    public void drawHaloAt(ItemStack stack, int x, int y, float z, float scale) {
        if (drawHalo(stack)) drawHaloIcon(halo, getHaloColour(stack), getHaloSize(stack), x, y, z, scale);
    }

    private static void drawHaloIcon(IIcon icon, int color, int spread, int x, int y, float z, float scale) {
        float size = scale * (1F + spread / 8F);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x + 8, y + 8, z);
            GL11.glScalef(size, size, 1);
            ItemIconOverlayRenderer.drawGuiIcon(icon, -8, -8, 0, color);
        } finally {
            GL11.glPopMatrix();
        }
    }
}
