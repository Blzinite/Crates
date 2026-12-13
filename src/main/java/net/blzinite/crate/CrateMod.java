package net.blzinite.crate;

import com.mojang.logging.LogUtils;
import net.blzinite.crate.block.CrateBlock;
import net.blzinite.crate.block.entity.CrateBlockEntity;
import net.blzinite.crate.data.CrateData;
import net.blzinite.crate.item.CrateBlockItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(CrateMod.MODID)
public class CrateMod {
    public static final String MODID = "crate";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredBlock<Block> CRATE = BLOCKS.register("crate", () -> new CrateBlock(
            BlockBehaviour.Properties.of().strength(1.0F).noOcclusion().sound(SoundType.WOOD)
    ));


    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrateBlockEntity>> CRATE_ENTITY =
            BLOCK_ENTITIES.register("crate", () -> BlockEntityType.Builder.of(CrateBlockEntity::new, CRATE.get()).build(null));


    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CrateData>> CRATE_DATA = DATA_COMPONENTS.register(
            "crate_data", () -> DataComponentType.<CrateData>builder().persistent(CrateData.CODEC).networkSynchronized(CrateData.STREAM_CODEC).build()
    );


    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredItem<Item> CRATE_ITEM = ITEMS.register(CRATE.getId().getPath(), () -> new CrateBlockItem(CRATE.get(), new Item.Properties()));


    public CrateMod(IEventBus modEventBus, ModContainer modContainer) {
        BLOCKS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
    }
}
