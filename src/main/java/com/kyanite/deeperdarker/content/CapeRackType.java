package com.kyanite.deeperdarker.content;

import com.kyanite.deeperdarker.DeeperDarker;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

import java.util.Optional;

public record CapeRackType(ResourceLocation texture, Optional<Component> description) {
    public static final ResourceKey<Registry<CapeRackType>> RESOURCE_KEY = ResourceKey.createRegistryKey(DeeperDarker.id("cape_rack_type"));

    public static final Codec<CapeRackType> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("texture").forGetter(CapeRackType::texture),
            ExtraCodecs.COMPONENT.optionalFieldOf("description").forGetter(CapeRackType::description)
    ).apply(instance, CapeRackType::new));
    public static final Codec<Holder<CapeRackType>> CODEC = RegistryFileCodec.create(RESOURCE_KEY, DIRECT_CODEC);

    public static ResourceLocation texture(ResourceLocation id) {
        return id.withPrefix("entity/cape_rack/");
    }

    public static String description(ResourceLocation id) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(RESOURCE_KEY.location().getNamespace()).append('.').append(RESOURCE_KEY.location().getPath()).append('.');
        if (!id.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)) {
            stringBuilder.append(id.getNamespace()).append('.');
        }
        stringBuilder.append(id.getPath());
        return stringBuilder.toString();
    }

    public static ResourceLocation texture(ResourceKey<CapeRackType> key) {
        return texture(key.location());
    }

    public static String description(ResourceKey<CapeRackType> key) {
        return description(key.location());
    }

    public static CapeRackType of(ResourceLocation id) {
        return new CapeRackType(texture(id), Optional.of(Component.translatable(description(id))));
    }

    public static CapeRackType of(ResourceKey<CapeRackType> key) {
        return of(key.location());
    }
}
