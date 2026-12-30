package com.github.wohaopa.myCtmLib.mixins.late.galaxySpace;

import java.util.function.Consumer;

import net.minecraftforge.client.model.IModelCustom;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

import com.github.wohaopa.myCtmLib.compat.galacticraft.IRocketModelBinding;
import com.github.wohaopa.myCtmLib.compat.galacticraft.RocketModel;
import com.github.wohaopa.myCtmLib.compat.galacticraft.RocketModelObj;

import galaxyspace.core.render.entity.RenderRocket;
import galaxyspace.core.render.item.ItemRendererRocket;

@Mixin(value = { RenderRocket.class, ItemRendererRocket.class }, remap = false)
public abstract class MixinGalaxySpaceRocketRenderer implements IRocketModelBinding {

    @Shadow(remap = false)
    @Final
    @Mutable
    private IModelCustom model;

    @Override
    public Consumer<RocketModel> myctmlib$bindRocketModel(float yaw) {
        IModelCustom original = model;
        return replacement -> model = replacement == null ? original : new RocketModelObj(replacement, yaw);
    }
}
