package com.github.wohaopa.MyCTMLib.compat.botania;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.util.ForgeDirection;

import com.github.wohaopa.MyCTMLib.MyCTMLib;
import com.github.wohaopa.MyCTMLib.client.model.JsonBlockModel;
import com.github.wohaopa.MyCTMLib.client.model.JsonBlockModel.BakedBlock;
import com.github.wohaopa.MyCTMLib.client.model.ModelOrientation;
import com.github.wohaopa.MyCTMLib.client.resource.JsonModelResources;
import com.github.wohaopa.MyCTMLib.client.resource.ResourcePackFeatureGroup;
import com.github.wohaopa.MyCTMLib.mixins.early.minecraft.AccessorTextureMap;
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
    private static final Map<String, List<String>> GROUPS = Map.of(
        "runic_altar",
        List.of("runic_altar"),
        "mana_distributor",
        List.of("mana_distributor"),
        "apothecary",
        APOTHECARIES,
        "mana_pool",
        POOLS,
        "pump",
        List.of("pump", "pump_head"),
        "mana_pylon",
        List.of("mana_pylon", "mana_pylon_ring"),
        "natura_pylon",
        List.of("natura_pylon", "natura_pylon_ring"),
        "gaia_pylon",
        List.of("gaia_pylon", "gaia_pylon_ring"));
    private static final ResourcePackFeatureGroup FEATURE = new ResourcePackFeatureGroup(
        "enableBotaniaJsonModels",
        GROUPS.keySet());

    private final Map<String, JsonBlockModel> pending = new HashMap<>();
    private volatile Map<String, BakedBlock> models = Map.of();

    private BotaniaModels() {}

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
        for (String key : FEATURE.getEnabled()) {
            for (String name : GROUPS.get(key)) load(resources, event.map, name);
        }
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
