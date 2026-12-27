package com.github.wohaopa.myCtmLib.mixins.early.angelica;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.SimpleReloadableResourceManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.compat.angelica.CtmPackPriority;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorMinecraft;

@Mixin(SimpleReloadableResourceManager.class)
public abstract class MixinCtmResourceReload {

    @Inject(method = "reloadResources", at = @At("HEAD"))
    private void myctmlib$capturePackOrder(List<IResourcePack> packs, CallbackInfo ci) {
        Minecraft client = Minecraft.getMinecraft();
        if ((Object) this == client.getResourceManager()) {
            CtmPackPriority.reload(packs, ((AccessorMinecraft) client).myctmlib$getDefaultResourcePacks());
        }
    }
}
