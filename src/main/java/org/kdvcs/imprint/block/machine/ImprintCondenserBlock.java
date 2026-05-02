package org.kdvcs.imprint.block.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.imprint.block.machine.base.AbstractMultiblockMachineBlock;
import org.kdvcs.imprint.blockentity.multiblock.ImprintCondenserBlockEntity;
import org.kdvcs.imprint.init.ModBlockEntities;

public class ImprintCondenserBlock extends AbstractMultiblockMachineBlock {

    public ImprintCondenserBlock() {
        super(Properties.of()
                .strength(4f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .lightLevel(state -> state.getValue(FORMED) ? 15 : 0));
    }

    @Override
    protected boolean isCorrectBlockEntity(BlockEntityType<?> type) {
        return type == ModBlockEntities.IMPRINT_CONDENSER_BE.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ImprintCondenserBlockEntity(pos, state);
    }

    @Override
    protected void onMachineRemoved(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof ImprintCondenserBlockEntity condenser) {
            condenser.drops();
            condenser.removeStructureLights();
        }
    }
}