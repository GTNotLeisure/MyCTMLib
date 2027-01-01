package com.github.wohaopa.myCtmLib.mixins.late.aspectrecipeindex;

import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;
import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiTexture;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

@Pseudo
@Mixin(targets = "com.gtnewhorizons.aspectrecipeindex.nei.ResearchInfo", remap = false)
public abstract class MixinResearchInfo {

    @Shadow
    @Final
    private ResourceLocation icon;

    @ModifyArg(
        method = "onDraw(II)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glScaled(DDD)V", ordinal = 0),
        index = 2,
        require = 0)
    private double myctmlib$beeDepth(double depth) {
        return BeeGuiTexture.BEE_INFUSION.getLocation()
            .equals(icon) && BeeJsonModelPackState.INSTANCE.isGuiEnabled() ? 1D : depth;
    }

    @WrapWithCondition(
        method = "onDraw(II)V",
        at = @At(value = "INVOKE", target = "Lthaumcraft/client/lib/UtilsFX;drawTexturedQuadFull(IID)V"),
        require = 0)
    private boolean myctmlib$drawResearchIcon(int x, int y, double z) {
        return !BeeGuiTexture.BEE_INFUSION.getLocation()
            .equals(icon) || !BeeGuiTexture.renderWithIcon(icon, x, y, 16, 16, 0, 0, 1, 1);
    }
}
