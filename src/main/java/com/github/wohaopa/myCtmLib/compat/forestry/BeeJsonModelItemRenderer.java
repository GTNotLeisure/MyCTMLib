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

@SideOnly(Side.CLIENT)
public class BeeJsonModelItemRenderer implements ISinglePassItemRenderer, IResourceManagerReloadListener {

    public static final BeeJsonModelItemRenderer INSTANCE = new BeeJsonModelItemRenderer();

    private final Map<EnumBeeType, BeeFlightModel> models = new EnumMap<>(EnumBeeType.class);
    private final EnumSet<EnumBeeType> failed = EnumSet.noneOf(EnumBeeType.class);
    private float tick;
    private final Map<Item, IItemRenderer> fallbackRenderers = new IdentityHashMap<>();
    private final JsonItemModelRenderer modelRenderer = new JsonItemModelRenderer();

    @SubscribeEvent
    public void startFrame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !BeeJsonModelPackState.INSTANCE.isEnabled()) return;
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
            renderWithEntityRotation(type, () -> modelRenderer.render(type, stack, model.pose(tick)));
            if (type == ItemRenderType.INVENTORY) drawSpeciesIcons(stack, 0, 0, 0);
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
        BeeFlightModel model = getModel(stack, ItemRenderType.INVENTORY);
        if (model == null) return false;
        modelRenderer.renderGui(
            stack,
            model.pose(tick),
            x,
            y,
            zLevel,
            tints,
            argb,
            argb == 0xFFFFFFFF ? null : model::isCrown,
            0.82F,
            model::isGlow);
        drawSpeciesIcons(stack, x, y, zLevel);
        return true;
    }

    @Optional.Method(modid = "Forestry")
    public void renderWithOverlay(ItemRenderType type, ItemStack stack, IIcon overlay) {
        BeeFlightModel model = getModel(stack, type);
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

    private static void drawSpeciesIcons(ItemStack stack, int x, int y, float z) {
        if (!stack.hasTagCompound()) return;
        Item item = stack.getItem();
        IIcon outline = item.getIcon(stack, 0);
        // Only species with their own sprites add a foreground to the shared Forestry model.
        if (outline == null || outline.getIconName()
            .startsWith("forestry:bees/default/")) return;
        int passes = item.getRenderPasses(stack.getItemDamage());
        for (int pass = 0; pass < passes; pass++) {
            IIcon icon = pass == 0 ? outline : item.getIcon(stack, pass);
            int color = item.getColorFromItemStack(stack, pass);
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
        models.clear();
        failed.clear();
        BeeGuiItemLayerRenderer.clearSpecies();
    }

    @Optional.Method(modid = "Forestry")
    private BeeFlightModel getModel(ItemStack stack, ItemRenderType renderType) {
        if (renderType == ItemRenderType.FIRST_PERSON_MAP || !BeeJsonModelPackState.INSTANCE.isEnabled()
            || stack == null
            || !fallbackRenderers.containsKey(stack.getItem())) return null;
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
