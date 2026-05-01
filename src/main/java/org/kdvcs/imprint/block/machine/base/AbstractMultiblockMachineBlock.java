package org.kdvcs.imprint.block.machine.base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.imprint.blockentity.base.AbstractMultiblockMachineBlockEntity;

public abstract class AbstractMultiblockMachineBlock extends HorizontalDirectionalBlock implements EntityBlock {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    public static final BooleanProperty WORKING = BooleanProperty.create("working");

    protected AbstractMultiblockMachineBlock(Properties properties) {
        super(properties);

        this.registerDefaultState(
                this.stateDefinition.any()
                        .setValue(FACING, Direction.NORTH)
                        .setValue(FORMED, false)
                        .setValue(WORKING, false)
        );
    }

    protected abstract boolean isCorrectBlockEntity(BlockEntityType<?> type);

    protected Component getStructureMissingMessage() {
        return Component.literal("§c结构尚未成型，无法打开。");
    }

    protected void onMachineRemoved(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(FORMED, false)
                .setValue(WORKING, false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING, FORMED, WORKING);
    }

    @Override
    public void onRemove(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (oldState.getBlock() != newState.getBlock()) {
            onMachineRemoved(oldState, level, pos, newState, isMoving);
        }

        super.onRemove(oldState, level, pos, newState, isMoving);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        return isCorrectBlockEntity(type)
                ? (lvl, p, st, be) -> {
            if (be instanceof AbstractMultiblockMachineBlockEntity machine) {
                machine.tick();
            }
        }
                : null;
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        if (!level.isClientSide()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof AbstractMultiblockMachineBlockEntity machine
                    && blockEntity instanceof MenuProvider menuProvider) {

                if (!machine.refreshFormedState()) {
                    player.displayClientMessage(getStructureMissingMessage(), true);
                    return InteractionResult.CONSUME;
                }

                if (player instanceof ServerPlayer serverPlayer) {
                    NetworkHooks.openScreen(serverPlayer, menuProvider, pos);
                }
            } else {
                throw new IllegalStateException("Missing multiblock machine container!");
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}