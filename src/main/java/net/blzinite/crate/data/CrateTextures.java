package net.blzinite.crate.data;

import net.blzinite.crate.CrateMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.Map;

public record CrateTextures(Map<Item, ResourceLocation> textures) implements CustomPacketPayload {
    public static final Type<CrateTextures> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CrateMod.MODID, "textures"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CrateTextures> CODEC = ByteBufCodecs.<RegistryFriendlyByteBuf, Item, ResourceLocation, Map<Item, ResourceLocation>>map(HashMap::new, ByteBufCodecs.registry(Registries.ITEM), ResourceLocation.STREAM_CODEC).map(CrateTextures::new, CrateTextures::textures);

    public CrateTextures {
        textures = Map.copyOf(textures);
    }

    @Override
    public Type<CrateTextures> type() {
        return TYPE;
    }
}
