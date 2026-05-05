package org.kdvcs.imprint.blockentity.base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.IItemHandler;
import org.kdvcs.imprint.block.machine.base.AbstractMultiblockMachineBlock;
import org.kdvcs.imprint.init.ModBlocks;

import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

public abstract class AbstractMultiblockMachineBlockEntity extends BlockEntity {

    protected boolean formed = false;
    protected boolean working = false;
    protected int acceleratorCount = 0;

    private int checkTimer = 0;

    protected AbstractMultiblockMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected int getMaxAcceleratorCount() {
        return 0;
    }

    protected boolean isAcceleratorSlot(BlockPos offset, Block expectedBlock) {
        return false;
    }

    protected void scanAccelerators() {
        acceleratorCount = 0;

        if (level == null) {
            return;
        }

        for (var entry : getMultiblockStructure().blocks().entrySet()) {
            BlockPos offset = entry.getKey();
            Block expectedBlock = entry.getValue();

            if (!isAcceleratorSlot(offset, expectedBlock)) {
                continue;
            }

            BlockPos pos = worldPosition.offset(rotateOffset(offset));
            BlockState state = level.getBlockState(pos);

            if (state.is(ModBlocks.ACCELERATOR.get())) {
                acceleratorCount++;
            }
        }

        acceleratorCount = Math.min(acceleratorCount, getMaxAcceleratorCount());
    }

    protected int getAcceleratedProgressStep() {
        return 1 + Math.min(acceleratorCount, getMaxAcceleratorCount());
    }

    public int getAcceleratorCount() {
        return acceleratorCount;
    }

    protected abstract MultiblockStructure getMultiblockStructure();

    protected abstract void serverTickWhenFormed();

    protected void onStructureFormed() {
    }

    protected void onStructureBroken() {
    }

    protected void onWorkingStateChanged(boolean working) {
    }

    protected int getStructureCheckInterval() {
        return 20;
    }

    public void tick() {
        if (level == null || level.isClientSide()) {
            return;
        }

        checkTimer++;

        if (checkTimer >= getStructureCheckInterval()) {
            checkTimer = 0;
            refreshFormedState();
        }

        if (!formed) {
            setWorking(false);
            onIdleBecauseStructureMissing();
            return;
        }

        serverTickWhenFormed();
    }

    protected void onIdleBecauseStructureMissing() {
    }

    public boolean refreshFormedState() {
        if (level == null || level.isClientSide()) {
            return formed;
        }

        boolean valid = checkStructure().valid();

        if (formed != valid) {
            formed = valid;
            syncBlockState();

            if (valid) {
                onStructureFormed();
            } else {
                setWorking(false);
                onStructureBroken();
            }

            setChanged();
        }

        return formed;
    }

    public MultiblockCheckResult checkStructure() {
        if (level == null) {
            return new MultiblockCheckResult(false, BlockPos.ZERO, null, null);
        }

        return getMultiblockStructure().check(
                level,
                worldPosition,
                getFacing()
        );
    }

    public BlockPos rotateOffset(BlockPos offset) {
        return getMultiblockStructure().rotateOffset(offset, getFacing());
    }

    protected Direction getFacing() {
        BlockState state = getBlockState();

        if (state.hasProperty(AbstractMultiblockMachineBlock.FACING)) {
            return state.getValue(AbstractMultiblockMachineBlock.FACING);
        }

        return Direction.NORTH;
    }

    protected void syncBlockState() {
        if (level == null || level.isClientSide()) {
            return;
        }

        BlockState state = getBlockState();

        if (state.hasProperty(AbstractMultiblockMachineBlock.FORMED)) {
            state = state.setValue(AbstractMultiblockMachineBlock.FORMED, formed);
        }

        if (state.hasProperty(AbstractMultiblockMachineBlock.WORKING)) {
            state = state.setValue(AbstractMultiblockMachineBlock.WORKING, formed && working);
        }

        level.setBlock(worldPosition, state, 3);
    }

    public void setWorking(boolean value) {
        if (level == null || level.isClientSide()) {
            return;
        }

        boolean newValue = formed && value;

        if (working == newValue) {
            return;
        }

        working = newValue;
        syncBlockState();
        onWorkingStateChanged(working);
        setChanged();
    }

    public boolean isFormed() {
        return formed;
    }

    public boolean isWorking() {
        return working;
    }

    @Override
    public AABB getRenderBoundingBox() {
        return getMultiblockStructure().createRenderBoundingBox(worldPosition);
    }

    public abstract IItemHandler getMachineItemHandler();

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putBoolean("formed", formed);
        tag.putBoolean("working", working);
        tag.putInt("AcceleratorCount", acceleratorCount);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        if (tag.contains("formed")) {
            formed = tag.getBoolean("formed");
        }

        if (tag.contains("working")) {
            working = tag.getBoolean("working");
        }

        if (tag.contains("AcceleratorCount")) {
            acceleratorCount = tag.getInt("AcceleratorCount");
        }
    }

    public ContainerData createBasicContainerData() {
        return new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> formed ? 1 : 0;
                    case 1 -> working ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> formed = value != 0;
                    case 1 -> working = value != 0;
                }
            }

            @Override
            public int getCount() {
                return 2;
            }
        };
    }
}