package com.github.wohaopa.myCtmLib.mixins.late.thaumcraft;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import com.github.wohaopa.myCtmLib.compat.forestry.BeeGuiTexture;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import cpw.mods.fml.common.registry.GameRegistry;

@Pseudo
@Mixin(targets = "thaumcraft.client.gui.GuiResearchBrowser", remap = false)
public abstract class MixinGuiResearchBrowser {

    @Unique
    private static final ResourceLocation myctmlib$infusion = new ResourceLocation(
        "magicbees:textures/items/beeInfusion.png");
    @Unique
    private final Item myctmlib$resources = GameRegistry.findItem("MagicBees", "miscResources");
    @Unique
    private boolean myctmlib$infusionTab;

    @ModifyExpressionValue(
        method = "genResearchBackground",
        at = @At(
            value = "FIELD",
            target = "Lthaumcraft/api/research/ResearchCategoryList;icon:Lnet/minecraft/util/ResourceLocation;"),
        require = 0)
    private ResourceLocation myctmlib$categoryIcon(ResourceLocation icon) {
        myctmlib$infusionTab = myctmlib$infusion.equals(icon);
        return icon;
    }

    @WrapWithCondition(
        method = "genResearchBackground",
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = "Lthaumcraft/api/research/ResearchCategoryList;icon:Lnet/minecraft/util/ResourceLocation;")),
        at = @At(value = "INVOKE", target = "Lthaumcraft/client/lib/UtilsFX;drawTexturedQuadFull(IID)V", ordinal = 0),
        require = 0)
    private boolean myctmlib$drawCategory(int x, int y, double z) {
        // The map is translated by -200. Its depth background covers only the map, not the side tabs.
        // Cancel that translation for the 3D tab so it clears the screen background and still self-occludes.
        return !myctmlib$infusionTab || !myctmlib$drawInfusion(x, y, 200);
    }

    // MB_Root uses a hidden item subtype. Its ordinal can change between Magic Bees versions.
    @WrapWithCondition(
        method = "genResearchBackground",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RenderItem;renderItemAndEffectIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;II)V",
            remap = true),
        require = 0)
    private boolean myctmlib$drawRoot(RenderItem renderer, FontRenderer font, TextureManager textures, ItemStack stack,
        int x, int y) {
        if (stack == null || stack.getItem() != myctmlib$resources || myctmlib$resources == null) return true;
        var icon = myctmlib$resources.getIcon(stack, 0);
        return icon == null || !"magicbees:beeInfusion".equals(icon.getIconName())
            || !myctmlib$drawInfusion(x, y, renderer.zLevel);
    }

    @Unique
    private static boolean myctmlib$drawInfusion(int x, int y, double z) {
        GL11.glPushAttrib(GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(x, y, z);
            GL11.glColor4f(1, 1, 1, 1);
            return BeeGuiTexture.renderWithIcon(myctmlib$infusion, 0, 0, 16, 16, 0, 0, 1, 1);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
