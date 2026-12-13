package net.blzinite.crate.block.entity;

import net.blzinite.crate.CrateManagerHolder;
import net.blzinite.crate.CrateMod;
import net.blzinite.crate.block.CrateBlock;
import net.blzinite.crate.block.CrateFill;
import net.blzinite.crate.data.CrateData;
import net.blzinite.crate.data.CrateDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

public class CrateBlockEntity extends BlockEntity {
    public static final int CAPACITY = CrateFill.CAPACITY;
    private final IItemHandler itemHandler = new IItemHandler() {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (slot != 0 || output == null || count <= 0) {
                return ItemStack.EMPTY;
            }
            return new ItemStack(output, Math.min(count, output.getDefaultMaxStackSize()));
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != 0) return stack;
            int consumed = insert(stack, simulate);
            if (consumed == 0) return stack;
            return consumed == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - consumed);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 0 || amount <= 0 || isEmpty()) return ItemStack.EMPTY;
            int extracted = Math.min(amount, Math.min(count, output.getDefaultMaxStackSize()));
            return simulate ? new ItemStack(output, extracted) : extract(extracted);
        }

        @Override
        public int getSlotLimit(int slot) {
            return output == null ? 64 : output.getDefaultMaxStackSize();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && canAccept(stack);
        }
    };

    private Item output;
    private int count;

    public CrateBlockEntity(BlockPos pos, BlockState state) {
        super(CrateMod.CRATE_ENTITY.get(), pos, state);
    }

    public boolean isEmpty() {
        return output == null || count <= 0;
    }

    public Item getOutput() {
        return output;
    }

    public int getCount() {
        return count;
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public boolean canAccept(ItemStack stack) {
        if (stack.isEmpty()) return false;
        CrateDefinition definition = CrateManagerHolder.get().getDefinition(stack.getItem());

        if (definition == null) return false;
        if (isEmpty()) return true;
        return getOutput() == definition.output();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide && getBlockState().getValue(CrateBlock.FILL) != CrateFill.level(count)) {
            notifyUpdate();
        }
    }

    private void notifyUpdate() {
        if (level == null || level.isClientSide) return;
        BlockState state = getBlockState();
        int previous = state.getValue(CrateBlock.FILL);
        int next = CrateFill.level(count);
        if (previous == next) {
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
            return;
        }
        BlockState updated = state.setValue(CrateBlock.FILL, next);
        if (next > previous) Block.pushEntitiesUp(state, updated, level, worldPosition);
        level.setBlockAndUpdate(worldPosition, updated);
    }

    public int insert(ItemStack stack) {
        return insert(stack, false);
    }

    private int insert(ItemStack stack, boolean simulate) {
        if (level == null || level.isClientSide || stack.isEmpty() || count >= CAPACITY) return 0;
        CrateDefinition definition = CrateManagerHolder.get().getDefinition(stack.getItem());
        if (definition == null || (!isEmpty() && output != definition.output())) return 0;
        int value = definition.values().get(stack.getItem());
        int consumed = Math.min((CAPACITY - count) / value, stack.getCount());
        if (simulate || consumed == 0) return consumed;

        output = definition.output();
        count += consumed * value;
        setChanged();
        notifyUpdate();
        return consumed;
    }

    public ItemStack extract(int amt) {
        if (isEmpty() || amt <= 0) return ItemStack.EMPTY;

        int amount = Math.min(count, amt);
        ItemStack out = new ItemStack(output, amount);
        count -= amount;

        if (count <= 0) {
            count = 0;
            output = null;
        }

        setChanged();
        notifyUpdate();

        return out;
    }

    public ItemStack extract() {
        return isEmpty() ? ItemStack.EMPTY : extract(output.getDefaultMaxStackSize());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.output != null) {
            tag.putString("output", BuiltInRegistries.ITEM.getKey(this.output).toString());
        }
        tag.putInt("count", count);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.output = null;
        this.count = tag.getInt("count");
        String outputId = tag.getString("output");
        if (!outputId.isEmpty()) {
            ResourceLocation id = ResourceLocation.tryParse(outputId);
            if (id != null) {
                this.output = BuiltInRegistries.ITEM.get(id);
            }
        }

        if (this.output == null || this.count <= 0) {
            this.output = null;
            this.count = 0;
        }
        this.count = Math.min(this.count, CAPACITY);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (output != null && count > 0) {
            components.set(CrateMod.CRATE_DATA, new CrateData(output, count));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput componentInput) {
        super.applyImplicitComponents(componentInput);
        CrateData data = componentInput.get(CrateMod.CRATE_DATA);
        if (data != null && data.count() > 0) {
            this.output = data.output();
            this.count = Math.min(data.count(), CAPACITY);
            notifyUpdate();
        }
    }
}
