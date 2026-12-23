package com.github.wohaopa.MyCTMLib.mixins.late.sgCraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import gcewing.sg.renderers.BaseRenderTarget;

/** @deprecated SG Craft renders quad models natively. */
@Deprecated
@Mixin(value = BaseRenderTarget.class, remap = false)
public interface AccessorSGRenderTarget {

    @Invoker("setMode")
    void myctmlib$setFaceSize(int vertices);
}
