package org.kdvcs.imprint.block.component;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.imprint.blockentity.component.KnowledgeCrystalBlockEntity;
import org.kdvcs.imprint.init.ModBlockEntities;

public class KnowledgeCrystalBlock extends Block implements EntityBlock {

    private static final VoxelShape BASE = Block.box(
            2.0D, 0.0D, 2.0D,
            14.0D, 3.0D, 14.0D
    );

    private static final VoxelShape MAIN_CRYSTAL = Block.box(
            5.0D, 3.0D, 5.0D,
            11.0D, 15.0D, 11.0D
    );

    private static final VoxelShape WEST_CRYSTAL = Block.box(
            3.0D, 3.0D, 5.0D,
            7.0D, 11.0D, 10.0D
    );

    private static final VoxelShape EAST_CRYSTAL = Block.box(
            9.0D, 3.0D, 6.0D,
            13.0D, 10.0D, 11.0D
    );

    private static final VoxelShape NORTH_CRYSTAL = Block.box(
            5.0D, 3.0D, 2.0D,
            9.0D, 8.0D, 6.0D
    );

    private static final VoxelShape SOUTH_CRYSTAL = Block.box(
            6.0D, 3.0D, 10.0D,
            10.0D, 9.0D, 14.0D
    );

    private static final VoxelShape SHAPE = Shapes.join(
            Shapes.join(
                    Shapes.join(BASE, MAIN_CRYSTAL, BooleanOp.OR),
                    Shapes.join(WEST_CRYSTAL, EAST_CRYSTAL, BooleanOp.OR),
                    BooleanOp.OR
            ),
            Shapes.join(NORTH_CRYSTAL, SOUTH_CRYSTAL, BooleanOp.OR),
            BooleanOp.OR
    );

    private static final VoxelShape COLLISION_SHAPE = Shapes.join(
            BASE,
            MAIN_CRYSTAL,
            BooleanOp.OR
    );

    public KnowledgeCrystalBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(1.5F, 6.0F)
                .sound(SoundType.AMETHYST)
                .lightLevel(state -> 4)
                .noOcclusion()
                .requiresCorrectToolForDrops()
        );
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

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KnowledgeCrystalBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> blockEntityType
    ) {
        if (level.isClientSide) {
            return null;
        }

        return blockEntityType == ModBlockEntities.KNOWLEDGE_CRYSTAL_BE.get()
                ? (tickerLevel, pos, tickerState, blockEntity) ->
                KnowledgeCrystalBlockEntity.serverTick(
                        tickerLevel,
                        pos,
                        tickerState,
                        (KnowledgeCrystalBlockEntity) blockEntity
                )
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
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (level.getBlockEntity(pos) instanceof KnowledgeCrystalBlockEntity crystal
                && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(
                    crystal.getChargeText().copy().withStyle(ChatFormatting.LIGHT_PURPLE),
                    true
            );

            return InteractionResult.CONSUME;
        }

        return InteractionResult.PASS;
    }
}