package com.github.wohaopa.myCtmLib.mixins.late.galacticraft;

import java.util.function.Consumer;

import net.minecraft.client.model.ModelBase;
import net.minecraftforge.client.model.IModelCustom;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.github.wohaopa.myCtmLib.compat.galacticraft.IRocketModelBinding;
import com.github.wohaopa.myCtmLib.compat.galacticraft.RocketModel;
import com.github.wohaopa.myCtmLib.compat.galacticraft.RocketModelBase;
import com.github.wohaopa.myCtmLib.compat.galacticraft.RocketModelObj;

import micdoodle8.mods.galacticraft.core.client.render.entities.RenderTier1Rocket;

@Mixin(value = RenderTier1Rocket.class, remap = false)
public abstract class MixinRenderTier1Rocket implements IRocketModelBinding {

    @Shadow
    protected IModelCustom modelSpaceshipObj;

    @Shadow
    protected ModelBase modelSpaceship;

    @Override
    public Consumer<RocketModel> myctmlib$bindRocketModel(float yaw) {
        if (modelSpaceshipObj != null) {
            IModelCustom original = modelSpaceshipObj;
            return model -> modelSpaceshipObj = model == null ? original : new RocketModelObj(model, yaw);
        }
        ModelBase original = modelSpaceship;
        return model -> modelSpaceship = model == null ? original : new RocketModelBase(model, yaw);
    }
}
