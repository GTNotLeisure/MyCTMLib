package com.github.wohaopa.MyCTMLib.mixins.early.minecraft;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.data.IMetadataSerializer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = Minecraft.class, remap = true)
public interface AccessorMinecraft {

    @Accessor(value = "metadataSerializer_", remap = true)
    IMetadataSerializer getMetadataSerializer();

    @Accessor(value = "defaultResourcePacks", remap = true)
    List<IResourcePack> myctmlib$getDefaultResourcePacks();
}
