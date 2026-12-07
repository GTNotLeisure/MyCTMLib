package com.github.wohaopa.MyCTMLib.client.ctm;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

import net.coderbot.iris.Iris;
import net.coderbot.iris.shaderpack.ShaderPack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.MyCTMLib.core.Mods;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;

public class CompactLayoutTable {

    private static final String SAMPLER = "myctmLayout";
    private static final ResourceLocation LOCATION = new ResourceLocation("myctmlib", "compact_layout.png");
    private static final ThreadLocal<TaggedIcon> ICON = ThreadLocal.withInitial(TaggedIcon::new);
    private static int atlasWidth;
    private static int atlasHeight;
    private static volatile boolean available;
    private static volatile boolean encoding;
    private static DynamicTexture table;

    private CompactLayoutTable() {}

    static int key(int[] indices) {
        return indices[0] | indices[1] << 5 | indices[2] << 10 | indices[3] << 15;
    }

    static boolean enabled() {
        return encoding && available;
    }

    private static class ShaderSupport {

        private static boolean enabled() {
            ShaderPack pack = Iris.getCurrentPack()
                .orElse(null);
            return pack != null && pack.getIrisCustomTextureDataMap()
                .containsKey(SAMPLER);
        }
    }

    // Each entry describes four existing atlas rectangles. No material pixels are duplicated.
    public static void register(IReloadableResourceManager resources) {
        if (Mods.Angelica.isModLoaded()) {
            FMLCommonHandler.instance()
                .bus()
                .register(new CompactLayoutTable());
            resources.registerReloadListener(
                manager -> publish(
                    Minecraft.getMinecraft()
                        .getTextureMapBlocks()
                        .getGlTextureId()));
        }
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent event) {
        if (event.phase != Phase.START) return;
        boolean active = available && ShaderSupport.enabled();
        if (active == encoding) return;
        encoding = active;
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld != null) minecraft.renderGlobal.loadRenderers();
    }

    private static void publish(int atlasId) {
        available = false;

        int previous = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, atlasId);
            atlasWidth = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
            atlasHeight = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
            if (atlasWidth <= 0 || atlasHeight <= 0 || Math.max(atlasWidth, atlasHeight) > 16384) return;

            Set<CtmIconManager> managers = new LinkedHashSet<>(new TreeMap<>(Textures.ctmIconMap).values());
            for (List<CtmIconManager> variants : new TreeMap<>(Textures.ctmRandomMap).values())
                managers.addAll(variants);
            List<int[]> records = new ArrayList<>();
            records.add(new int[8]);
            for (CtmIconManager manager : managers) {
                if (manager.getIcon(1) != null && !manager.hasFaceTiles() && !manager.hasFaceTile()) {
                    collect(manager, records);
                }
            }
            records.get(0)[0] = pair(records.size() - 1, 27351);
            int lastMip = 0;
            while (lastMip < 15
                && GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, lastMip + 1, GL11.GL_TEXTURE_WIDTH) > 0) lastMip++;
            records.get(0)[1] = pair(lastMip, 0);
            records.get(0)[2] = pair(atlasWidth, atlasHeight);
            int rows = (records.size() + 31) / 32;
            DynamicTexture next = new DynamicTexture(256, rows);
            int[] pixels = next.getTextureData();
            for (int i = 0; i < records.size(); i++) System.arraycopy(records.get(i), 0, pixels, i * 8, 8);
            next.updateDynamicTexture();
            TextureManager textures = Minecraft.getMinecraft()
                .getTextureManager();
            if (table != null) table.deleteGlTexture();
            textures.loadTexture(LOCATION, next);
            table = next;
            available = true;
        } finally {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, previous);
        }
    }

    private static void collect(CtmIconManager manager, List<int[]> records) {
        Int2IntOpenHashMap layouts = new Int2IntOpenHashMap();
        int[] indices = new int[4];
        boolean[] connections = new boolean[8];
        for (int mask = 0; mask < 256; mask++) {
            for (int i = 0; i < 4; i++) connections[i] = (mask & 1 << i) != 0;
            for (int i = 0; i < 4; i++) {
                connections[4 + i] = connections[i] && connections[(i + 1) % 4] && (mask & 16 << i) != 0;
            }
            Textures.fillCompactIndices(connections, manager.iconAlt != null, indices);
            if (layouts.containsKey(key(indices)) || records.size() >= 49152) continue;
            int[] rects = new int[8];
            for (int i = 0; i < 4; i++) {
                IIcon icon = manager.getIcon(indices[i]);
                if (icon == null) return;
                int x = Math.round(icon.getMinU() * atlasWidth);
                int y = Math.round(icon.getMinV() * atlasHeight);
                rects[i] = pair(x, y);
                rects[i + 4] = pair(
                    Math.round(icon.getMaxU() * atlasWidth) - x,
                    Math.round(icon.getMaxV() * atlasHeight) - y);
            }
            layouts.put(key(indices), records.size());
            records.add(rects);
        }
        manager.setCompactLayouts(layouts);
    }

    // Store two unsigned shorts in RG and BA of an ARGB texture.
    private static int pair(int x, int y) {
        return (x & 255) << 16 | (x >>> 8) << 8 | (y & 255) | (y >>> 8) << 24;
    }

    // Iris terrain vertices preserve float UVs. Store one byte in each texel fraction;
    // the shader restores the original texel corner before raster interpolation.
    static IIcon tag(IIcon source, int id) {
        if (id == 0) return source;
        TaggedIcon icon = ICON.get();
        icon.source = source;
        icon.id = id;
        return icon;
    }

    static IIcon tagSplitLayer(IIcon source) {
        if (!enabled() || source == null
            || !isPowerOfTwo(source.getIconWidth())
            || !isPowerOfTwo(source.getIconHeight())) return source;
        return tag(source, -1);
    }

    private static boolean isPowerOfTwo(int size) {
        return size > 0 && (size & (size - 1)) == 0;
    }

    private static class TaggedIcon implements IIcon {

        private IIcon source;
        private int id;

        private float u(float value) {
            int code = id < 0 ? layerCode(value, source.getMinU(), source.getMaxU(), source.getIconWidth()) : id & 255;
            return (Math.round(value * atlasWidth) + (64 + code) / 1024.0F) / atlasWidth;
        }

        private float v(float value) {
            int code = id < 0 ? layerCode(value, source.getMinV(), source.getMaxV(), source.getIconHeight()) : id >>> 8;
            return (Math.round(value * atlasHeight) + (64 + code) / 1024.0F) / atlasHeight;
        }

        private int layerCode(float value, float min, float max, int size) {
            return 192 + 3 * Integer.numberOfTrailingZeros(size) + Math.round(2 * (value - min) / (max - min));
        }

        public float getMinU() {
            return u(source.getMinU());
        }

        public float getMaxU() {
            return u(source.getMaxU());
        }

        public float getMinV() {
            return v(source.getMinV());
        }

        public float getMaxV() {
            return v(source.getMaxV());
        }

        public float getInterpolatedU(double x) {
            return u(source.getInterpolatedU(x));
        }

        public float getInterpolatedV(double y) {
            return v(source.getInterpolatedV(y));
        }

        public int getIconWidth() {
            return source.getIconWidth();
        }

        public int getIconHeight() {
            return source.getIconHeight();
        }

        public String getIconName() {
            return source.getIconName();
        }
    }
}
