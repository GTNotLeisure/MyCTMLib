package com.github.wohaopa.myCtmLib.mixins.early.angelica;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import net.coderbot.iris.texture.pbr.loader.AtlasPBRLoader.PBRTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.data.AnimationFrame;
import net.minecraft.client.resources.data.AnimationMetadataSection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.client.texture.CtmSheetSprite;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorTextureAtlasSprite;

@Mixin(TextureAtlasSprite.class)
public abstract class MixinCtmPbrFrames {

    @Inject(method = "loadSprite", at = @At("HEAD"), cancellable = true)
    private void myctmlib$loadRectangularFrames(BufferedImage[] images, AnimationMetadataSection animation,
        boolean anisotropic, CallbackInfo ci) {
        if (!((Object) this instanceof PBRTextureAtlasSprite material)
            || !(material.getBaseSprite() instanceof CtmSheetSprite sheet)) return;
        int width = sheet.getIconWidth();
        int height = sheet.getIconHeight();
        if (width == height) return;
        // Vanilla splits animations into squares. Keep Angelica's channel-specific mip pixels at each level.
        int count = images[0].getHeight() / height;
        List<int[][]> frames = new ArrayList<>(count);
        for (int frame = 0; frame < count; frame++) {
            int[][] levels = new int[images.length][];
            for (int level = 0; level < levels.length; level++) {
                int w = Math.max(1, width >> level);
                int h = Math.max(1, height >> level);
                levels[level] = images[level].getRGB(0, frame * h, w, h, null, 0, w);
            }
            frames.add(levels);
        }
        if (animation.getFrameCount() == 0) {
            List<AnimationFrame> sequence = new ArrayList<>(count);
            for (int i = 0; i < count; i++) sequence.add(new AnimationFrame(i, -1));
            animation = new AnimationMetadataSection(sequence, width, height, animation.getFrameTime());
        }
        material.setIconWidth(width);
        material.setIconHeight(height);
        material.setFramesTextureData(frames);
        ((AccessorTextureAtlasSprite) this).setAnimationMetadata(animation);
        ci.cancel();
    }
}
