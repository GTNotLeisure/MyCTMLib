package com.github.wohaopa.myCtmLib.compat.projectred;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.util.ForgeDirection;

import com.github.wohaopa.myCtmLib.MyCTMLib;
import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel;
import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel.BakedBlock;
import com.github.wohaopa.myCtmLib.client.model.JsonBlockModel.Geometry;
import com.github.wohaopa.myCtmLib.client.model.ModelOrientation;
import com.github.wohaopa.myCtmLib.client.resource.JsonModelResources;
import com.github.wohaopa.myCtmLib.client.resource.MyCTMLibMetadataSectionSerializer.MyCTMLibMetadataSection;
import com.github.wohaopa.myCtmLib.core.Mods;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorMinecraft;
import com.github.wohaopa.myCtmLib.mixins.early.minecraft.AccessorTextureMap;
import com.github.wohaopa.myCtmLib.mixins.late.projectRed.AccessorComponentStore;
import com.github.wohaopa.myCtmLib.mixins.late.projectRed.AccessorICComponentStore;
import com.gtnewhorizon.gtnhlib.client.model.loading.ResourceLoc.ModelLoc;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import mrtjp.projectred.fabrication.ICComponentStore$;
import mrtjp.projectred.integration.ComponentStore$;

public class ProjectRedTorchFeature {

    public static final ProjectRedTorchFeature INSTANCE = new ProjectRedTorchFeature();
    private static final String SETTING = "enableProjectRedJsonModels";
    private static final String TEXTURE_ON = "myctmlib:blocks/minecraft/redstone_torch";
    private static final String TEXTURE_OFF = "myctmlib:blocks/minecraft/redstone_torch_off";
    private static final String MODEL = "myctmlib:block/minecraft/redstone_torch_on";
    private static final int UNROTATED = ModelOrientation.index(ForgeDirection.NORTH, ForgeDirection.UP);

    private volatile boolean enabled;
    private volatile IIcon onIcon;

    private ProjectRedTorchFeature() {}

    public static IIcon getOnIcon() {
        ProjectRedTorchFeature feature = INSTANCE;
        return feature.enabled ? feature.onIcon : null;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforeStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        enabled = false;
        onIcon = null;
        if (Mods.ProjectRedIntegration.isModLoaded()) ProjectRedTorchModelRenderer.reset();
        if (((AccessorTextureMap) event.map).myctmlib$isSkippingFirstLoad()) return;
        if (!isProjectRedLoaded() || !isSettingEnabled()) return;
        enabled = true;
        event.map.registerIcon(TEXTURE_ON);
        event.map.registerIcon(TEXTURE_OFF);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void afterStitch(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() != 0 || !enabled) return;
        if (((AccessorTextureMap) event.map).myctmlib$isSkippingFirstLoad()) return;
        IIcon on = event.map.getAtlasSprite(TEXTURE_ON);
        IIcon off = event.map.getAtlasSprite(TEXTURE_OFF);
        if ("missingno".equals(on.getIconName()) || "missingno".equals(off.getIconName())) {
            MyCTMLib.LOG.error("Missing ProjectRed torch replacement texture");
            enabled = false;
            return;
        }
        onIcon = on;
        if (Mods.ProjectRedIntegration.isModLoaded()) {
            IntegrationIcons.replace(off, on);
            loadLitTorchModel();
        }
        if (Mods.ProjectRedFabrication.isModLoaded()) {
            FabricationIcons.replace(off, on);
        }
    }

    private static void loadLitTorchModel() {
        try {
            JsonModelResources resources = new JsonModelResources(
                Minecraft.getMinecraft()
                    .getResourceManager());
            BakedBlock baked = new JsonBlockModel(resources.load(ModelLoc.fromStr(MODEL))).bakeBlock(UNROTATED);
            Geometry geometry = baked.orientations()[UNROTATED];
            if (geometry == null) throw new IllegalStateException("Missing redstone torch orientation");
            ProjectRedTorchModelRenderer.initialize(geometry);
        } catch (RuntimeException | LinkageError exception) {
            ProjectRedTorchModelRenderer.reset();
            MyCTMLib.LOG.error("Cannot load the ProjectRed lit torch JSON model", exception);
        }
    }

    private static boolean isProjectRedLoaded() {
        return Mods.ProjectRedIntegration.isModLoaded() || Mods.ProjectRedFabrication.isModLoaded()
            || Mods.ProjectRedIllumination.isModLoaded();
    }

    private static boolean isSettingEnabled() {
        ResourcePackRepository repository = Minecraft.getMinecraft()
            .getResourcePackRepository();
        List<IResourcePack> packs = new ArrayList<>();
        packs.add(repository.func_148530_e());
        List<ResourcePackRepository.Entry> entries = repository.getRepositoryEntries();
        for (int index = entries.size() - 1; index >= 0; index--) {
            packs.add(
                entries.get(index)
                    .getResourcePack());
        }
        for (IResourcePack pack : packs) {
            if (pack == null) continue;
            try {
                MyCTMLibMetadataSection metadata = (MyCTMLibMetadataSection) pack.getPackMetadata(
                    ((AccessorMinecraft) Minecraft.getMinecraft()).getMetadataSerializer(),
                    "myctmlib");
                if (metadata == null) continue;
                Boolean value = metadata.getBooleanSetting(SETTING);
                if (value != null) return value;
            } catch (IOException | RuntimeException exception) {
                MyCTMLib.LOG.warn("Cannot read {} from resource pack {}", SETTING, pack.getPackName(), exception);
            }
        }
        return false;
    }

    private static class IntegrationIcons {

        private static void replace(IIcon off, IIcon on) {
            ((AccessorComponentStore) (Object) ComponentStore$.MODULE$)
                .myctmlib$setRedstoneTorchIcons(new IIcon[] { off, on });
        }
    }

    private static class FabricationIcons {

        private static void replace(IIcon off, IIcon on) {
            AccessorICComponentStore store = (AccessorICComponentStore) (Object) ICComponentStore$.MODULE$;
            store.myctmlib$setTorchOffIcon(off);
            store.myctmlib$setTorchOnIcon(on);
        }
    }
}
