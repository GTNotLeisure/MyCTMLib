package com.github.wohaopa.MyCTMLib.compat.projectred;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.IIcon;

import com.github.wohaopa.MyCTMLib.MyCTMLib;
import com.github.wohaopa.MyCTMLib.client.model.JsonBlockModel.Geometry;
import com.gtnewhorizon.gtnhlib.client.renderer.cel.model.quad.ModelQuadView;

import codechicken.lib.render.CCModel;
import codechicken.lib.render.CCRenderState.IVertexOperation;
import codechicken.lib.render.Vertex5;
import codechicken.lib.vec.Vector3;
import mrtjp.projectred.integration.FlippedRSTorchModel;
import mrtjp.projectred.integration.OnOffModel;
import mrtjp.projectred.integration.TRedstoneTorchModel;

public class ProjectRedTorchModelRenderer {

    private static final Map<TorchKey, CCModel[]> MODELS = new ConcurrentHashMap<>();
    private static volatile Geometry geometry;

    private ProjectRedTorchModelRenderer() {}

    public static void initialize(Geometry litGeometry) {
        MODELS.clear();
        geometry = litGeometry;
    }

    public static void reset() {
        geometry = null;
        MODELS.clear();
    }

    public static boolean render(Object subject, Object operations) {
        Geometry current = geometry;
        if (current == null || !(operations instanceof IVertexOperation[]pipeline)
            || !(subject instanceof TRedstoneTorchModel torch)
            || !(subject instanceof OnOffModel state)
            || !state.on()) return false;
        try {
            Vector3 light = torch.getLightPos();
            boolean flipped = subject instanceof FlippedRSTorchModel;
            int height = flipped ? 5 : (int) Math.round(light.y * 16.0D) + 2;
            TorchKey key = new TorchKey(current, light.x, light.z, height, flipped);
            CCModel[] models = MODELS.computeIfAbsent(key, ProjectRedTorchModelRenderer::buildModel);
            if (models == null) return false;
            for (CCModel model : models) {
                if (model != null) model.render(pipeline);
            }
            return true;
        } catch (RuntimeException exception) {
            MyCTMLib.LOG.error("Cannot render the ProjectRed lit torch JSON model", exception);
            return false;
        }
    }

    private static CCModel[] buildModel(TorchKey key) {
        ModelQuadView[] quads = key.geometry.quads();
        if (quads.length == 0) return null;
        boolean flipped = key.flipped;
        double dx = key.x - 0.5D;
        double dz = key.z - 0.5D;
        double cutY = Math.max(0, 11 - key.heightPixels) / 16.0D;
        double minY = flipped ? cutY : 0.0D;
        List<Vertex> body = new ArrayList<>();
        List<Vertex> glow = new ArrayList<>();
        for (ModelQuadView quad : quads) {
            IIcon sprite = (IIcon) quad.celeritas$getSprite();
            if (sprite == null || sprite.getMaxU() == sprite.getMinU() || sprite.getMaxV() == sprite.getMinV()) {
                return null;
            }
            Vertex[] input = new Vertex[4];
            for (int vertex = 0; vertex < 4; vertex++) {
                double x = quad.getX(vertex) + dx;
                double y = quad.getY(vertex);
                double z = quad.getZ(vertex) + dz;
                if (flipped) {
                    x = 1.0D - x;
                    y = 1.0D - y - 6.0D / 16.0D;
                } else {
                    y -= cutY;
                }
                double u = (quad.getTexU(vertex) - sprite.getMinU()) / (sprite.getMaxU() - sprite.getMinU());
                double v = (quad.getTexV(vertex) - sprite.getMinV()) / (sprite.getMaxV() - sprite.getMinV());
                input[vertex] = new Vertex(x, y, z, u, v);
            }
            appendPolygon(quad.hasDirectionalShading() ? body : glow, clip(input, minY));
        }
        if (body.isEmpty() && glow.isEmpty()) return null;
        return new CCModel[] { createModel(body, false), createModel(glow, true) };
    }

    private static CCModel createModel(List<Vertex> vertices, boolean flatNormals) {
        if (vertices.isEmpty()) return null;
        CCModel model = CCModel.quadModel(vertices.size());
        for (int index = 0; index < vertices.size(); index++) {
            Vertex vertex = vertices.get(index);
            model.verts[index] = new Vertex5(vertex.x, vertex.y, vertex.z, vertex.u, vertex.v);
        }
        model.computeNormals();
        if (flatNormals) {
            for (Vector3 normal : model.normals()) {
                normal.set(0.0D, 1.0D, 0.0D);
            }
        }
        return model;
    }

    private static List<Vertex> clip(Vertex[] input, double minY) {
        List<Vertex> output = new ArrayList<>(5);
        for (int index = 0; index < input.length; index++) {
            Vertex current = input[index];
            Vertex next = input[(index + 1) % input.length];
            boolean currentInside = current.y >= minY;
            boolean nextInside = next.y >= minY;
            if (currentInside) output.add(current);
            if (currentInside != nextInside) {
                double t = (minY - current.y) / (next.y - current.y);
                output.add(
                    new Vertex(
                        current.x + (next.x - current.x) * t,
                        minY,
                        current.z + (next.z - current.z) * t,
                        current.u + (next.u - current.u) * t,
                        current.v + (next.v - current.v) * t));
            }
        }
        return output;
    }

    private static void appendPolygon(List<Vertex> output, List<Vertex> polygon) {
        if (polygon.size() == 3) {
            output.add(polygon.get(0));
            output.add(polygon.get(1));
            output.add(polygon.get(2));
            output.add(polygon.get(2));
        } else if (polygon.size() == 4) {
            output.addAll(polygon);
        } else if (polygon.size() == 5) {
            output.add(polygon.get(0));
            output.add(polygon.get(1));
            output.add(polygon.get(2));
            output.add(polygon.get(3));
            output.add(polygon.get(0));
            output.add(polygon.get(3));
            output.add(polygon.get(4));
            output.add(polygon.get(4));
        }
    }

    private record Vertex(double x, double y, double z, double u, double v) {}

    private record TorchKey(Geometry geometry, double x, double z, int heightPixels, boolean flipped) {}
}
