package com.github.wohaopa.myCtmLib.mixins.early.minecraft;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.resources.FileResourcePack;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.SimpleReloadableResourceManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.ctm.Textures;

@Mixin(value = SimpleReloadableResourceManager.class, remap = true)
public class MixinSimpleReloadableResourceManager {

    @Unique
    private final Map<FileResourcePack, Long> myctmlib$archiveVersions = new WeakHashMap<>();

    @Inject(method = "reloadResources", at = @At("HEAD"))
    private void myctmlib$refreshChangedArchives(List<IResourcePack> packs, CallbackInfo ci) {
        // Vanilla keeps the ZIP directory open across F3+T. Refresh edited packs before domain discovery.
        for (var pack : packs) {
            if (pack.getClass() != FileResourcePack.class) continue;
            var archive = (FileResourcePack) pack;
            var file = ((AccessorAbstractResourcePack) archive).myctmlib$getResourcePackFile();
            long version = file.lastModified() * 31L + file.length();
            Long previous = myctmlib$archiveVersions.put(archive, version);
            if (previous == null || previous == version) continue;
            try {
                archive.close();
            } catch (IOException error) {
                MyCTMLib.LOG.warn("Cannot refresh resource pack {}", archive.getPackName(), error);
            }
        }
    }

    @Inject(method = "clearResources", at = @At("HEAD"))
    private void onClearResources(CallbackInfo ci) {
        Textures.clearTextureRegistrations();
    }
}
