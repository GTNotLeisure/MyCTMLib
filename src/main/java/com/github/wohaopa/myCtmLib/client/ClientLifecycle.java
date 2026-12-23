package com.github.wohaopa.myCtmLib.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraftforge.common.MinecraftForge;

import com.github.wohaopa.myCtmLib.client.ctm.CompactLayoutTable;
import com.github.wohaopa.myCtmLib.client.model.AutomagyTorchModel;
import com.github.wohaopa.myCtmLib.client.model.RedstoneComparatorModel;
import com.github.wohaopa.myCtmLib.client.model.RedstoneRepeaterModel;
import com.github.wohaopa.myCtmLib.client.model.RedstoneTorchModel;
import com.github.wohaopa.myCtmLib.client.resource.BeeJsonModelPackState;
import com.github.wohaopa.myCtmLib.client.resource.MinecraftModelPackState;
import com.github.wohaopa.myCtmLib.client.resource.MyCTMLibMetadataSectionSerializer;
import com.github.wohaopa.myCtmLib.client.resource.MyCTMLibMetadataSectionSerializer.MyCTMLibMetadataSection;
import com.github.wohaopa.myCtmLib.compat.ae2.Ae2Integration;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaBlasterRenderer;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaBlockRenderer;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaModels;
import com.github.wohaopa.myCtmLib.compat.botania.BotaniaSpreaderRenderer;
import com.github.wohaopa.myCtmLib.compat.forestry.ForestryIntegration;
import com.github.wohaopa.myCtmLib.compat.forestry.machine.ForestryMachineIntegration;
import com.github.wohaopa.myCtmLib.compat.galacticraft.GalacticraftIntegration;
import com.github.wohaopa.myCtmLib.compat.galacticraft.GalacticraftModels;
import com.github.wohaopa.myCtmLib.compat.galacticraft.NasaWorkbenchModels;
import com.github.wohaopa.myCtmLib.compat.galacticraft.RocketModels;
import com.github.wohaopa.myCtmLib.compat.kubaTech.MegaApiaryBeeRenderer;
import com.github.wohaopa.myCtmLib.compat.opencomputers.OpenComputersIntegration;
import com.github.wohaopa.myCtmLib.compat.projectred.ProjectRedTorchFeature;
import com.github.wohaopa.myCtmLib.core.Mods;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorMinecraft;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientLifecycle {

    public static void preInit() {
        Minecraft minecraft = Minecraft.getMinecraft();
        ((AccessorMinecraft) minecraft).getMetadataSerializer()
            .registerMetadataSectionType(new MyCTMLibMetadataSectionSerializer(), MyCTMLibMetadataSection.class);

        MinecraftForge.EVENT_BUS.register(MinecraftModelPackState.INSTANCE);
        MinecraftForge.EVENT_BUS.register(AutomagyTorchModel.INSTANCE);
        MinecraftForge.EVENT_BUS.register(RedstoneTorchModel.INSTANCE);
        MinecraftForge.EVENT_BUS.register(RedstoneRepeaterModel.INSTANCE);
        MinecraftForge.EVENT_BUS.register(RedstoneComparatorModel.INSTANCE);
        MinecraftForge.EVENT_BUS.register(ProjectRedTorchFeature.INSTANCE);
        if (Mods.Botania.isModLoaded()) {
            MinecraftForge.EVENT_BUS.register(BotaniaModels.INSTANCE);
            BotaniaBlockRenderer.register();
        }
        if (Mods.Galacticraft.isModLoaded()) {
            MinecraftForge.EVENT_BUS.register(GalacticraftModels.INSTANCE);
            FMLCommonHandler.instance()
                .bus()
                .register(RocketModels.INSTANCE);
            FMLCommonHandler.instance()
                .bus()
                .register(NasaWorkbenchModels.INSTANCE);
        }
        if (Mods.AppliedEnergistics2.isModLoaded()) {
            Ae2Integration.registerResources();
        }
        if (minecraft.getResourceManager() instanceof IReloadableResourceManager manager) {
            manager.registerReloadListener(BeeJsonModelPackState.INSTANCE);
            if (Mods.Forestry.isModLoaded()) {
                ForestryIntegration.registerResources(manager);
                if (Mods.Gregtech.isModLoaded()) manager.registerReloadListener(MegaApiaryBeeRenderer.INSTANCE);
            }
        }
        if (Mods.Forestry.isModLoaded()) {
            ForestryMachineIntegration.registerResources();
        }
    }

    public static void loadComplete() {
        if (Mods.Botania.isModLoaded()) {
            BotaniaSpreaderRenderer.register();
            BotaniaBlasterRenderer.register();
        }
        if (Minecraft.getMinecraft()
            .getResourceManager() instanceof IReloadableResourceManager resources) {
            CompactLayoutTable.register(resources);
        }
        if (Mods.Galacticraft.isModLoaded()) {
            GalacticraftIntegration.reset();
            GalacticraftIntegration.apply();
            NasaWorkbenchModels.install();
        }
        if (Mods.AppliedEnergistics2.isModLoaded()) {
            Ae2Integration.registerItemRenderers();
        }
        if (Mods.Forestry.isModLoaded()) {
            ForestryIntegration.registerItemRenderers();
            ForestryMachineIntegration.registerRenderers();
            if (Mods.OpenComputers.isModLoaded()) {
                OpenComputersIntegration.registerItemRenderer();
            }
        }
    }
}
