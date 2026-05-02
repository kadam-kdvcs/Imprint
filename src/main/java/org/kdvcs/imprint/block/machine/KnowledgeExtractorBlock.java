package org.kdvcs.imprint.block.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.imprint.block.machine.base.AbstractMultiblockMachineBlock;
import org.kdvcs.imprint.blockentity.multiblock.KnowledgeExtractorBlockEntity;
import org.kdvcs.imprint.init.ModBlockEntities;

public class KnowledgeExtractorBlock extends AbstractMultiblockMachineBlock {

    public KnowledgeExtractorBlock() {
        super(Properties.of()
                .strength(3.5f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .lightLevel(state -> state.getValue(WORKING) ? 15 : 0));
    }

    @Override
    protected boolean isCorrectBlockEntity(BlockEntityType<?> type) {
        return type == ModBlockEntities.KNOWLEDGE_EXTRACTOR_BE.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KnowledgeExtractorBlockEntity(pos, state);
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

            if (blockEntity instanceof KnowledgeExtractorBlockEntity extractor) {
                extractor.onProxyUse(player);
                return InteractionResult.CONSUME;
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected void onMachineRemoved(
            BlockState oldState,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean isMoving
    ) {
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof KnowledgeExtractorBlockEntity extractor) {
            extractor.drops();

            if (extractor.isFormed()) {
                extractor.restoreStructureOnRemoved();
            }
        }
    }
}