package com.github.wohaopa.myCtmLib.client.render.block;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;

import com.github.wohaopa.myCtmLib.client.resource.MinecraftModelPackState;

public final class RotatedTorchRenderer {

    private static final double WIDTH = 0.0625D;
    private static final double HALF = 0.5D;
    private static final double HEIGHT = 0.625D;

    private RotatedTorchRenderer() {}

    public static boolean render(IIcon icon, double x, double y, double z, double a, double b) {
        return render(icon, x, y, z, a, b, -1);
    }

    public static boolean render(IIcon icon, double x, double y, double z, double a, double b, int color) {
        if (!MinecraftModelPackState.isTorchModelAdjustmentEnabled()) return false;
        if (icon == null) return false;
        Tessellator tessellator = Tessellator.instance;
        if (color >= 0) tessellator.setColorOpaque_I(color);
        double minU = icon.getMinU();
        double minV = icon.getMinV();
        double maxU = icon.getMaxU();
        double maxV = icon.getMaxV();
        double u7 = icon.getInterpolatedU(7.0D);
        double v6 = icon.getInterpolatedV(6.0D);
        double u9 = icon.getInterpolatedU(9.0D);
        double v8 = icon.getInterpolatedV(8.0D);
        double v13 = icon.getInterpolatedV(13.0D);
        double v15 = icon.getInterpolatedV(15.0D);

        double leanSquared = a * a + b * b;
        if (leanSquared >= 1.0D) leanSquared = 0.999999D;
        double sin = Math.sqrt(leanSquared);
        double cos = Math.sqrt(1.0D - leanSquared);
        double kx = 0.0D;
        double kz = 0.0D;
        if (sin > 0.0D) {
            kx = -b / sin;
            kz = a / sin;
        }
        double pivotX = x + 0.5D + a;
        double pivotY = y + HEIGHT * (1.0D - cos);
        double pivotZ = z + 0.5D + b;

        vertex(tessellator, -WIDTH, HEIGHT, -WIDTH, u7, v6, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, -WIDTH, HEIGHT, WIDTH, u7, v8, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, WIDTH, HEIGHT, WIDTH, u9, v8, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, WIDTH, HEIGHT, -WIDTH, u9, v6, pivotX, pivotY, pivotZ, kx, kz, sin, cos);

        vertex(tessellator, WIDTH, 0.0D, -WIDTH, u9, v13, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, WIDTH, 0.0D, WIDTH, u9, v15, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, -WIDTH, 0.0D, WIDTH, u7, v15, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, -WIDTH, 0.0D, -WIDTH, u7, v13, pivotX, pivotY, pivotZ, kx, kz, sin, cos);

        vertex(tessellator, -WIDTH, 1.0D, -HALF, minU, minV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, -WIDTH, 0.0D, -HALF, minU, maxV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, -WIDTH, 0.0D, HALF, maxU, maxV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, -WIDTH, 1.0D, HALF, maxU, minV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);

        vertex(tessellator, WIDTH, 1.0D, HALF, minU, minV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, WIDTH, 0.0D, HALF, minU, maxV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, WIDTH, 0.0D, -HALF, maxU, maxV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, WIDTH, 1.0D, -HALF, maxU, minV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);

        vertex(tessellator, -HALF, 1.0D, WIDTH, minU, minV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, -HALF, 0.0D, WIDTH, minU, maxV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, HALF, 0.0D, WIDTH, maxU, maxV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, HALF, 1.0D, WIDTH, maxU, minV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);

        vertex(tessellator, HALF, 1.0D, -WIDTH, minU, minV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, HALF, 0.0D, -WIDTH, minU, maxV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, -HALF, 0.0D, -WIDTH, maxU, maxV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        vertex(tessellator, -HALF, 1.0D, -WIDTH, maxU, minV, pivotX, pivotY, pivotZ, kx, kz, sin, cos);
        return true;
    }

    private static void vertex(Tessellator tessellator, double x, double y, double z, double u, double v,
        double pivotX, double pivotY, double pivotZ, double kx, double kz, double sin, double cos) {
        double dot = kx * x + kz * z;
        double rotatedX = x * cos + (-kz * y) * sin + kx * dot * (1.0D - cos);
        double rotatedY = y * cos + (kz * x - kx * z) * sin;
        double rotatedZ = z * cos + (kx * y) * sin + kz * dot * (1.0D - cos);
        tessellator.addVertexWithUV(pivotX + rotatedX, pivotY + rotatedY, pivotZ + rotatedZ, u, v);
    }
}
