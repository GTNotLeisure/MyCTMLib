package com.github.wohaopa.myCtmLib.client.resource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraftforge.client.event.TextureStitchEvent;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.resource.MyCTMLibMetadataSectionSerializer.MyCTMLibMetadataSection;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorMinecraft;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorTextureMap;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class MinecraftModelPackState {

    public static final MinecraftModelPackState INSTANCE = new MinecraftModelPackState();
    public static final ResourcePackFeatureGroup FEATURE = new ResourcePackFeatureGroup(
        "enableMinecraftJsonModels",
        Set.of("redstone_torch", "repeater", "comparator"));
    private static volatile boolean torchModelAdjustment;

    private MinecraftModelPackState() {}

    public static boolean isTorchModelAdjustmentEnabled() {
        return torchModelAdjustment;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforeStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        if (((AccessorTextureMap) event.map).myctmlib$isSkippingFirstLoad()) return;
        FEATURE.onResourceManagerReload(
            Minecraft.getMinecraft()
                .getResourceManager());
        torchModelAdjustment = isTorchModelAdjustmentSettingEnabled();
    }

    private static boolean isTorchModelAdjustmentSettingEnabled() {
        ResourcePackRepository repository = Minecraft.getMinecraft()
            .getResourcePackRepository();
        List<IResourcePack> packs = new ArrayList<>();
        packs.add(repository.func_148530_e());
        List<ResourcePackRepository.Entry> entries = repository.getRepositoryEntries();
        for (int index = entries.size() - 1; index >= 0; index--) {
            packs.add(
                entries.get(index)
                    .getResourcePack());
        }
        for (IResourcePack pack : packs) {
            if (pack == null) continue;
            try {
                MyCTMLibMetadataSection metadata = (MyCTMLibMetadataSection) pack.getPackMetadata(
                    ((AccessorMinecraft) Minecraft.getMinecraft()).getMetadataSerializer(),
                    "myctmlib");
                if (metadata == null) continue;
                Boolean value = metadata.getBooleanSetting("enableTorchModelAdjustment");
                if (value != null) return value;
            } catch (IOException | RuntimeException exception) {
                MyCTMLib.LOG.warn(
                    "Cannot read enableTorchModelAdjustment from resource pack {}",
                    pack.getPackName(),
                    exception);
            }
        }
        return false;
    }
}
