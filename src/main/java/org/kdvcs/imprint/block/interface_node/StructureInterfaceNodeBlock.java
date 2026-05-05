package org.kdvcs.imprint.block.interface_node;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.kdvcs.imprint.blockentity.interface_node.StructureInterfaceNodeBlockEntity;
import org.kdvcs.imprint.init.ModBlockEntities;
import org.kdvcs.imprint.init.ModItems;

import javax.annotation.Nullable;

public class StructureInterfaceNodeBlock extends BaseEntityBlock {

    public static final BooleanProperty FORMED = BooleanProperty.create("formed");

    public StructureInterfaceNodeBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(2f)
                .requiresCorrectToolForDrops());

        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FORMED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FORMED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StructureInterfaceNodeBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return state.getValue(FORMED) ? RenderShape.INVISIBLE : RenderShape.MODEL;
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
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity be = level.getBlockEntity(pos);

        if (!(be instanceof StructureInterfaceNodeBlockEntity node)) {
            return InteractionResult.CONSUME;
        }

        ItemStack held = player.getItemInHand(hand);

        if (player.isShiftKeyDown() && held.is(ModItems.INSIGHT_WAND.get())) {
            node.toggleMode();

            player.displayClientMessage(
                    Component.translatable(
                            "message.imprint.structure_interface.mode",
                            node.getMode().name()
                    ),
                    true
            );

            return InteractionResult.CONSUME;
        }

        if (player instanceof ServerPlayer serverPlayer && be instanceof MenuProvider provider) {
            NetworkHooks.openScreen(serverPlayer, provider, pos);
        }

        return InteractionResult.CONSUME;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        return level.isClientSide()
                ? null
                : createTickerHelper(
                type,
                ModBlockEntities.STRUCTURE_INTERFACE_NODE_BE.get(),
                StructureInterfaceNodeBlockEntity::serverTick
        );
    }
}