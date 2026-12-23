package com.github.wohaopa.myCtmLib.compat.forestry;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

import net.minecraft.util.IIcon;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.github.wohaopa.myCtmLib.client.model.JsonItemModel;
import com.gtnewhorizon.gtnhlib.client.model.loading.ModelDeserializer.ModelElement;
import com.gtnewhorizon.gtnhlib.client.model.unbaked.JSONModel;
import com.gtnewhorizon.gtnhlib.client.renderer.cel.model.quad.ModelQuad;
import com.gtnewhorizon.gtnhlib.client.renderer.cel.model.quad.ModelQuadView;

public class BeeFlightModel extends JsonItemModel {

    private static final float PI = (float) Math.PI;
    private static final double ANIMATION_SPEED = 0.65;
    private final BakedItem rest;
    private final BakedItem animated;
    private final List<Joint> joints = new ArrayList<>();
    private final BitSet crown = new BitSet();
    private final BitSet glow = new BitSet();
    private final Matrix4f body = new Matrix4f();
    private final Matrix4f transform = new Matrix4f();
    private final Vector3f vertex = new Vector3f();
    private float lastTick = Float.NaN;

    public BeeFlightModel(JSONModel model) {
        super(model);
        rest = bakeItem();
        if (rest.quads().length == 0) throw new IllegalArgumentException("Empty bee model");
        ModelQuad[] quads = new ModelQuad[rest.quads().length];
        for (int i = 0; i < quads.length; i++) quads[i] = new ModelQuad(rest.quads()[i]);
        animated = new BakedItem(rest.model(), quads, rest.shades(), rest.tintIndices());
        int first = 0;
        for (var element : elements) {
            int end = first + element.faces()
                .size();
            if (element.name()
                .startsWith("crown")) crown.set(first, end);
            Joint joint = joint(element, first, end);
            if (joint != null) joints.add(joint);
            first = end;
        }
        for (int index = 0; index < rest.quads().length; index++) {
            IIcon sprite = (IIcon) rest.quads()[index].celeritas$getSprite();
            if (sprite != null && sprite.getIconName()
                .endsWith("_outline")) glow.set(index);
        }
    }

    public boolean isCrown(int quad) {
        return crown.get(quad);
    }

    public boolean isGlow(int quad) {
        return glow.get(quad);
    }

    // Keep the original display transforms, sprite coordinates and species tints for every pose.
    public BakedItem pose(float tick) {
        if (joints.isEmpty() || Float.isNaN(tick)) return rest;
        if (tick == lastTick) return animated;
        double time = tick * ANIMATION_SPEED;
        float hover = (float) Math.cos(time * 0.18);
        float flap = (float) Math.cos(time * Math.toRadians(120.32113)) * PI * 0.15F;
        body.translation(0, (6 + hover * 0.9F) / 16F, 0.5F)
            .rotateX(-0.1F - hover * PI * 0.025F)
            .translate(0, -6F / 16F, -0.5F);
        int start = 0;
        for (Joint joint : joints) {
            move(start, joint.first, body);
            float angle = switch (joint.part) {
                case LEFT_WING -> flap;
                case RIGHT_WING -> -flap;
                case ANTENNA -> -hover * PI * 0.03F;
                case FRONT_LEG -> hover * PI * 0.1F - PI / 8;
                case MIDDLE_LEG -> -PI / 4;
                case BACK_LEG -> hover * PI * 0.05F - PI / 4;
            };
            Vector3f pivot = joint.pivot;
            transform.set(body)
                .translate(pivot);
            if (joint.part == Part.LEFT_WING || joint.part == Part.RIGHT_WING) {
                transform.rotateZ(angle - joint.restAngle);
            } else {
                transform.rotateX(angle - joint.restAngle);
            }
            transform.translate(-pivot.x, -pivot.y, -pivot.z);
            move(joint.first, joint.end, transform);
            start = joint.end;
        }
        move(start, rest.quads().length, body);
        lastTick = tick;
        return animated;
    }

    private void move(int start, int end, Matrix4f matrix) {
        for (int i = start; i < end; i++) {
            ModelQuadView source = rest.quads()[i];
            ModelQuad target = (ModelQuad) animated.quads()[i];
            for (int v = 0; v < 4; v++) {
                vertex.set(source.getX(v), source.getY(v), source.getZ(v))
                    .mulPosition(matrix);
                target.setX(v, vertex.x);
                target.setY(v, vertex.y);
                target.setZ(v, vertex.z);
            }
        }
    }

    private static Joint joint(ModelElement element, int first, int end) {
        Part part = switch (element.name()) {
            case "wing", "wing_outline" -> Part.LEFT_WING;
            case "wing2", "wing_outline2" -> Part.RIGHT_WING;
            case "antennae", "antennae2" -> Part.ANTENNA;
            case "feet", "feet2" -> Part.FRONT_LEG;
            case "feet3", "feet4" -> Part.MIDDLE_LEG;
            case "feet5", "feet6" -> Part.BACK_LEG;
            default -> null;
        };
        if (part == null) return null;
        // Blockbench rotation origins are offset from the anatomical joints. Use the attached edge.
        Vector3f pivot = new Vector3f(element.from()).lerp(element.to(), 0.5F);
        switch (part) {
            case LEFT_WING -> pivot.x = element.to().x;
            case RIGHT_WING -> pivot.x = element.from().x;
            case ANTENNA -> pivot.z = element.to().z;
            default -> pivot.y = element.to().y;
        }
        var rotation = element.rotation();
        if (rotation != null) pivot.mulPosition(rotation.getAffineMatrix());
        return new Joint(part, first, end, pivot, rotation == null ? 0 : rotation.angle());
    }

    private enum Part {
        LEFT_WING,
        RIGHT_WING,
        ANTENNA,
        FRONT_LEG,
        MIDDLE_LEG,
        BACK_LEG
    }

    private record Joint(Part part, int first, int end, Vector3f pivot, float restAngle) {}
}
