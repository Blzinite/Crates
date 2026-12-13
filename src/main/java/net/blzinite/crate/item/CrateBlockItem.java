package net.blzinite.crate.item;

import net.blzinite.crate.CrateManagerHolder;
import net.blzinite.crate.block.CrateFill;
import net.blzinite.crate.data.CrateData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

import static net.blzinite.crate.CrateMod.CRATE_DATA;

public class CrateBlockItem extends BlockItem {
    public CrateBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        CrateData data = stack.get(CRATE_DATA);
        if (data == null || data.count() <= 0) return super.getName(stack);
        return Component.translatable("block.crate.crate.filled", data.output().getDefaultInstance().getHoverName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        CrateData data = stack.get(CRATE_DATA);
        if (data != null && data.count() > 0) {
            tooltipComponents.add(
                    Component.translatable(
                            "container.shulkerBox.itemCount",
                            data.output().getDefaultInstance().getHoverName(), data.count()
                    ).withStyle(ChatFormatting.DARK_GRAY)
            );
        }
    }

    private int getInsertAmount(ItemStack crate, ItemStack input) {
        if (input.isEmpty()) return 0;

        var definition = CrateManagerHolder.get().getDefinition(input.getItem());
        if (definition == null) return 0;

        CrateData data = crate.get(CRATE_DATA);

        if (data != null && data.output() != definition.output())
            return 0;

        int count = data == null ? 0 : data.count();
        int value = definition.values().get(input.getItem());

        if (value <= 0) return 0;

        return Math.min(input.getCount(), Math.max(0, CrateFill.CAPACITY - count) / value);
    }

    private void insert(ItemStack crate, ItemStack input) {
        if (input.isEmpty()) return;

        var definition = CrateManagerHolder.get().getDefinition(input.getItem());
        CrateData data = crate.get(CRATE_DATA);

        int count = data == null ? 0 : data.count();
        int value = definition.values().get(input.getItem());

        crate.set(CRATE_DATA, new CrateData(definition.output(), count + input.getCount() * value));
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY || stack.getCount() != 1)
            return false;

        if (!slot.hasItem()) {
            CrateData data = stack.get(CRATE_DATA);
            if (data == null || data.count() <= 0) return false;

            ItemStack output = new ItemStack(data.output());
            int amount = Math.min(data.count(), output.getMaxStackSize());
            output.setCount(amount);

            ItemStack leftover = slot.safeInsert(output);
            int extracted = amount - leftover.getCount();

            if (extracted <= 0) return true;

            int remaining = data.count() - extracted;

            if (remaining <= 0)
                stack.remove(CRATE_DATA);
            else
                stack.set(CRATE_DATA, new CrateData(data.output(), remaining));

            return true;
        }

        if (!slot.mayPickup(player)) return false;

        int amount = getInsertAmount(stack, slot.getItem());
        if (amount <= 0) return false;

        ItemStack taken = slot.safeTake(amount, amount, player);
        insert(stack, taken);
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY || stack.getCount() != 1)
            return false;

        if (!slot.allowModification(player)) return false;

        if (other.isEmpty()) {
            CrateData data = stack.get(CRATE_DATA);
            if (data == null || data.count() <= 0) return false;

            int amount = Math.min(data.count(), data.output().getDefaultMaxStackSize());
            int remaining = data.count() - amount;

            if (!access.set(new ItemStack(data.output(), amount)))
                return false;

            if (remaining <= 0)
                stack.remove(CRATE_DATA);
            else
                stack.set(CRATE_DATA, new CrateData(data.output(), remaining));

            slot.setChanged();
            return true;
        }

        int amount = getInsertAmount(stack, other);
        if (amount <= 0) return false;

        ItemStack crate = stack.copy();
        insert(crate, other.copyWithCount(amount));

        if (!slot.mayPlace(crate)) return false;

        slot.set(crate);
        other.shrink(amount);
        return true;
    }
}
