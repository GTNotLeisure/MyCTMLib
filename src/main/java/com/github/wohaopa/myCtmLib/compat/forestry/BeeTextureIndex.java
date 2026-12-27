package com.github.wohaopa.myCtmLib.compat.forestry;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import net.minecraft.client.resources.IResourceManager;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorAbstractResourcePack;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorFileResourcePack;
import com.gtnewhorizon.gtnhlib.client.model.loading.BackingResourceManager;
import com.gtnewhorizon.gtnhlib.client.model.loading.GlobalResourceManager;

import lombok.Getter;

public class BeeTextureIndex {

    private static final String DIRECTORY = "assets/" + MyCTMLib.MODID + "/textures/items/bees/";
    private static final Pattern FILE = Pattern
        .compile("([^/]+)/((?:bee|drone|princess|queen|larvae)_(?:body2?|outline|rim))\\.png(\\.mcmeta)?");

    private final Set<String> metadata = new HashSet<>();
    @Getter
    private final Map<String, Map<String, String>> folders = new HashMap<>();

    public boolean hasMetadata(String texture) {
        return metadata.contains(texture);
    }

    public static BeeTextureIndex scan(IResourceManager resources) {
        var index = new BeeTextureIndex();
        if (!(resources instanceof GlobalResourceManager global)) return index;
        var domain = global.nhlib$getDomainResourceManagers()
            .get(MyCTMLib.MODID);
        if (!(domain instanceof BackingResourceManager backing)) return index;

        // Only inspect packs contributing to this namespace, in Minecraft's low-to-high priority order.
        for (var pack : backing.nhlib$getResourcePacks()) {
            try {
                if (pack instanceof AccessorFileResourcePack archive) {
                    // The resource pack owns this handle. ZIP directory entries are optional.
                    var entries = archive.myctmlib$getResourcePackZipFile()
                        .entries();
                    while (entries.hasMoreElements()) {
                        String path = entries.nextElement()
                            .getName();
                        if (path.startsWith(DIRECTORY)) index.add(path.substring(DIRECTORY.length()));
                    }
                } else if (pack instanceof AccessorAbstractResourcePack folder) {
                    var root = folder.myctmlib$getResourcePackFile()
                        .toPath()
                        .resolve(DIRECTORY);
                    if (!Files.isDirectory(root)) continue;
                    try (var files = Files.find(
                        root,
                        2,
                        (path, attrs) -> attrs.isRegularFile() && path.getNameCount() == root.getNameCount() + 2)) {
                        files.forEach(
                            path -> index.add(
                                path.getParent()
                                    .getFileName() + "/"
                                    + path.getFileName()));
                    }
                }
            } catch (IOException | RuntimeException error) {
                MyCTMLib.LOG.warn("Cannot scan bee textures in {}", pack.getPackName(), error);
            }
        }
        return index;
    }

    private void add(String relative) {
        var match = FILE.matcher(relative);
        if (!match.matches()) return;
        String directory = match.group(1);
        String layer = match.group(2);
        String texture = MyCTMLib.MODID + ":items/bees/" + directory + "/" + layer;
        if (match.group(3) != null) {
            metadata.add(texture);
            return;
        }
        folders.computeIfAbsent(directory.toLowerCase(Locale.ROOT), key -> new HashMap<>())
            .put(layer, texture);
    }
}
