package org.kdvcs.imprint.blockentity.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.imprint.init.ModBlockEntities;

public class FormedStructurePlaceholderBlockEntity extends BlockEntity {

    private BlockPos controllerPos;

    public FormedStructurePlaceholderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FORMED_STRUCTURE_PLACEHOLDER_BE.get(), pos, state);
    }

    public void setControllerPos(BlockPos controllerPos) {
        this.controllerPos = controllerPos.immutable();
        setChanged();
    }

    public BlockPos getControllerPos() {
        return controllerPos;
    }

    public void forwardUse(Player player) {
        if (level == null || controllerPos == null) {
            return;
        }

        BlockEntity controller = level.getBlockEntity(controllerPos);

        if (controller instanceof KnowledgeExtractorBlockEntity extractor) {
            extractor.onProxyUse(player);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        if (controllerPos != null) {
            tag.putLong("ControllerPos", controllerPos.asLong());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        if (tag.contains("ControllerPos")) {
            controllerPos = BlockPos.of(tag.getLong("ControllerPos"));
        }
    }
}