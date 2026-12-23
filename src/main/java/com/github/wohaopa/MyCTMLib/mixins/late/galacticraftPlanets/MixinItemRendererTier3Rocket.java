package com.github.wohaopa.MyCTMLib.mixins.late.galacticraftPlanets;

import java.util.function.Consumer;

import net.minecraftforge.client.model.IModelCustom;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.github.wohaopa.MyCTMLib.compat.galacticraft.IRocketModelBinding;
import com.github.wohaopa.MyCTMLib.compat.galacticraft.RocketModel;
import com.github.wohaopa.MyCTMLib.compat.galacticraft.RocketModelObj;

import micdoodle8.mods.galacticraft.planets.asteroids.client.render.item.ItemRendererTier3Rocket;

@Mixin(value = ItemRendererTier3Rocket.class, remap = false)
public abstract class MixinItemRendererTier3Rocket implements IRocketModelBinding {

    @Shadow
    protected IModelCustom modelSpaceship;

    @Override
    public Consumer<RocketModel> myctmlib$bindRocketModel(float yaw) {
        IModelCustom original = modelSpaceship;
        return model -> modelSpaceship = model == null ? original : new RocketModelObj(model, yaw);
    }
}
