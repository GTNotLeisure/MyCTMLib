package com.github.wohaopa.MyCTMLib.mixins.early.angelica;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

import net.coderbot.iris.texture.pbr.PBRType;
import net.coderbot.iris.texture.pbr.loader.AtlasPBRLoader;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.util.ResourceLocation;

import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.github.wohaopa.MyCTMLib.client.texture.CtmSheetSprite;
import com.gtnewhorizon.gtnhlib.client.model.loading.TexHelper.BaseCheckedTex;
import com.gtnewhorizons.angelica.compat.mojang.NativeImage;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

@Mixin(value = AtlasPBRLoader.class, remap = false)
public abstract class MixinAtlasPBRLoader {

    @WrapOperation(
        method = "createPBRSprite",
        at = @At(
            value = "INVOKE",
            target = "Lnet/coderbot/iris/texture/pbr/PBRType;appendToFileLocation(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraft/util/ResourceLocation;"),
        require = 1)
    private ResourceLocation myctmlib$resolveSheet(PBRType type, ResourceLocation location,
        Operation<ResourceLocation> original, @Local(argsOnly = true) TextureAtlasSprite sprite) {
        if (sprite instanceof CtmSheetSprite sheet) {
            location = sheet.getSheetLocation();
        } else if (sprite instanceof BaseCheckedTex explicit && !explicit.nhlib$hasBase()) {
            ResourceLocation name = new ResourceLocation(sprite.getIconName());
            location = new ResourceLocation(name.getResourceDomain(), "textures/" + name.getResourcePath() + ".png");
        }
        return original.call(type, location);
    }

    @ModifyExpressionValue(
        method = "createPBRSprite",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gtnewhorizons/angelica/compat/mojang/NativeImage;read(Ljava/io/InputStream;)Lcom/gtnewhorizons/angelica/compat/mojang/NativeImage;"),
        require = 1)
    private NativeImage myctmlib$layoutMaterial(NativeImage image, @Local(argsOnly = true) TextureAtlasSprite sprite) {
        if (!(sprite instanceof CtmSheetSprite sheet)) return image;
        int sourceHeight = sheet.getSourceFrameHeight(image.getWidth());
        int frames = Math.max(1, image.getHeight() / sourceHeight);
        int width = sheet.getIconWidth();
        int height = sheet.getIconHeight();
        NativeImage result = new NativeImage(width, Math.multiplyExact(height, frames), false);
        for (int frame = 0; frame < frames; frame++) {
            BufferedImage padded = sheet.layoutFrame(image, frame);
            int[] pixels = ((DataBufferInt) padded.getRaster()
                .getDataBuffer()).getData();
            result.setRGB(0, frame * height, width, height, pixels, 0, width);
        }
        return result;
    }

    @WrapOperation(
        method = "createPBRSprite",
        at = @At(
            value = "INVOKE",
            target = "Lnet/coderbot/iris/texture/pbr/loader/AtlasPBRLoader;getFrameSize(IILnet/minecraft/client/resources/data/AnimationMetadataSection;)Lorg/apache/commons/lang3/tuple/Pair;"),
        require = 1)
    private Pair<Integer, Integer> myctmlib$frameSize(AtlasPBRLoader loader, int width, int height,
        AnimationMetadataSection metadata, Operation<Pair<Integer, Integer>> original,
        @Local(argsOnly = true) TextureAtlasSprite sprite) {
        if (sprite instanceof CtmSheetSprite) return Pair.of(sprite.getIconWidth(), sprite.getIconHeight());
        return original.call(loader, width, height, metadata);
    }
}
