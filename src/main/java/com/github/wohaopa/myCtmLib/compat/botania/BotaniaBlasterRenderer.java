package com.github.wohaopa.myCtmLib.compat.botania;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.MinecraftForgeClient;

import org.lwjgl.opengl.GL11;

import com.github.wohaopa.myCtmLib.client.model.JsonItemModel.BakedItem;
import com.github.wohaopa.myCtmLib.client.render.item.ISinglePassItemRenderer;
import com.github.wohaopa.myCtmLib.client.render.item.JsonItemDisplayTransform;
import com.github.wohaopa.myCtmLib.client.render.item.JsonItemModelRenderer;

import vazkii.botania.api.mana.BurstProperties;
import vazkii.botania.api.mana.ILens;
import vazkii.botania.client.core.handler.ClientTickHandler;
import vazkii.botania.client.render.item.RenderLens;
import vazkii.botania.common.item.ItemManaGun;
import vazkii.botania.common.item.ModItems;

public class BotaniaBlasterRenderer implements ISinglePassItemRenderer {

    private static final int DEFAULT_COLOR = 0x20FF20;
    private final JsonItemModelRenderer renderer = new JsonItemModelRenderer();
    private final int[] tints = { 0xFFFFFF, 0xFFFFFF, DEFAULT_COLOR };

    public static void register() {
        ItemStack stack = new ItemStack(ModItems.manaGun);
        for (ItemRenderType type : ItemRenderType.values()) {
            if (MinecraftForgeClient.getItemRenderer(stack, type) != null) return;
        }
        MinecraftForgeClient.registerItemRenderer(ModItems.manaGun, new BotaniaBlasterRenderer());
    }

    private static BakedItem model(ItemStack stack) {
        return BotaniaModels.item(ItemManaGun.hasClip(stack) ? "mana_blaster_clip" : "mana_blaster_noclip");
    }

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return rendersAllPasses(stack, type);
    }

    @Override
    public boolean rendersAllPasses(ItemStack stack, ItemRenderType type) {
        if (type == ItemRenderType.FIRST_PERSON_MAP || model(stack) == null) return false;
        // Preserve the alternate sprite set unlocked by renaming the legacy item.
        return !stack.hasDisplayName() || !"desu gun".equalsIgnoreCase(stack.getDisplayName());
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return switch (helper) {
            case ENTITY_BOBBING, ENTITY_ROTATION, EQUIPPED_BLOCK -> true;
            case BLOCK_3D -> type == ItemRenderType.EQUIPPED;
            default -> false;
        };
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        BakedItem model = model(stack);
        if (model == null) return;
        ItemStack lens = ItemManaGun.getLens(stack);
        int color = DEFAULT_COLOR;
        if (lens != null && lens.getItem() instanceof ILens attachment) {
            // Derive the tint without creating a burst entity or requiring a player in the GUI.
            var properties = new BurstProperties(120, 60, 4, 0, 5, DEFAULT_COLOR);
            attachment.apply(lens, properties);
            color = properties.color;
            renderLens(type, model, lens);
        }
        int delta = (int) (Math.sin((ClientTickHandler.ticksInGame + ClientTickHandler.partialTicks) / 5F) * 0.15F
            * 255);
        tints[2] = channel(color >> 16, delta) << 16 | channel(color >> 8, delta) << 8 | channel(color, delta);
        renderer.render(type, stack, model, tints);
    }

    private static int channel(int value, int delta) {
        return MathHelper.clamp_int((value & 255) + delta, 0, 255);
    }

    private static void renderLens(ItemRenderType type, BakedItem model, ItemStack lens) {
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glPushMatrix();
        try {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(TextureMap.locationItemsTexture);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glDisable(GL11.GL_LIGHTING);
            JsonItemDisplayTransform.apply(type, model.model());
            // Center the legacy extruded lens at the modern attachment point, behind the glass.
            GL11.glTranslatef(0.1F, 0.7F, 0.5F);
            GL11.glRotatef(90, 0, 1, 0);
            GL11.glScalef(0.625F, 0.625F, 0.625F);
            GL11.glTranslatef(-0.5F, -0.5F, 1F / 32F);
            RenderLens.render(lens);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
