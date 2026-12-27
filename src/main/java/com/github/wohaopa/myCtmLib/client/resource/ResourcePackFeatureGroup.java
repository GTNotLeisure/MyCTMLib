package com.github.wohaopa.myCtmLib.client.resource;

import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.resource.MyCTMLibMetadataSectionSerializer.MyCTMLibMetadataSection;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorMinecraft;
import com.google.gson.JsonElement;

public class ResourcePackFeatureGroup implements IResourceManagerReloadListener {

    private final String group;
    private final Set<String> keys;
    private volatile Set<String> enabled = Set.of();

    public ResourcePackFeatureGroup(String group, Collection<String> keys) {
        this.group = group;
        this.keys = Set.copyOf(keys);
    }

    public boolean isEnabled(String key) {
        return enabled.contains(key);
    }

    public Set<String> getEnabled() {
        return enabled;
    }

    @Override
    public void onResourceManagerReload(IResourceManager manager) {
        reloadWithFlag(null);
    }

    boolean reloadWithFlag(String flagKey) {
        Boolean flag = null;
        ResourcePackRepository repository = Minecraft.getMinecraft()
            .getResourcePackRepository();
        // The server pack wins over the selected packs, and later selected packs win over earlier ones.
        List<ResourcePackRepository.Entry> entries = repository.getRepositoryEntries();
        Map<String, Boolean> settings = new HashMap<>();
        for (int i = entries.size(); i >= 0; i--) {
            // An explicit false also settles a switch. Missing keys still inherit from lower packs.
            boolean complete = settings.size() == keys.size();
            if (complete && (flagKey == null || flag != null)) break;
            IResourcePack pack = i == entries.size() ? repository.func_148530_e()
                : entries.get(i)
                    .getResourcePack();
            MyCTMLibMetadataSection section = read(pack);
            if (section == null) continue;
            if (flagKey != null && flag == null) flag = section.getBooleanSetting(flagKey);
            if (complete) continue;
            JsonElement switches = section.getJson()
                .get(group);
            if (switches == null) continue;
            if (!switches.isJsonObject()) {
                MyCTMLib.LOG.warn(
                    "{} in resource pack {} must be an object of per-model switches; ignoring it",
                    group,
                    pack.getPackName());
                continue;
            }
            for (Map.Entry<String, JsonElement> entry : switches.getAsJsonObject()
                .entrySet()) {
                String key = entry.getKey();
                JsonElement value = entry.getValue();
                if (!keys.contains(key)) {
                    MyCTMLib.LOG.warn("Unknown {} switch {} in resource pack {}", group, key, pack.getPackName());
                    continue;
                }
                if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive()
                    .isBoolean()) {
                    MyCTMLib.LOG.warn("{}.{} in resource pack {} is not a boolean", group, key, pack.getPackName());
                    continue;
                }
                settings.putIfAbsent(key, value.getAsBoolean());
            }
        }
        settings.values()
            .removeIf(Boolean.FALSE::equals);
        enabled = Set.copyOf(settings.keySet());
        MyCTMLib.LOG.info("Resource-pack feature group {}: {}", group, enabled);
        return Boolean.TRUE.equals(flag);
    }

    private MyCTMLibMetadataSection read(IResourcePack pack) {
        if (pack == null) return null;
        try {
            return (MyCTMLibMetadataSection) pack
                .getPackMetadata(((AccessorMinecraft) Minecraft.getMinecraft()).getMetadataSerializer(), "myctmlib");
        } catch (IOException | RuntimeException exception) {
            MyCTMLib.LOG.warn("Cannot read {} from resource pack {}", group, pack.getPackName(), exception);
            return null;
        }
    }
}
