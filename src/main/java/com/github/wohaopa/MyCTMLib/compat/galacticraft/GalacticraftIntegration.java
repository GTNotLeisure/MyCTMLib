package com.github.wohaopa.MyCTMLib.compat.galacticraft;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.MinecraftForgeClient;

import com.github.wohaopa.MyCTMLib.core.Mods;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.core.entity.rocket.EntityTier4Rocket;
import galaxyspace.core.register.GSItems;
import micdoodle8.mods.galacticraft.core.entities.EntityTier1Rocket;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityTier3Rocket;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;

@SideOnly(Side.CLIENT)
public class GalacticraftIntegration {

    private static final Map<IRocketModelBinding, Slot> installed = new IdentityHashMap<>();

    private GalacticraftIntegration() {}

    public static synchronized void reset() {
        for (Slot slot : installed.values()) slot.install(null);
        installed.clear();
    }

    public static synchronized void apply() {
        applyEntities();
        installItem(GCItems.rocketTier1, "rocket_tier_1");
        if (Mods.GalacticraftPlanets.isModLoaded()) {
            installItem(MarsItems.spaceship, "rocket_tier_2");
            installItem(AsteroidsItems.tier3Rocket, "rocket_tier_3");
        }
        if (Mods.GalaxySpace.isModLoaded()) installItem(GSItems.Tier4Rocket, "rocket_tier_4");
    }

    public static synchronized void applyEntities() {
        if (RenderManager.instance == null) return;
        for (Map.Entry<?, Render> entry : RenderManager.instance.entityRenderMap.entrySet()) {
            if (!(entry.getValue() instanceof IRocketModelBinding binding) || !(entry.getKey() instanceof Class<?>type))
                continue;
            if (EntityTier1Rocket.class.isAssignableFrom(type)) {
                install(binding, "rocket_tier_1", 0);
            } else if (Mods.GalacticraftPlanets.isModLoaded() && EntityTier2Rocket.class.isAssignableFrom(type)) {
                install(binding, "rocket_tier_2", 0);
            } else if (Mods.GalacticraftPlanets.isModLoaded() && EntityTier3Rocket.class.isAssignableFrom(type)) {
                install(binding, "rocket_tier_3", 45);
            } else if (Mods.GalaxySpace.isModLoaded() && EntityTier4Rocket.class.isAssignableFrom(type)) {
                install(binding, "rocket_tier_4", 45);
            }
        }
    }

    private static void installItem(Item item, String tier) {
        if (item == null) return;
        if (MinecraftForgeClient
            .getItemRenderer(new ItemStack(item), ItemRenderType.INVENTORY) instanceof IRocketModelBinding binding)
            install(binding, tier, 0);
    }

    private static void install(IRocketModelBinding binding, String tier, float yaw) {
        RocketModel model = RocketModels.get(tier);
        Slot slot = installed.get(binding);
        if (slot == null) {
            if (model == null) return;
            slot = new Slot(binding.myctmlib$bindRocketModel(yaw));
            installed.put(binding, slot);
        }
        slot.install(model);
    }

    private static class Slot {

        private final Consumer<RocketModel> setModel;
        private RocketModel current;

        private Slot(Consumer<RocketModel> setModel) {
            this.setModel = setModel;
        }

        private void install(RocketModel model) {
            if (current == model) return;
            setModel.accept(model);
            current = model;
        }
    }
}
