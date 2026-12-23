package com.github.wohaopa.myCtmLib.compat.forestry;

import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.core.Mods;
import com.gtnewhorizon.gtnhlib.client.model.loading.ModelRegistry;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import forestry.api.apiculture.BeeManager;
import forestry.api.apiculture.EnumBeeChromosome;
import forestry.api.apiculture.EnumBeeType;
import forestry.api.apiculture.IAlleleBeeSpecies;
import forestry.api.genetics.AlleleManager;
import forestry.api.genetics.IAllele;
import forestry.api.genetics.IIndividual;
import forestry.plugins.PluginApiculture;

@SideOnly(Side.CLIENT)
public class ForestryIntegration {

    private static ItemStack droneGuiStack;
    private static ItemStack queenGuiStack;
    private static ItemStack princessGuiStack;

    @Optional.Method(modid = "Forestry")
    public static ItemStack getGuiIconStack(String iconName) {
        if (iconName == null || PluginApiculture.items == null) {
            return null;
        }
        // Match only the sprites depicting bees, including crossed-out bees on filter and error icons.
        return switch (iconName) {
            case "forestry:errors/noDrone", "forestry:errors/noSpecimen" -> droneGuiStack;
            case "forestry:errors/noQueen" -> queenGuiStack;
            case "forestry:analyzer/bee", "buildcraftcompat:propolisPipe/bee" -> droneGuiStack;
            case "forestry:analyzer/drone", "buildcraftcompat:propolisPipe/drone" -> droneGuiStack;
            case "forestry:analyzer/item", "buildcraftcompat:propolisPipe/item" -> droneGuiStack;
            case "forestry:analyzer/pure_breed", "buildcraftcompat:propolisPipe/pure_breed" -> droneGuiStack;
            case "forestry:analyzer/queen", "buildcraftcompat:propolisPipe/queen" -> queenGuiStack;
            case "forestry:analyzer/princess", "buildcraftcompat:propolisPipe/princess" -> princessGuiStack;
            default -> null;
        };
    }

    @Optional.Method(modid = "Forestry")
    public static ItemStack getAlleleStack(String alleleId, EnumBeeType type) {
        if (alleleId == null || alleleId.isEmpty() || BeeManager.beeRoot == null || PluginApiculture.items == null) {
            return null;
        }
        if (!(AlleleManager.alleleRegistry.getAllele(alleleId) instanceof IAlleleBeeSpecies species)) {
            return null;
        }
        IAllele[] template = BeeManager.beeRoot.getDefaultTemplate()
            .clone();
        int speciesIndex = EnumBeeChromosome.SPECIES.ordinal();
        template[speciesIndex] = species;
        IIndividual individual = BeeManager.beeRoot.templateAsIndividual(template);
        return BeeManager.beeRoot.getMemberStack(individual, type.ordinal());
    }

    public static void registerResources(IReloadableResourceManager manager) {
        ModelRegistry.registerModid(MyCTMLib.MODID);
        manager.registerReloadListener(BeeJsonModelItemRenderer.INSTANCE);
        MinecraftForge.EVENT_BUS.register(BeeVariantTextures.INSTANCE);
        if (Mods.Gregtech.isModLoaded()) manager.registerReloadListener(BeeGuiTexture::reload);
        FMLCommonHandler.instance()
            .bus()
            .register(BeeJsonModelItemRenderer.INSTANCE);
    }

    @Optional.Method(modid = "Forestry")
    public static void registerItemRenderers() {
        if (PluginApiculture.items == null) {
            return;
        }
        BeeJsonModelItemRenderer renderer = BeeJsonModelItemRenderer.INSTANCE;
        droneGuiStack = new ItemStack(PluginApiculture.items.beeDroneGE);
        princessGuiStack = new ItemStack(PluginApiculture.items.beePrincessGE);
        queenGuiStack = new ItemStack(PluginApiculture.items.beeQueenGE);
        renderer.register(droneGuiStack);
        renderer.register(princessGuiStack);
        renderer.register(queenGuiStack);
        renderer.register(new ItemStack(PluginApiculture.items.beeLarvaeGE));
        MyCTMLib.LOG.info("Registered JSON bee item renderer.");
    }
}
