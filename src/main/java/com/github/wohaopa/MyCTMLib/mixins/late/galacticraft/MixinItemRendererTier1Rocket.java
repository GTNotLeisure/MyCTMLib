package com.github.wohaopa.MyCTMLib.mixins.late.galacticraft;

import java.util.function.Consumer;

import net.minecraft.client.model.ModelBase;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

import com.github.wohaopa.MyCTMLib.compat.galacticraft.IRocketModelBinding;
import com.github.wohaopa.MyCTMLib.compat.galacticraft.RocketModel;
import com.github.wohaopa.MyCTMLib.compat.galacticraft.RocketModelBase;

import micdoodle8.mods.galacticraft.core.client.render.item.ItemRendererTier1Rocket;

@Mixin(value = ItemRendererTier1Rocket.class, remap = false)
public abstract class MixinItemRendererTier1Rocket implements IRocketModelBinding {

    @Shadow
    @Final
    @Mutable
    protected ModelBase modelSpaceship;

    @Override
    public Consumer<RocketModel> myctmlib$bindRocketModel(float yaw) {
        ModelBase original = modelSpaceship;
        return model -> modelSpaceship = model == null ? original : new RocketModelBase(model, yaw);
    }
}
