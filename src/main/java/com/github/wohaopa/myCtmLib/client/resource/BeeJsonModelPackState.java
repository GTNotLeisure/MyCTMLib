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
    @Getter
    private volatile boolean guiEnabled;
    private volatile Map<String, Integer> beeGuiColors = Map.of();
    private volatile Map<String, Integer> variantColors = Map.of();
    private volatile Map<String, Boolean> variantSwitches = Map.of();

    public boolean isVariantEnabled(String key, boolean fallback) {
        return variantSwitches.getOrDefault(key, fallback);
    }

    public int getVariantColor(String variant, String layer) {
        return variantColors.getOrDefault(variant + "." + layer, 0xFFFFFF);
    }

    public static Integer getBeeGuiColor(String texture, boolean dark) {
        String theme = dark ? "dark" : "light";
        String key = theme + "." + texture.toLowerCase(Locale.ROOT);
        return INSTANCE.beeGuiColors.get(key);
    }

    @Override
    public void onResourceManagerReload(IResourceManager resourceManager) {
        ResourcePackRepository repository = Minecraft.getMinecraft()
            .getResourcePackRepository();
        List<ResourcePackRepository.Entry> entries = repository.getRepositoryEntries();
        Boolean items = null;
        Boolean gui = null;
        Map<String, Integer> colors = new HashMap<>();
        Map<String, Integer> variants = new HashMap<>();
        Map<String, Boolean> switches = new HashMap<>();
        // Resolve each switch and color independently, starting with the server pack.
        for (int index = entries.size(); index >= 0; index--) {
            IResourcePack pack = index == entries.size() ? repository.func_148530_e()
                : entries.get(index)
                    .getResourcePack();
            if (pack == null) continue;
            var metadata = readMetadata(pack);
            if (metadata == null) continue;
            if (items == null) items = metadata.getBeeJsonModelsEnabledSetting();
            if (gui == null) gui = metadata.getBooleanSetting("enableBeeGuiJsonModels");
            readColors(metadata.getObjectSetting("beeGuiColors"), colors, "light", "dark");
            JsonObject palettes = metadata.getObjectSetting("beeVariantColors");
            if (palettes != null) {
                for (var entry : palettes.entrySet()) {
                    readPalette(
                        entry.getValue(),
                        variants,
                        entry.getKey()
                            .toLowerCase(Locale.ROOT));
                }
            }
            JsonObject flags = metadata.getObjectSetting("enableBeeVariants");
            if (flags != null) {
                for (var entry : flags.entrySet()) {
                    JsonElement value = entry.getValue();
                    if (value.isJsonPrimitive() && value.getAsJsonPrimitive()
                        .isBoolean()) {
                        switches.putIfAbsent(
                            entry.getKey()
                                .toLowerCase(Locale.ROOT),
                            value.getAsBoolean());
                    }
                }
            }
        }
        enabled = Boolean.TRUE.equals(items);
        guiEnabled = Boolean.TRUE.equals(gui);
        beeGuiColors = Map.copyOf(colors);
        variantColors = Map.copyOf(variants);
        variantSwitches = Map.copyOf(switches);
        if (ModConfig.debug) {
            MyCTMLib.LOG.info("JSON bee models: items={}, GUI={}", enabled, guiEnabled);
        }
    }

    private static MyCTMLibMetadataSection readMetadata(IResourcePack pack) {
        try {
            return (MyCTMLibMetadataSection) pack
                .getPackMetadata(((AccessorMinecraft) Minecraft.getMinecraft()).getMetadataSerializer(), "myctmlib");
        } catch (IOException | RuntimeException exception) {
            if (ModConfig.debug) {
                MyCTMLib.LOG.warn(
                    "Cannot read JSON bee model settings from resource pack '{}'.",
                    pack.getPackName(),
                    exception);
            }
            return null;
        }
    }

    private static void readColors(JsonObject colors, Map<String, Integer> parsed, String... groups) {
        if (colors == null) return;
        for (String group : groups) {
            JsonElement values = colors.get(group);
            if (values == null) values = colors.get(group + "_ui");
            readPalette(values, parsed, group);
        }
    }

    private static void readPalette(JsonElement values, Map<String, Integer> parsed, String group) {
        if (values == null || !values.isJsonObject()) return;
        for (var entry : values.getAsJsonObject()
            .entrySet()) {
            Integer color = parseColor(entry.getValue());
            if (color != null) parsed.putIfAbsent(
                group + "."
                    + entry.getKey()
                        .toLowerCase(Locale.ROOT),
                color);
        }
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
