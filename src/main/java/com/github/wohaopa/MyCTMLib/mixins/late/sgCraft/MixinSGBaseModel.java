package com.github.wohaopa.MyCTMLib.mixins.late.sgCraft;

import java.util.Arrays;

import net.minecraft.util.ResourceLocation;

import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import gcewing.sg.BaseModel;
import gcewing.sg.interfaces.IRenderTarget;
import gcewing.sg.interfaces.ITexture;
import gcewing.sg.utils.Face;
import gcewing.sg.utils.Trans3;

/** @deprecated SG Craft renders quad models natively. */
@Deprecated
@Mixin(value = BaseModel.class, remap = false)
public abstract class MixinSGBaseModel {

    @Shadow
    public Face[] faces;

    @Unique
    private static final ResourceLocation myctmlib$stargateBase = new ResourceLocation(
        "sgcraft",
        "models/block/sg_base_block.smeg");

    @Unique
    private static final int[] myctmlib$perimeter = { 0, 3, 1, 2 };

    @Unique
    private boolean myctmlib$useQuads;

    @Inject(method = "fromResource", at = @At("RETURN"))
    private static void myctmlib$identifyBase(ResourceLocation location, CallbackInfoReturnable<BaseModel> cir) {
        if (!myctmlib$stargateBase.equals(location)) return;
        BaseModel model = cir.getReturnValue();
        int[] first = { 0, 1, 2 };
        int[] second = { 1, 0, 3 };
        for (Face face : model.faces) {
            if (face.vertices.length != 4 || face.triangles.length != 2
                || !Arrays.equals(face.triangles[0], first)
                || !Arrays.equals(face.triangles[1], second)) return;
        }
        ((MixinSGBaseModel) (Object) model).myctmlib$useQuads = true;
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void myctmlib$renderBase(Trans3 transform, IRenderTarget target, ITexture[] textures, CallbackInfo ci) {
        if (!myctmlib$useQuads || !(target instanceof AccessorSGRenderTarget quads)) return;

        Vector3d position = new Vector3d();
        Vector3d normal = new Vector3d();
        for (Face face : faces) {
            ITexture texture = textures[Math.min(face.texture, textures.length - 1)];
            if (texture == null) continue;
            target.setTexture(texture);
            // Keep the original winding and diagonal, with four distinct UV corners for the shader.
            quads.myctmlib$setFaceSize(4);
            for (int corner : myctmlib$perimeter) {
                double[] v = face.vertices[corner];
                transform.p(v[0], v[1], v[2], position);
                transform.v(v[3], v[4], v[5], normal);
                target.setNormal(normal);
                target.addVertex(position, v[6], v[7]);
            }
            target.endFace();
        }
        ci.cancel();
    }
}
