package com.github.wohaopa.myCtmLib.client.resource;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.resource.MyCTMLibMetadataSectionSerializer.MyCTMLibMetadataSection;
import com.github.wohaopa.myCtmLib.config.ModConfig;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorMinecraft;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import lombok.Getter;

@SideOnly(Side.CLIENT)
public class BeeJsonModelPackState implements IResourceManagerReloadListener {

    public static final BeeJsonModelPackState INSTANCE = new BeeJsonModelPackState();

    @Getter
    private volatile boolean enabled;
    private volatile Map<String, Integer> beeGuiColors = Map.of();

    public static Integer getBeeGuiColor(String texture, boolean dark) {
        String theme = dark ? "dark" : "light";
        String key = theme + "." + texture.toLowerCase(Locale.ROOT);
        return INSTANCE.beeGuiColors.get(key);
    }

    @Override
    public void onResourceManagerReload(IResourceManager resourceManager) {
        IResourcePack pack = findHighestPriorityPackWithSetting();
        if (!ModConfig.debug) return;
        if (pack != null) {
            MyCTMLib.LOG.info(
                "JSON bee item models {} by highest-priority resource pack declaring the setting '{}'.",
                enabled ? "enabled" : "disabled",
                pack.getPackName());
        } else {
            MyCTMLib.LOG.info("JSON bee item models disabled: no active resource pack.");
        }
    }

    private IResourcePack findHighestPriorityPackWithSetting() {
        beeGuiColors = Map.of();
        ResourcePackRepository repository = Minecraft.getMinecraft()
            .getResourcePackRepository();
        IResourcePack serverPack = repository.func_148530_e();
        if (serverPack != null && applySetting(serverPack)) {
            return serverPack;
        }
        // Minecraft loads selected packs in this order; the final pack overrides earlier ones.
        List<ResourcePackRepository.Entry> entries = repository.getRepositoryEntries();
        for (int index = entries.size() - 1; index >= 0; index--) {
            IResourcePack pack = entries.get(index)
                .getResourcePack();
            if (applySetting(pack)) {
                return pack;
            }
        }
        enabled = false;
        beeGuiColors = Map.of();
        return null;
    }

    private boolean applySetting(IResourcePack pack) {
        try {
            MyCTMLibMetadataSection metadata = (MyCTMLibMetadataSection) pack
                .getPackMetadata(((AccessorMinecraft) Minecraft.getMinecraft()).getMetadataSerializer(), "myctmlib");
            if (metadata == null) {
                return false;
            }
            Boolean setting = metadata.getBeeJsonModelsEnabledSetting();
            JsonObject colors = metadata.getObjectSetting("beeGuiColors");
            if (setting == null) {
                if (colors != null) readBeeGuiColors(colors);
                return false;
            }
            enabled = setting;
            if (colors != null) readBeeGuiColors(colors);
            return true;
        } catch (IOException | RuntimeException exception) {
            if (ModConfig.debug) {
                MyCTMLib.LOG.warn(
                    "Cannot read JSON bee model settings from resource pack '{}'.",
                    pack.getPackName(),
                    exception);
            }
            return false;
        }
    }

    private void readBeeGuiColors(JsonObject colors) {
        if (colors == null) {
            beeGuiColors = Map.of();
            return;
        }
        Map<String, Integer> parsed = new HashMap<>();
        for (var theme : new String[] { "light", "dark" }) {
            JsonElement values = colors.get(theme);
            if (values == null) values = colors.get(theme + "_ui");
            if (values == null || !values.isJsonObject()) continue;
            for (var entry : values.getAsJsonObject()
                .entrySet()) {
                Integer color = parseColor(entry.getValue());
                if (color != null) parsed.put(
                    theme + "."
                        + entry.getKey()
                            .toLowerCase(Locale.ROOT),
                    color);
            }
        }
        beeGuiColors = Map.copyOf(parsed);
    }

    private static Integer parseColor(JsonElement element) {
        try {
            if (element.isJsonPrimitive() && element.getAsJsonPrimitive()
                .isNumber()) return element.getAsInt() & 0xFFFFFF;
            if (!element.isJsonPrimitive()) return null;
            String value = element.getAsString()
                .trim()
                .replace("#", "");
            if (value.startsWith("0x") || value.startsWith("0X")) value = value.substring(2);
            return Integer.parseUnsignedInt(value, 16) & 0xFFFFFF;
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
