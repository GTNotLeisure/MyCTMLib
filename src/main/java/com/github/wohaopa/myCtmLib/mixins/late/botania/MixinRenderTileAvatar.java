package com.github.wohaopa.myCtmLib.mixins.late.botania;

import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.github.wohaopa.myCtmLib.compat.botania.BotaniaModels;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaTileRenderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import vazkii.botania.client.model.ModelAvatar;
import vazkii.botania.client.render.tile.RenderTileAvatar;

@Mixin(RenderTileAvatar.class)
public abstract class MixinRenderTileAvatar {

    @ModifyExpressionValue(
        method = "renderTileEntityAt",
        at = @At(
            value = "INVOKE",
            target = "Lvazkii/botania/api/item/IAvatarWieldable;getOverlayResource("
                + "Lvazkii/botania/api/item/IAvatarTile;Lnet/minecraft/item/ItemStack;)Lnet/minecraft/util/ResourceLocation;",
            remap = false),
        require = 1)
    private ResourceLocation myctmlib$rememberOverlay(ResourceLocation texture,
        @Share("overlay") LocalRef<ResourceLocation> overlay) {
        overlay.set(texture);
        return texture;
    }

    @WrapOperation(
        method = "renderTileEntityAt",
        at = @At(value = "INVOKE", target = "Lvazkii/botania/client/model/ModelAvatar;render()V", remap = false),
        require = 2)
    private void myctmlib$renderAvatar(ModelAvatar model, Operation<Void> original,
        @Share("overlay") LocalRef<ResourceLocation> overlay) {
        var body = BotaniaModels.get("livingwood_avatar");
        var part = overlay.get() == null ? body : BotaniaModels.avatarOverlay(overlay.get());
        if (body == null || part == null) {
            original.call(model);
        } else {
            BotaniaTileRenderer.renderModelBase(part, 0);
        }
    }
}
