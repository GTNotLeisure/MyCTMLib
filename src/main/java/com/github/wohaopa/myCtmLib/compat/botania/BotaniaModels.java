package com.github.wohaopa.myCtmLib.compat.botania;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.util.ForgeDirection;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel;
import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel.BakedBlock;
import com.github.wohaopa.myCtmLib.client.model.JsonItemModel;
import com.github.wohaopa.myCtmLib.client.model.JsonItemModel.BakedItem;
import com.github.wohaopa.myCtmLib.client.model.ModelOrientation;
import com.github.wohaopa.myCtmLib.client.resource.JsonModelResources;
import com.github.wohaopa.myCtmLib.client.resource.ResourcePackFeatureGroup;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorTextureMap;
import com.google.gson.JsonParseException;
import com.gtnewhorizon.gtnhlib.client.model.loading.ResourceLoc.ModelLoc;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import vazkii.botania.client.lib.LibResources;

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
    private static final Map<ResourceLocation, String> AVATAR_OVERLAYS = Map.of(
        new ResourceLocation(LibResources.MODEL_AVATAR_DIVINING),
        "avatar_divining",
        new ResourceLocation(LibResources.MODEL_AVATAR_FIRE),
        "avatar_fire",
        new ResourceLocation(LibResources.MODEL_AVATAR_MISSILE),
        "avatar_missile",
        new ResourceLocation(LibResources.MODEL_AVATAR_RAINBOW),
        "avatar_rainbow",
        new ResourceLocation(LibResources.MODEL_AVATAR_TORNADO),
        "avatar_tornado");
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

    private final Map<String, JsonItemModel> pending = new HashMap<>();
    private volatile Map<String, BakedBlock> models = Map.of();
    private volatile Map<String, BakedItem> items = Map.of();

    private BotaniaModels() {}

    private static Map<String, List<String>> groups() {
        Map<String, List<String>> groups = new HashMap<>();
        groups.put("runic_altar", List.of("runic_altar"));
        groups.put("mana_distributor", List.of("mana_distributor"));
        groups.put("apothecary", APOTHECARIES);
        groups.put("mana_pool", POOLS);
        groups.put("pump", List.of("pump", "pump_head"));
        groups.put("brewery", List.of("brewery", "brewery_plate"));
        groups.put("mana_blaster", List.of("item/mana_blaster_noclip", "item/mana_blaster_clip"));
        groups.put("eye_of_the_ancients", List.of("eye_of_the_ancients"));
        groups.put("life_imbuer", List.of("life_imbuer"));
        groups.put("corporea_index", List.of("corporea_index", "corporea_index_cube"));
        groups.put("corporea_crystal_cube", List.of("corporea_crystal_cube", "corporea_crystal_cube_glass"));
        groups.put(
            "hovering_hourglass",
            List.of("hovering_hourglass", "hovering_hourglass_glass", "hovering_hourglass_sand"));
        var avatar = new ArrayList<>(AVATAR_OVERLAYS.values());
        avatar.add("livingwood_avatar");
        groups.put("livingwood_avatar", List.copyOf(avatar));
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

    public static BakedBlock avatarOverlay(ResourceLocation texture) {
        String name = AVATAR_OVERLAYS.get(texture);
        return name == null ? null : get(name);
    }

    public static BakedBlock get(String name) {
        return INSTANCE.models.get(name);
    }

    public static BakedItem item(String name) {
        return INSTANCE.items.get(name);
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
        items = Map.of();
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
            boolean item = name.startsWith("item/");
            String path = item ? "item/botania/" + name.substring("item/".length()) : "block/botania/" + name;
            var source = resources.load(new ModelLoc("myctmlib", path));
            JsonItemModel model = item ? new JsonItemModel(source) : new JsonBlockModel(source);
            for (String texture : model.getTextures()
                .values()) {
                if (!texture.startsWith("#")) JsonModelResources.registerTexture(atlas, texture);
            }
            pending.put(name, model);
        } catch (RuntimeException exception) {
            MyCTMLib.LOG.warn("Cannot load Botania model {}", name, exception);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void afterStitch(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() != 0 || pending.isEmpty()) return;
        Map<String, BakedBlock> baked = new HashMap<>();
        Map<String, BakedItem> bakedItems = new HashMap<>();
        pending.forEach((name, model) -> {
            try {
                for (String texture : model.getTextures()
                    .values()) {
                    if (!texture.startsWith("#") && "missingno".equals(
                        event.map.getAtlasSprite(texture)
                            .getIconName())) {
                        throw new JsonParseException("Missing Botania texture " + texture);
                    }
                }
                if (model instanceof JsonBlockModel block) {
                    var result = block.bakeBlock(UNROTATED);
                    if (result.item()
                        .quads().length == 0) throw new JsonParseException("Empty Botania model " + name);
                    baked.put(name, result);
                } else {
                    var result = model.bakeItem();
                    if (result.quads().length == 0) throw new JsonParseException("Empty Botania model " + name);
                    bakedItems.put(name.substring("item/".length()), result);
                }
            } catch (RuntimeException exception) {
                MyCTMLib.LOG.warn("Cannot bake Botania model {}", name, exception);
            }
        });
        pending.clear();
        models = Map.copyOf(baked);
        items = Map.copyOf(bakedItems);
    }
}
