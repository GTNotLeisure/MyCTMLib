package com.github.wohaopa.myCtmLib.compat.forestry;

import java.io.IOException;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.SimpleResource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.event.TextureStitchEvent;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.model.JsonItemModel.BakedItem;
import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;
import com.github.wohaopa.myCtmLib.client.resource.JsonModelResources;
import com.github.wohaopa.myCtmLib.client.texture.InterpolatedIcon;
import com.github.wohaopa.myCtmLib.client.texture.NewTextureAtlasSprite;
import com.github.wohaopa.myCtmLib.compat.avaritia.AvaritiaBeeEffect;
import com.github.wohaopa.myCtmLib.core.Mods;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorSimpleResource;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorTextureMap;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import forestry.api.apiculture.IAlleleBeeSpecies;

@SideOnly(Side.CLIENT)
public class BeeVariantTextures {

    public static final BeeVariantTextures INSTANCE = new BeeVariantTextures();

    private static final String ROOT = MyCTMLib.MODID + ":items/bees/";
    private static final Skin UNMATCHED = new Skin("", Map.of(), false);
    private Map<String, Skin> folders = Map.of();
    private Map<IAlleleBeeSpecies, Skin> cache = new IdentityHashMap<>();

    @SubscribeEvent
    public void beforeStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        // Release old atlas references and large backing arrays before indexing the new packs.
        BeeJsonModelItemRenderer.INSTANCE.clearModels();
        folders = new HashMap<>();
        if (((AccessorTextureMap) event.map).myctmlib$isSkippingFirstLoad()) return;
        var resources = Minecraft.getMinecraft()
            .getResourceManager();
        var settings = BeeJsonModelPackState.INSTANCE;
        settings.onResourceManagerReload(resources);
        // A separate reload listener can run before the first atlas stitch reads the GUI switch.
        BeeGuiTexture.reload(resources);
        if (!settings.isEnabled() && !settings.isGuiEnabled()) return;
        var index = BeeTextureIndex.scan(resources);
        index.getFolders()
            .forEach((key, layers) -> register(event.map, index, key, layers));
    }

    private void register(TextureMap atlas, BeeTextureIndex index, String key, Map<String, String> layers) {
        var settings = BeeJsonModelPackState.INSTANCE;
        boolean bundled = key.equals("cosmic_neutronium") || key.equals("infinity");
        if (!settings.isVariantEnabled(key, !bundled)) return;
        for (String texture : layers.values()) {
            // Static layers need no metadata probe or CTM lookup during registration.
            boolean interpolate = index.hasMetadata(texture) && interpolated(texture);
            atlas.setTextureEntry(
                texture,
                interpolate ? new InterpolatedIcon(texture) : new NewTextureAtlasSprite(texture));
            JsonModelResources.registerTexture(atlas, texture);
        }
        boolean effects = bundled && settings.isVariantEnabled(key + "_effects", false) && Mods.Avaritia.isModLoaded();
        folders.put(key, new Skin(key, layers, effects));
    }

    @SubscribeEvent
    public void afterStitch(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() != 0) return;
        folders.values()
            .removeIf(skin -> {
                skin.layers.values()
                    .removeIf(
                        name -> "missingno".equals(
                            event.map.getAtlasSprite(name)
                                .getIconName()));
                return skin.layers.isEmpty();
            });
    }

    // Vanilla 1.7.10 discards the interpolate flag when deserializing animation metadata.
    private static boolean interpolated(String texture) {
        var id = new ResourceLocation(texture);
        var file = new ResourceLocation(id.getResourceDomain(), "textures/" + id.getResourcePath() + ".png");
        try {
            var resource = Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(file);
            try (var stream = resource.getInputStream()) {
                if (!(resource instanceof SimpleResource simple) || simple.getMetadata("animation") == null)
                    return false;
                var flag = ((AccessorSimpleResource) simple).getMcMetaJson()
                    .getAsJsonObject("animation")
                    .get("interpolate");
                return flag != null && flag.isJsonPrimitive()
                    && flag.getAsJsonPrimitive()
                        .isBoolean()
                    && flag.getAsBoolean();
            }
        } catch (IOException | RuntimeException error) {
            MyCTMLib.LOG.warn("Cannot read bee animation metadata for {}", file, error);
            return false;
        }
    }

    public void clearSpecies() {
        cache = new IdentityHashMap<>();
    }

    public Skin find(IAlleleBeeSpecies species) {
        if (species == null || folders.isEmpty()) return null;
        Skin skin = cache.get(species);
        if (skin == null) {
            skin = resolve(species.getUID());
            if (skin == null) skin = UNMATCHED;
            cache.put(species, skin);
        }
        return skin == UNMATCHED ? null : skin;
    }

    private Skin resolve(String uid) {
        String id = uid.toLowerCase(Locale.ROOT);
        Skin exact = folders.get(id);
        if (exact != null) return exact;
        if (id.equals("gregtech.bee.speciescosmicneutronium")) return folders.get("cosmic_neutronium");
        String name = id.substring(id.lastIndexOf('.') + 1);
        if (name.startsWith("species")) name = name.substring("species".length());
        if (name.equals("infinity") && !id.equals("gregtech.bee.speciesinfinity")) return null;
        return folders.get(name.replace(' ', '_'));
    }

    public interface Effect {

        void drawHaloAt(ItemStack stack, int x, int y, float z, float scale);

        default float pulseScale() {
            return 0F;
        }

        default void drawStars(ItemStack stack, ItemRenderType type, BakedItem pose, int x, int y, float z,
            float scale) {}

        default void drawGuiStars(ItemStack stack, BakedItem pose, int x, int y, float z, float scale) {
            drawStars(stack, ItemRenderType.INVENTORY, pose, x, y, z, scale);
        }
    }

    public static class Skin {

        private final String key;
        private final Map<String, String> layers;
        private final boolean effects;

        private Skin(String key, Map<String, String> layers, boolean effects) {
            this.key = key;
            this.layers = layers;
            this.effects = effects;
        }

        public String texture(String original, boolean rim, boolean crown) {
            if (!original.startsWith(ROOT)) return null;
            String name = original.substring(ROOT.length());
            int split = name.indexOf('_');
            if (split < 0) return null;
            if (rim) name = name.substring(0, split) + "_rim";
            String specific = layers.get(name);
            // Princess and queen detail sheets include crowns absent from the shared detail sheet.
            if (specific != null || crown) return specific;
            return layers.get("bee" + name.substring(split));
        }

        public int[] createTints() {
            var pack = BeeJsonModelPackState.INSTANCE;
            return new int[] { 0, 0, pack.getVariantColor(key, "outline"), pack.getVariantColor(key, "body") };
        }

        public Effect createEffect(String body) {
            if (!effects || body == null) return null;
            try {
                return AvaritiaBeeEffect.create(body, key.equals("infinity"));
            } catch (LinkageError | RuntimeException error) {
                MyCTMLib.LOG.warn("Cannot load Avaritia effects for {}", key, error);
                return null;
            }
        }
    }
}
