package com.github.wohaopa.myCtmLib.compat.botania;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.util.ForgeDirection;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel;
import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel.BakedBlock;
import com.github.wohaopa.myCtmLib.client.model.ModelOrientation;
import com.github.wohaopa.myCtmLib.client.resource.JsonModelResources;
import com.github.wohaopa.myCtmLib.client.resource.ResourcePackFeatureGroup;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorTextureMap;
import com.google.gson.JsonParseException;
import com.gtnewhorizon.gtnhlib.client.model.loading.ResourceLoc.ModelLoc;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class BotaniaModels {

    public static final BotaniaModels INSTANCE = new BotaniaModels();
    public static final int UNROTATED = ModelOrientation.index(ForgeDirection.NORTH, ForgeDirection.UP);

    // Variant order follows the metadata of the 1.7.10 blocks.
    private static final List<String> APOTHECARIES = List.of(
        "apothecary_default",
        "apothecary_forest",
        "apothecary_plains",
        "apothecary_mountain",
        "apothecary_fungal",
        "apothecary_swamp",
        "apothecary_desert",
        "apothecary_taiga",
        "apothecary_mesa",
        "apothecary_mossy");
    private static final List<String> POOLS = List.of("mana_pool", "creative_pool", "diluted_pool", "fabulous_pool");
    private static final List<String> PADDING = Stream
        .of(
            "white",
            "orange",
            "magenta",
            "light_blue",
            "yellow",
            "lime",
            "pink",
            "gray",
            "light_gray",
            "cyan",
            "purple",
            "blue",
            "brown",
            "green",
            "red",
            "black")
        .map(color -> color + "_spreader_padding")
        .toList();
    private static final Map<String, List<String>> GROUPS = groups();
    private static final ResourcePackFeatureGroup FEATURE = new ResourcePackFeatureGroup(
        "enableBotaniaJsonModels",
        GROUPS.keySet());

    private final Map<String, JsonBlockModel> pending = new HashMap<>();
    private volatile Map<String, BakedBlock> models = Map.of();

    private BotaniaModels() {}

    private static Map<String, List<String>> groups() {
        Map<String, List<String>> groups = new HashMap<>();
        groups.put("runic_altar", List.of("runic_altar"));
        groups.put("mana_distributor", List.of("mana_distributor"));
        groups.put("apothecary", APOTHECARIES);
        groups.put("mana_pool", POOLS);
        groups.put("pump", List.of("pump", "pump_head"));
        groups.put("brewery", List.of("brewery", "brewery_plate"));
        for (String pylon : List.of("mana_pylon", "natura_pylon", "gaia_pylon")) {
            groups.put(pylon, List.of(pylon, pylon + "_ring"));
        }
        for (Spreader variant : Spreader.values()) {
            var parts = new ArrayList<>(PADDING);
            parts.add(variant.body);
            parts.add(variant.core);
            groups.put(variant.body, List.copyOf(parts));
        }
        return Map.copyOf(groups);
    }

    public enum Spreader {

        MANA("mana_spreader"),
        REDSTONE("redstone_spreader"),
        ELVEN("elven_spreader"),
        GAIA("gaia_spreader");

        private final String body;
        private final String core;

        Spreader(String body) {
            this.body = body;
            this.core = body + "_core";
        }

        public BakedBlock body() {
            return get(body);
        }

        public BakedBlock core() {
            return get(core);
        }
    }

    public static BakedBlock padding(int color) {
        return color >= 0 && color < PADDING.size() ? get(PADDING.get(color)) : null;
    }

    public static BakedBlock get(String name) {
        return INSTANCE.models.get(name);
    }

    public static BakedBlock apothecary(int meta, boolean mossy) {
        if (mossy) return get("apothecary_mossy");
        return meta >= 0 && meta < APOTHECARIES.size() - 1 ? get(APOTHECARIES.get(meta)) : null;
    }

    public static BakedBlock pool(int meta) {
        return meta >= 0 && meta < POOLS.size() ? get(POOLS.get(meta)) : null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void beforeStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        models = Map.of();
        pending.clear();
        if (((AccessorTextureMap) event.map).myctmlib$isSkippingFirstLoad()) return;
        var manager = Minecraft.getMinecraft()
            .getResourceManager();
        FEATURE.onResourceManagerReload(manager);
        var resources = new JsonModelResources(manager);
        var requested = new LinkedHashSet<String>();
        for (String key : FEATURE.getEnabled()) requested.addAll(GROUPS.get(key));
        for (String name : requested) load(resources, event.map, name);
    }

    private void load(JsonModelResources resources, TextureMap atlas, String name) {
        try {
            var model = new JsonBlockModel(resources.load(ModelLoc.fromStr("myctmlib:block/botania/" + name)));
            for (String texture : model.getTextures()
                .values()) JsonModelResources.registerTexture(atlas, texture);
            pending.put(name, model);
        } catch (RuntimeException exception) {
            MyCTMLib.LOG.warn("Cannot load Botania model {}", name, exception);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void afterStitch(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() != 0 || pending.isEmpty()) return;
        Map<String, BakedBlock> baked = new HashMap<>();
        pending.forEach((name, model) -> {
            try {
                for (String texture : model.getTextures()
                    .values()) {
                    if ("missingno".equals(
                        event.map.getAtlasSprite(texture)
                            .getIconName())) {
                        throw new JsonParseException("Missing Botania texture " + texture);
                    }
                }
                var block = model.bakeBlock(UNROTATED);
                if (block.item()
                    .quads().length == 0) throw new JsonParseException("Empty Botania model " + name);
                baked.put(name, block);
            } catch (RuntimeException exception) {
                MyCTMLib.LOG.warn("Cannot bake Botania model {}", name, exception);
            }
        });
        pending.clear();
        models = Map.copyOf(baked);
    }
}
