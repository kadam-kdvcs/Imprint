package org.kdvcs.imprint.block.component;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.imprint.block.machine.base.AbstractMultiblockMachineBlock;
import org.kdvcs.imprint.blockentity.multiblock.altar_base.AltarBaseBlockEntity;
import org.kdvcs.imprint.init.ModBlockEntities;

public class AltarBaseBlock extends AbstractMultiblockMachineBlock {

    private static final VoxelShape BASE = box(
            2.0D, 0.0D, 2.0D,
            14.0D, 4.0D, 14.0D
    );

    private static final VoxelShape INNER_RING = box(
            3.0D, 4.0D, 3.0D,
            13.0D, 6.0D, 13.0D
    );

    private static final VoxelShape LAPIS_INLAY = box(
            5.0D, 6.0D, 5.0D,
            11.0D, 7.0D, 11.0D
    );

    private static final VoxelShape CORNER_SPIKE_1 = box(
            2.0D, 4.0D, 2.0D,
            4.0D, 9.0D, 4.0D
    );

    private static final VoxelShape CORNER_SPIKE_2 = box(
            12.0D, 4.0D, 2.0D,
            14.0D, 9.0D, 4.0D
    );

    private static final VoxelShape CORNER_SPIKE_3 = box(
            2.0D, 4.0D, 12.0D,
            4.0D, 9.0D, 14.0D
    );

    private static final VoxelShape CORNER_SPIKE_4 = box(
            12.0D, 4.0D, 12.0D,
            14.0D, 9.0D, 14.0D
    );

    private static final VoxelShape SHAPE = shapes(
            BASE,
            INNER_RING,
            LAPIS_INLAY,
            CORNER_SPIKE_1,
            CORNER_SPIKE_2,
            CORNER_SPIKE_3,
            CORNER_SPIKE_4
    );

    private static final VoxelShape COLLISION_SHAPE = shapes(
            BASE,
            INNER_RING,
            LAPIS_INLAY,
            CORNER_SPIKE_1,
            CORNER_SPIKE_2,
            CORNER_SPIKE_3,
            CORNER_SPIKE_4
    );

    public AltarBaseBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(3.5F, 9.0F)
                .sound(SoundType.DEEPSLATE)
                .lightLevel(state -> state.getValue(FORMED) ? 8 : 4)
                .noOcclusion()
                .requiresCorrectToolForDrops()
        );
    }

    private static VoxelShape shapes(VoxelShape first, VoxelShape... rest) {
        VoxelShape shape = first;

        for (VoxelShape voxelShape : rest) {
            shape = Shapes.or(shape, voxelShape);
        }

        return shape;
    }

    @Override
    protected boolean isCorrectBlockEntity(BlockEntityType<?> type) {
        return type == ModBlockEntities.ALTAR_BASE_BE.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AltarBaseBlockEntity(pos, state);
    }

    @Override
    protected Component getStructureMissingMessage() {
        return Component.translatable("message.imprint.altar_base.structure_missing");
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            net.minecraft.world.entity.player.Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof AltarBaseBlockEntity altar) {
            return altar.handlePlayerUse(player, hand);
        }

        return InteractionResult.PASS;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return COLLISION_SHAPE;
    }

    @Override
    public VoxelShape getOcclusionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos
    ) {
        return Shapes.empty();
    }

    @Override
    public boolean propagatesSkylightDown(
            BlockState state,
            BlockGetter level,
            BlockPos pos
    ) {
        return true;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context);
    }
}