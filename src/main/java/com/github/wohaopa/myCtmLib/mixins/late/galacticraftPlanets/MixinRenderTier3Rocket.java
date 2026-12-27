package com.github.wohaopa.myCtmLib.mixins.late.galacticraftPlanets;

import java.util.function.Consumer;

import net.minecraftforge.client.model.IModelCustom;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.github.wohaopa.myCtmLib.compat.galacticraft.IRocketModelBinding;
import com.github.wohaopa.myCtmLib.compat.galacticraft.RocketModel;
import com.github.wohaopa.myCtmLib.compat.galacticraft.RocketModelObj;

import micdoodle8.mods.galacticraft.planets.asteroids.client.render.entity.RenderTier3Rocket;

@Mixin(value = RenderTier3Rocket.class, remap = false)
public abstract class MixinRenderTier3Rocket implements IRocketModelBinding {

    @Shadow
    protected IModelCustom rocketModelObj;

    @Override
    public Consumer<RocketModel> myctmlib$bindRocketModel(float yaw) {
        IModelCustom original = rocketModelObj;
        return model -> rocketModelObj = model == null ? original : new RocketModelObj(model, yaw);
    }
}
