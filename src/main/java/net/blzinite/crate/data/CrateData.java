package net.blzinite.crate.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.blzinite.crate.block.CrateFill;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;

public record CrateData(Item output, int count) {

    public static final Codec<CrateData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BuiltInRegistries.ITEM.byNameCodec().fieldOf("output").forGetter(CrateData::output),
                    Codec.intRange(0, CrateFill.CAPACITY).fieldOf("count").forGetter(CrateData::count)
            ).apply(instance, CrateData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, CrateData> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.registry(Registries.ITEM),
                    CrateData::output,

                    ByteBufCodecs.VAR_INT,
                    CrateData::count,

                    CrateData::new
            );
}
