package net.blzinite.crate.block;

import com.mojang.serialization.MapCodec;
import net.blzinite.crate.CrateMod;
import net.blzinite.crate.block.entity.CrateBlockEntity;
import net.blzinite.crate.data.CrateData;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CrateBlock extends BaseEntityBlock {
    public static final MapCodec<CrateBlock> CODEC = simpleCodec(CrateBlock::new);

    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, CrateFill.MAX_LEVEL);
    private static final VoxelShape[] SHAPES = buildShapes();

    public CrateBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FILL, 0));
    }

    private static VoxelShape[] buildShapes() {
        int lo = CrateFill.WALL;
        int hi = 16 - lo;
        VoxelShape walls = Shapes.or(
                box(0, 0, 0, 16, 16, lo), box(0, 0, hi, 16, 16, 16),
                box(0, 0, lo, lo, 16, hi), box(hi, 0, lo, 16, 16, hi));
        VoxelShape[] shapes = new VoxelShape[CrateFill.MAX_LEVEL + 1];
        for (int i = 0; i < shapes.length; ++i) {
            shapes[i] = Shapes.or(walls, box(0, 0, 0, 16, CrateFill.surface(i), 16));
        }
        return shapes;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        CrateData data = context.getItemInHand().get(CrateMod.CRATE_DATA);
        return defaultBlockState().setValue(FILL, data == null ? 0 : CrateFill.level(data.count()));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(FILL)];
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof ItemEntity drop) || !drop.isAlive()) return;

        double x = drop.getX() - pos.getX();
        double z = drop.getZ() - pos.getZ();
        double y = drop.getY() - pos.getY();
        double edge = CrateFill.WALL / 16.0;
        if (x < edge || x > 1 - edge || z < edge || z > 1 - edge
                || y < CrateFill.FLOOR / 16.0 || y >= 1) return;
        if (!(level.getBlockEntity(pos) instanceof CrateBlockEntity crate)) return;

        ItemStack stack = drop.getItem();
        int consumed = crate.insert(stack);
        if (consumed == 0) return;
        if (consumed == stack.getCount()) {
            drop.discard();
        } else {
            drop.setItem(stack.copyWithCount(stack.getCount() - consumed));
        }
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof CrateBlockEntity crate) {
            ItemStack extracted = crate.extract();
            if (extracted.isEmpty()) {
                return InteractionResult.PASS;
            }
            if (!player.addItem(extracted)) {
                player.drop(extracted, false);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.isClientSide) return ItemInteractionResult.sidedSuccess(true);
        if (level.getBlockEntity(pos) instanceof CrateBlockEntity crate) {
            int consumed = crate.insert(stack);
            if (consumed <= 0) return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
            stack.shrink(consumed);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrateBlockEntity(pos, state);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
        if (world.getBlockEntity(pos) instanceof CrateBlockEntity crate) {
            return Mth.floor(15f * crate.getCount() / CrateBlockEntity.CAPACITY);
        }
        return 0;
    }
}
