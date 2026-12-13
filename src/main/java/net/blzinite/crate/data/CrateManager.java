package net.blzinite.crate.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.blzinite.crate.CrateMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.Map;

public class CrateManager extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String DIRECTORY = "crates";

    private Map<Item, CrateDefinition> definitionsByInput = Map.of();

    public CrateManager() {
        super(GSON, DIRECTORY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<Item, CrateDefinition> newDefinitions = new HashMap<>();

        for (Map.Entry<ResourceLocation, JsonElement> entry : object.entrySet()) {
            ResourceLocation id = entry.getKey();
            CrateDefinition.CODEC.parse(
                    JsonOps.INSTANCE,
                    entry.getValue()
            ).resultOrPartial(error -> CrateMod.LOGGER.error("Failed to parse Crate definition {}: {}", id, error))
                    .ifPresent(definition -> {
                        for (Item input : definition.values().keySet()) {
                            CrateDefinition previous = newDefinitions.put(input, definition);
                            if (previous != null) {
                                throw new IllegalStateException("Duplicate definition for " + input);
                            }
                        }
                    });
        }
        definitionsByInput = Map.copyOf(newDefinitions);
    }

    public CrateTextures getTextures() {
        Map<Item, ResourceLocation> textures = new HashMap<>();
        definitionsByInput.forEach((item, definition) -> {
            if (item == definition.output()) textures.put(item, definition.fillTexture());
        });
        return new CrateTextures(textures);
    }

    public CrateDefinition getDefinition(Item item) {
        return definitionsByInput.get(item);
    }

    public boolean isValidInput(Item input) {
        return definitionsByInput.containsKey(input);
    }

    public int getValue(Item input) {
        CrateDefinition definition = definitionsByInput.get(input);
        if (definition == null) {
            return 0;
        }
        return definition.values().get(input);
    }
}
