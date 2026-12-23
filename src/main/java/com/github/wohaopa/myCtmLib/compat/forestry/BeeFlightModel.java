package com.github.wohaopa.myCtmLib.compat.forestry;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.IIcon;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.model.JsonItemModel;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeVariantTextures.Effect;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeVariantTextures.Skin;
import com.github.wohaopa.myCtmLib.core.Mods;
import com.gtnewhorizon.gtnhlib.client.model.loading.ModelDeserializer.ModelElement;
import com.gtnewhorizon.gtnhlib.client.model.unbaked.JSONModel;
import com.gtnewhorizon.gtnhlib.client.renderer.cel.model.quad.ModelQuad;
import com.gtnewhorizon.gtnhlib.client.renderer.cel.model.quad.ModelQuadView;
import com.gtnewhorizons.angelica.utils.AnimationsRenderUtils;

import cpw.mods.fml.common.Optional;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;

public class BeeFlightModel extends JsonItemModel {

    private static final float PI = (float) Math.PI;
    private static final double ANIMATION_SPEED = 0.65;
    private static final Appearance DEFAULT = new Appearance(null, null, null);
    private final List<Layer> layers = new ArrayList<>(5);
    private final Map<Skin, Appearance> appearances = new IdentityHashMap<>(2);
    private Appearance current = DEFAULT;
    private int faceIndex;
    private final List<IIcon> animatedSprites = new ArrayList<>();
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
        int first = 0;
        for (var element : elements) {
            int end = first + element.faces()
                .size();
            if (element.name()
                .startsWith("crown")) crown.set(first, end);
            if ("body_outline".equals(element.name())) glow.set(first, end);
            Joint joint = joint(element, first, end);
            if (joint != null) joints.add(joint);
            first = end;
        }
        rest = bakeItem();
        for (var layer : layers) {
            layer.faces.trim();
            layer.uv.trim();
        }
        if (rest.quads().length == 0) throw new IllegalArgumentException("Empty bee model");
        ModelQuad[] quads = new ModelQuad[rest.quads().length];
        for (int index = 0; index < quads.length; index++) {
            quads[index] = new ModelQuad(rest.quads()[index]);
            IIcon sprite = (IIcon) rest.quads()[index].celeritas$getSprite();
            if (sprite instanceof TextureAtlasSprite atlas && atlas.hasAnimationMetadata()
                && !animatedSprites.contains(sprite)) animatedSprites.add(sprite);
            if (sprite != null && sprite.getIconName()
                .endsWith("_outline")) glow.set(index);
        }
        animated = new BakedItem(
            rest.model(),
            quads,
            rest.shades()
                .clone(),
            rest.tintIndices());
    }

    @Override
    protected void bakeItemSprite(ModelQuad quad, String texture) {
        if (rest != null) {
            super.bakeItemSprite(quad, texture);
            return;
        }
        // At this point glow contains only the outer shell. Stripe faces are added after baking.
        boolean rim = glow.get(faceIndex);
        boolean crownFace = crown.get(faceIndex);
        Layer layer = null;
        for (var candidate : layers) {
            if (candidate.rim == rim && candidate.crown == crownFace && candidate.texture.equals(texture)) {
                layer = candidate;
                break;
            }
        }
        if (layer == null) {
            layer = new Layer(texture, rim, crownFace, new IntArrayList(), new FloatArrayList());
            layers.add(layer);
        }
        layer.faces.add(faceIndex++);
        // Preserve the original UVs so HD replacements get the correct texel inset.
        for (int v = 0; v < 4; v++) {
            layer.uv.add(rim ? (v < 2 ? 0F : 16F) : quad.getTexU(v));
            layer.uv.add(rim ? (v == 0 || v == 3 ? 0F : 16F) : quad.getTexV(v));
        }
        super.bakeItemSprite(quad, texture);
    }

    private Appearance bakeAppearance(Skin skin) {
        Surface[] surfaces = null;
        String bodyTexture = null;
        try {
            for (int i = 0; i < layers.size(); i++) {
                Layer layer = layers.get(i);
                String texture = skin.texture(layer.texture, layer.rim, layer.crown);
                if (texture == null) continue;
                if (surfaces == null) surfaces = new Surface[layers.size()];
                surfaces[i] = bakeSurface(layer, texture);
                if (texture.endsWith("_body")) bodyTexture = texture;
            }
        } catch (RuntimeException error) {
            MyCTMLib.LOG.warn("Cannot apply bee textures, keeping the original model", error);
            return DEFAULT;
        }
        return surfaces == null ? DEFAULT
            : new Appearance(surfaces, skin.createTints(), skin.createEffect(bodyTexture));
    }

    // Only the atlas coordinates of replaced faces vary. Geometry and joints belong to the bee type.
    private Surface bakeSurface(Layer layer, String texture) {
        ModelQuad scratch = new ModelQuad();
        float[] uv = layer.uv.toFloatArray();
        for (int offset = 0; offset < uv.length; offset += 8) {
            for (int v = 0; v < 4; v++) {
                scratch.setTexU(v, uv[offset + v * 2]);
                scratch.setTexV(v, uv[offset + v * 2 + 1]);
            }
            super.bakeItemSprite(scratch, texture);
            for (int v = 0; v < 4; v++) {
                uv[offset + v * 2] = scratch.getTexU(v);
                uv[offset + v * 2 + 1] = scratch.getTexV(v);
            }
        }
        return new Surface((IIcon) scratch.celeritas$getSprite(), uv);
    }

    private void select(Skin skin) {
        Appearance next = DEFAULT;
        if (skin != null) {
            next = appearances.get(skin);
            if (next == null) {
                next = bakeAppearance(skin);
                appearances.put(skin, next);
            }
        }
        if (current == next) return;
        animatedSprites.clear();
        for (int i = 0; i < layers.size(); i++) {
            Layer layer = layers.get(i);
            Surface surface = next.surface(i);
            IIcon sprite = surface == null ? (IIcon) rest.quads()[layer.faces.getInt(0)].celeritas$getSprite()
                : surface.sprite;
            if (sprite instanceof TextureAtlasSprite atlas && atlas.hasAnimationMetadata()
                && !animatedSprites.contains(sprite)) animatedSprites.add(sprite);
            if (surface == current.surface(i)) continue;
            for (int j = 0; j < layer.faces.size(); j++) {
                int index = layer.faces.getInt(j);
                ModelQuadView original = rest.quads()[index];
                ModelQuad target = (ModelQuad) animated.quads()[index];
                target.setSprite(sprite);
                int tint = original.getColorIndex();
                target.setColorIndex(surface != null && (tint == 0 || tint == 1) ? tint + 2 : tint);
                float shade = rest.shades()[index];
                animated.shades()[index] = surface == null ? shade : 0.55F + 0.45F * shade;
                for (int v = 0; v < 4; v++) {
                    int offset = j * 8 + v * 2;
                    target.setTexU(v, surface == null ? original.getTexU(v) : surface.uv[offset]);
                    target.setTexV(v, surface == null ? original.getTexV(v) : surface.uv[offset + 1]);
                }
            }
        }
        current = next;
    }

    public int[] tints(int[] defaults) {
        if (current == DEFAULT) return defaults;
        int[] tints = current.tints;
        for (int i = 0; i < 2; i++) tints[i] = i < defaults.length ? defaults[i] : 0xFFFFFF;
        return tints;
    }

    public boolean hasOverrides() {
        return current != DEFAULT;
    }

    public Effect effect() {
        return current.effect;
    }

    private record Layer(String texture, boolean rim, boolean crown, IntArrayList faces, FloatArrayList uv) {}

    private record Surface(IIcon sprite, float[] uv) {}

    private record Appearance(Surface[] surfaces, int[] tints, Effect effect) {

        private Surface surface(int index) {
            return surfaces == null ? null : surfaces[index];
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
        return pose(tick, null);
    }

    public BakedItem pose(float tick, Skin skin) {
        select(skin);
        // Cached UVs bypass Angelica's automatic animation visibility tracking.
        if (!animatedSprites.isEmpty() && Mods.Angelica.isModLoaded()) markSpritesVisible();
        if (joints.isEmpty()) return animated;
        if (Float.isNaN(tick)) return rest;
        if (tick == lastTick) return animated;
        double time = tick * ANIMATION_SPEED;
        float hover = (float) Math.cos(time * 0.18);
        float flap = (float) Math.cos(time * Math.toRadians(120.32113)) * PI * 0.15F;
        body.translation(0, (6 + hover * 0.9F) / 16F, 0.5F)
            .rotateX(-0.1F - hover * PI * 0.025F)
            .translate(0, -6F / 16F, -0.5F);
        int start = 0;
        for (int i = 0; i < joints.size(); i++) {
            Joint joint = joints.get(i);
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

    @Optional.Method(modid = "angelica")
    private void markSpritesVisible() {
        for (int i = 0; i < animatedSprites.size(); i++)
            AnimationsRenderUtils.markBlockTextureForUpdate(animatedSprites.get(i));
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
