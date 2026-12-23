package com.github.wohaopa.myCtmLib.compat.forestry;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.render.item.ISinglePassItemRenderer;
import com.github.wohaopa.myCtmLib.client.render.item.ItemIconOverlayRenderer;
import com.github.wohaopa.myCtmLib.client.render.item.JsonItemModelRenderer;
import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;
import com.gtnewhorizon.gtnhlib.client.model.loading.ModelRegistry;
import com.gtnewhorizon.gtnhlib.client.model.loading.ResourceLoc.ModelLoc;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import forestry.api.apiculture.BeeManager;
import forestry.api.apiculture.EnumBeeType;
import forestry.api.apiculture.IAlleleBeeSpecies;
import forestry.apiculture.genetics.BeeGenome;
import forestry.apiculture.items.ItemBeeGE;

@SideOnly(Side.CLIENT)
public class BeeJsonModelItemRenderer implements ISinglePassItemRenderer, IResourceManagerReloadListener {

    public static final BeeJsonModelItemRenderer INSTANCE = new BeeJsonModelItemRenderer();

    private final Map<EnumBeeType, BeeFlightModel> models = new EnumMap<>(EnumBeeType.class);
    private final EnumSet<EnumBeeType> failed = EnumSet.noneOf(EnumBeeType.class);
    private float tick;
    private final Map<Item, IItemRenderer> fallbackRenderers = new IdentityHashMap<>();
    private final int[] speciesTints = new int[2];
    private JsonItemModelRenderer modelRenderer = new JsonItemModelRenderer();

    @SubscribeEvent
    public void startFrame(TickEvent.RenderTickEvent event) {
        var settings = BeeJsonModelPackState.INSTANCE;
        if (event.phase != TickEvent.Phase.START || !(settings.isEnabled() || settings.isGuiEnabled())) return;
        var gui = Minecraft.getMinecraft().ingameGUI;
        if (gui != null) tick = gui.getUpdateCounter() + event.renderTickTime;
    }

    public void register(ItemStack stack) {
        IItemRenderer fallback = MinecraftForgeClient.getItemRenderer(stack, ItemRenderType.INVENTORY);
        if (fallback != this) {
            fallbackRenderers.put(stack.getItem(), fallback);
        }
        MinecraftForgeClient.registerItemRenderer(stack.getItem(), this);
    }

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return rendersAllPasses(stack, type) || getFallbackRenderer(stack, type) != null;
    }

    @Override
    public boolean rendersAllPasses(ItemStack stack, ItemRenderType type) {
        return getModel(stack, type) != null;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        if (rendersAllPasses(stack, type)) {
            return switch (helper) {
                case ENTITY_BOBBING, ENTITY_ROTATION, EQUIPPED_BLOCK -> true;
                case BLOCK_3D -> type == ItemRenderType.EQUIPPED;
                default -> false;
            };
        }
        IItemRenderer fallback = getFallbackRenderer(stack, type);
        return fallback != null && fallback.shouldUseRenderHelper(type, stack, helper);
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        BeeFlightModel model = getModel(stack, type);
        if (model != null) {
            var species = stack.hasTagCompound() ? BeeGenome.getSpecies(stack) : null;
            var pose = model.pose(tick, BeeVariantTextures.INSTANCE.find(species));
            var effect = model.effect();
            int[] colors = colors(model, species, null);
            if (effect != null && type == ItemRenderType.INVENTORY) effect.drawHaloAt(stack, 0, 0, 0, 1F);
            renderWithEntityRotation(type, () -> {
                modelRenderer.render(type, stack, pose, colors);
                if (effect != null) effect.drawStars(stack, type, pose, 0, 0, 0, 1F);
            });
            if (type == ItemRenderType.INVENTORY && !model.hasOverrides()) drawSpeciesIcons(stack, species, 0, 0, 0);
            return;
        }
        IItemRenderer fallback = getFallbackRenderer(stack, type);
        if (fallback != null) {
            fallback.renderItem(type, stack, data);
        }
    }

    public boolean renderGui(ItemStack stack, int x, int y, float zLevel) {
        return renderGui(stack, x, y, zLevel, null, 0xFFFFFFFF);
    }

    public boolean renderGui(ItemStack stack, int x, int y, float zLevel, int[] tints, int argb) {
        return renderGui(stack, x, y, zLevel, tints, argb, null);
    }

    public boolean renderGui(ItemStack stack, int x, int y, float zLevel, int[] tints, int argb,
        IAlleleBeeSpecies species) {
        BeeFlightModel model = getGuiModel(stack);
        if (model == null) return false;
        if (species == null && stack.hasTagCompound()) species = BeeGenome.getSpecies(stack);
        var pose = model.pose(tick, BeeVariantTextures.INSTANCE.find(species));
        var effect = model.effect();
        float scale = 0.82F;
        if (effect != null) effect.drawHaloAt(stack, x, y, zLevel, scale);
        modelRenderer.renderGui(
            stack,
            pose,
            x,
            y,
            zLevel,
            colors(model, species, tints),
            argb,
            argb == 0xFFFFFFFF ? null : model::isCrown,
            scale,
            model::isGlow);
        if (effect != null) effect.drawStars(stack, ItemRenderType.INVENTORY, pose, x, y, zLevel, scale);
        if (!model.hasOverrides()) drawSpeciesIcons(stack, species, x, y, zLevel);
        return true;
    }

    private int[] colors(BeeFlightModel model, IAlleleBeeSpecies species, int[] defaults) {
        if (species == null) return defaults;
        if (defaults != null) return model.tints(defaults);
        speciesTints[0] = species.getIconColour(0);
        speciesTints[1] = species.getIconColour(1);
        return model.tints(speciesTints);
    }

    public boolean canRenderOverlay(ItemStack stack, ItemRenderType type) {
        return getOverlayModel(stack, type) != null;
    }

    @Optional.Method(modid = "Forestry")
    public void renderWithOverlay(ItemRenderType type, ItemStack stack, IIcon overlay) {
        BeeFlightModel model = getOverlayModel(stack, type);
        if (model != null) {
            renderWithEntityRotation(
                type,
                () -> modelRenderer.renderWithOverlay(type, stack, model.pose(tick), overlay));
        }
    }

    private IItemRenderer getFallbackRenderer(ItemStack stack, ItemRenderType type) {
        if (stack == null) {
            return null;
        }
        IItemRenderer fallback = fallbackRenderers.get(stack.getItem());
        return fallback != null && fallback.handleRenderType(stack, type) ? fallback : null;
    }

    private static void drawSpeciesIcons(ItemStack stack, IAlleleBeeSpecies species, int x, int y, float z) {
        if (species == null || !(stack.getItem() instanceof ItemBeeGE item)) return;
        IIcon outline = item.getIconFromSpecies(species, 0);
        // Only species with their own sprites add a foreground to the shared Forestry model.
        if (outline == null || outline.getIconName()
            .startsWith("forestry:bees/default/")) return;
        int passes = item.getRenderPasses(stack.getItemDamage());
        for (int pass = 0; pass < passes; pass++) {
            IIcon icon = pass == 0 ? outline : item.getIconFromSpecies(species, pass);
            int color = species.getIconColour(pass);
            ItemIconOverlayRenderer.drawGuiIcon(icon, x, y, z, 0xFF000000 | color);
        }
    }

    private void renderWithEntityRotation(ItemRenderType type, Runnable render) {
        GL11.glPushMatrix();
        try {
            if (type == ItemRenderType.ENTITY && RenderItem.renderInFrame) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }
            render.run();
        } finally {
            GL11.glPopMatrix();
        }
    }

    @Optional.Method(modid = "Forestry")
    private EnumBeeType getBeeType(ItemStack stack) {
        return stack == null || BeeManager.beeRoot == null ? null : BeeManager.beeRoot.getType(stack);
    }

    @Override
    public void onResourceManagerReload(IResourceManager resourceManager) {
        clearModels();
    }

    public void clearModels() {
        // The overlay renderer holds the last posed model for its cached bounds.
        modelRenderer = new JsonItemModelRenderer();
        models.clear();
        failed.clear();
        BeeVariantTextures.INSTANCE.clearSpecies();
    }

    private BeeFlightModel getOverlayModel(ItemStack stack, ItemRenderType type) {
        return type == ItemRenderType.INVENTORY ? getGuiModel(stack) : getModel(stack, type);
    }

    private BeeFlightModel getGuiModel(ItemStack stack) {
        return BeeJsonModelPackState.INSTANCE.isGuiEnabled() ? getOrBakeModel(stack) : null;
    }

    private BeeFlightModel getModel(ItemStack stack, ItemRenderType renderType) {
        if (renderType == ItemRenderType.FIRST_PERSON_MAP || !BeeJsonModelPackState.INSTANCE.isEnabled()) return null;
        return getOrBakeModel(stack);
    }

    @Optional.Method(modid = "Forestry")
    private BeeFlightModel getOrBakeModel(ItemStack stack) {
        if (stack == null || !fallbackRenderers.containsKey(stack.getItem())) return null;
        EnumBeeType type = getBeeType(stack);
        if (type == null || type == EnumBeeType.NONE || failed.contains(type)) return null;
        BeeFlightModel model = models.get(type);
        if (model == null) {
            try {
                var location = new ModelLoc(MyCTMLib.MODID, "item/bees/" + type.getName());
                var json = ModelRegistry.getJSONModel(location);
                if (json == null) return null;
                model = new BeeFlightModel(json);
                models.put(type, model);
            } catch (RuntimeException exception) {
                failed.add(type);
                MyCTMLib.LOG.warn("Cannot bake {} bee model, keeping the original renderer", type, exception);
                return null;
            }
        }
        return model;
    }
}
