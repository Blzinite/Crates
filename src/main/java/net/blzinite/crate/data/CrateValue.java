package net.blzinite.crate.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.blzinite.crate.block.CrateFill;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

public record CrateValue(Item item, int count) {
    public static final Codec<CrateValue> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("id").forGetter(CrateValue::item),
            Codec.intRange(1, CrateFill.CAPACITY).fieldOf("count").forGetter(CrateValue::count)
    ).apply(instance, CrateValue::new));
}
