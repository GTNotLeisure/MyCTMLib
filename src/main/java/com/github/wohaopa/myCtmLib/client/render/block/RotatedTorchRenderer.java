package com.github.wohaopa.myCtmLib.client.render.block;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;

import com.github.wohaopa.myCtmLib.client.resource.MinecraftModelPackState;

public final class RotatedTorchRenderer {

    private RotatedTorchRenderer() {}

    private static boolean shouldRender(double leanX, double leanZ) {
        return (leanX != 0 || leanZ != 0) && MinecraftModelPackState.isTorchModelAdjustmentEnabled();
    }

    public static boolean render(RenderBlocks renderer, Block block, int metadata, double x, double y, double z,
        double leanX, double leanZ) {
        if (!shouldRender(leanX, leanZ)) return false;
        IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture
            : renderer.getBlockIconFromSideAndMetadata(block, 0, metadata);
        if (icon == null) return false;
        draw(Tessellator.instance, icon, x, y, z, leanX, leanZ);
        return true;
    }

    public static boolean render(IIcon icon, double x, double y, double z, double leanX, double leanZ) {
        return render(icon, x, y, z, leanX, leanZ, -1);
    }

    public static boolean render(IIcon icon, double x, double y, double z, double leanX, double leanZ, int color) {
        if (icon == null || !shouldRender(leanX, leanZ)) return false;
        Tessellator tessellator = Tessellator.instance;
        if (color >= 0) tessellator.setColorOpaque_I(color);
        draw(tessellator, icon, x, y, z, leanX, leanZ);
        return true;
    }

    private static void draw(Tessellator tessellator, IIcon icon, double x, double y, double z, double leanX,
        double leanZ) {
        double minU = icon.getMinU();
        double minV = icon.getMinV();
        double maxU = icon.getMaxU();
        double maxV = icon.getMaxV();
        double u7 = icon.getInterpolatedU(7);
        double v6 = icon.getInterpolatedV(6);
        double u9 = icon.getInterpolatedU(9);
        double v8 = icon.getInterpolatedV(8);
        double v13 = icon.getInterpolatedV(13);
        double v15 = icon.getInterpolatedV(15);

        Geometry geometry = Geometry.forLean(leanX, leanZ);
        x = x + 0.5D + leanX;
        y += geometry.lift;
        z = z + 0.5D + leanZ;
        geometry.quad(tessellator, 0, x, y, z, u7, v6, u9, v8);
        geometry.quad(tessellator, 1, x, y, z, u9, v13, u7, v15);
        geometry.quad(tessellator, 2, x, y, z, minU, minV, maxU, maxV);
        geometry.quad(tessellator, 3, x, y, z, minU, minV, maxU, maxV);
        geometry.quad(tessellator, 4, x, y, z, minU, minV, maxU, maxV);
        geometry.quad(tessellator, 5, x, y, z, minU, minV, maxU, maxV);
    }

    // Only positions are cached. Atlas UVs and candle tints belong to the current render pass.
    private static final class Geometry {

        private static final double W = 1D / 16;
        private static final double H = 10D / 16;
        private static final int QUAD_SIZE = 4 * 3;
        // Four XYZ triples per face, in tessellator order.
        private static final double[] VERTICES = { -W, H, -W, -W, H, W, W, H, W, W, H, -W, // Top
            W, 0, -W, W, 0, W, -W, 0, W, -W, 0, -W, // Bottom
            -W, 1, -0.5, -W, 0, -0.5, -W, 0, 0.5, -W, 1, 0.5, // West
            W, 1, 0.5, W, 0, 0.5, W, 0, -0.5, W, 1, -0.5, // East
            -0.5, 1, W, -0.5, 0, W, 0.5, 0, W, 0.5, 1, W, // South
            0.5, 1, -W, 0.5, 0, -W, -0.5, 0, -W, -0.5, 1, -W // North
        };

        // Vanilla, Forestry and Galacticraft pass the same float widened to double.
        private static final double LEAN = 0.4F;
        private static final Geometry WEST = new Geometry().rotate(-LEAN, 0);
        private static final Geometry EAST = new Geometry().rotate(LEAN, 0);
        private static final Geometry NORTH = new Geometry().rotate(0, -LEAN);
        private static final Geometry SOUTH = new Geometry().rotate(0, LEAN);
        private static final ThreadLocal<Geometry> CUSTOM = ThreadLocal.withInitial(Geometry::new);

        private final double[] xyz = new double[VERTICES.length];
        private double lastLeanX;
        private double lastLeanZ;
        private double lift;

        private static Geometry forLean(double x, double z) {
            if (z == 0 && Math.abs(x) == LEAN) return x < 0 ? WEST : EAST;
            if (x == 0 && Math.abs(z) == LEAN) return z < 0 ? NORTH : SOUTH;
            // Reuse the last custom tilt per chunk worker without accumulating arbitrary angles.
            Geometry custom = CUSTOM.get();
            if (custom.lastLeanX != x || custom.lastLeanZ != z) custom.rotate(x, z);
            return custom;
        }

        private Geometry rotate(double leanX, double leanZ) {
            double squared = leanX * leanX + leanZ * leanZ;
            if (squared >= 1D) squared = 0.999999D;
            double sin = Math.sqrt(squared);
            double cos = Math.sqrt(1D - squared);
            double kx = sin > 0 ? -leanZ / sin : 0;
            double kz = sin > 0 ? leanX / sin : 0;
            lift = H * (1D - cos);
            lastLeanX = leanX;
            lastLeanZ = leanZ;
            for (int i = 0; i < VERTICES.length; i += 3) {
                double x = VERTICES[i];
                double y = VERTICES[i + 1];
                double z = VERTICES[i + 2];
                double dot = kx * x + kz * z;
                xyz[i] = x * cos - kz * y * sin + kx * dot * (1D - cos);
                xyz[i + 1] = y * cos + (kz * x - kx * z) * sin;
                xyz[i + 2] = z * cos + kx * y * sin + kz * dot * (1D - cos);
            }
            return this;
        }

        private void quad(Tessellator t, int face, double x, double y, double z, double u0, double v0, double u1,
            double v1) {
            int i = face * QUAD_SIZE;
            t.addVertexWithUV(x + xyz[i], y + xyz[i + 1], z + xyz[i + 2], u0, v0);
            t.addVertexWithUV(x + xyz[i + 3], y + xyz[i + 4], z + xyz[i + 5], u0, v1);
            t.addVertexWithUV(x + xyz[i + 6], y + xyz[i + 7], z + xyz[i + 8], u1, v1);
            t.addVertexWithUV(x + xyz[i + 9], y + xyz[i + 10], z + xyz[i + 11], u1, v0);
        }
    }
}
