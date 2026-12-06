package com.github.wohaopa.MyCTMLib.compat.angelica;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.resources.IResourcePack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import com.prupe.mcpatcher.mal.resource.ResourceLocationWithSource;

public class CtmPackPriority {

    private static volatile CtmPackPriority active;

    private final Map<IResourcePack, Integer> packRanks = new IdentityHashMap<>();
    private final Map<String, List<IResourcePack>> packsByDomain = new HashMap<>();
    private final Map<String, Integer> iconRanks = new ConcurrentHashMap<>();
    private final Map<ResourceLocation, Integer> unsourcedRules = new ConcurrentHashMap<>();
    private final int builtinRank;

    private CtmPackPriority(List<IResourcePack> packs, List<IResourcePack> defaults) {
        int highestDefault = -1;
        for (int i = packs.size() - 1; i >= 0; i--) {
            IResourcePack pack = packs.get(i);
            if (packRanks.putIfAbsent(pack, i) != null) continue;
            if (defaults.contains(pack)) highestDefault = Math.max(highestDefault, i);
            for (String domain : pack.getResourceDomains()) {
                packsByDomain.computeIfAbsent(domain, ignored -> new ArrayList<>())
                    .add(pack);
            }
        }
        builtinRank = highestDefault;
    }

    public static void reload(List<IResourcePack> packs, List<IResourcePack> defaults) {
        active = new CtmPackPriority(packs, defaults);
    }

    public static boolean allows(ResourceLocation declaration, IIcon original, IIcon current) {
        CtmPackPriority order = active;
        if (order == null) return true;
        int rule = order.declarationRank(declaration);
        return rule >= order.iconRank(original) && (current == original || rule >= order.iconRank(current));
    }

    private int declarationRank(ResourceLocation declaration) {
        if (declaration instanceof ResourceLocationWithSource sourced) {
            Integer rank = packRanks.get(sourced.getSource());
            if (rank != null) return rank;
        }
        // Programmatic mod rules may have no properties file on disk.
        if (declaration == null) return builtinRank;
        return unsourcedRules.computeIfAbsent(declaration, location -> {
            int rank = resourceRank(location);
            return rank < 0 ? builtinRank : rank;
        });
    }

    private int iconRank(IIcon icon) {
        String name = icon.getIconName();
        return name == null ? -1 : iconRanks.computeIfAbsent(name, this::findIconRank);
    }

    private int findIconRank(String name) {
        ResourceLocation sprite = new ResourceLocation(name);
        String path = sprite.getResourcePath();
        // MCPatcher tile names ending in .png already identify a pack-relative resource.
        if (!path.endsWith(".png")) path = "textures/blocks/" + path + ".png";
        else if (path.startsWith("/")) path = path.substring(1);
        return resourceRank(new ResourceLocation(sprite.getResourceDomain(), path));
    }

    private int resourceRank(ResourceLocation location) {
        for (IResourcePack pack : packsByDomain.getOrDefault(location.getResourceDomain(), Collections.emptyList())) {
            if (pack.resourceExists(location)) return packRanks.get(pack);
        }
        return -1;
    }
}
