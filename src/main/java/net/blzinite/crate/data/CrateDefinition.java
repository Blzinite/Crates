package net.blzinite.crate.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record CrateDefinition(Map<Item, Integer> values, Item output, ResourceLocation fillTexture) {
    private record RawDefinition(List<CrateValue> values, Item output, ResourceLocation fillTexture) { }

    private static final Codec<RawDefinition> RAW_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            CrateValue.CODEC.listOf().optionalFieldOf("values", List.of()).forGetter(RawDefinition::values),
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("output").forGetter(RawDefinition::output),
            ResourceLocation.CODEC.fieldOf("fill_texture").forGetter(RawDefinition::fillTexture)
    ).apply(instance, RawDefinition::new));

    public static final Codec<CrateDefinition> CODEC = RAW_CODEC.flatXmap(
            CrateDefinition::fromRaw,
            CrateDefinition::toRaw
    );

    private static DataResult<CrateDefinition> fromRaw(RawDefinition raw) {
        Map<Item, Integer> values = new HashMap<>();

        // Every output is implicitly a valid input with worth of 1 unit
        values.put(raw.output(), 1);

        for (CrateValue value : raw.values()) {
            if (values.containsKey(value.item())) {
                return DataResult.error(() -> "Duplicate crate input item: " + BuiltInRegistries.ITEM.getKey(value.item()));
            }
            values.put(value.item(), value.count());
        }

        return DataResult.success(new CrateDefinition(Map.copyOf(values), raw.output(), raw.fillTexture()));
    }

    private static DataResult<RawDefinition> toRaw(CrateDefinition definition) {
        List<CrateValue> values = definition.values().entrySet().stream()
                .filter(entry -> !entry.getKey().equals(definition.output()))
                .map(entry -> new CrateValue(
                        entry.getKey(),
                        entry.getValue()
                ))
                .toList();

        return DataResult.success(new RawDefinition(values, definition.output(), definition.fillTexture()));
    }
}
