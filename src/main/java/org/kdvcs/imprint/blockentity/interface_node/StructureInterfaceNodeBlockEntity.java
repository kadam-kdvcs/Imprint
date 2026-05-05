package org.kdvcs.imprint.blockentity.interface_node;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import org.kdvcs.imprint.block.interface_node.StructureInterfaceNodeBlock;
import org.kdvcs.imprint.blockentity.base.AbstractMultiblockMachineBlockEntity;
import org.kdvcs.imprint.container.menu.StructureInterfaceNodeMenu;
import org.kdvcs.imprint.init.ModBlockEntities;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

public class StructureInterfaceNodeBlockEntity extends BlockEntity implements MenuProvider {

    @Nullable
    private BlockPos controllerPos = null;

    private InterfaceMode mode = InterfaceMode.INPUT;

    private final EnumMap<Direction, SideMode> sideModes = new EnumMap<>(Direction.class);

    private final EnumMap<Direction, LazyOptional<IItemHandler>> itemCaps = new EnumMap<>(Direction.class);
    private final EnumMap<Direction, LazyOptional<IFluidHandler>> fluidCaps = new EnumMap<>(Direction.class);

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index == 0) {
                return mode.ordinal();
            }

            int sideIndex = index - 1;

            if (sideIndex >= 0 && sideIndex < Direction.values().length) {
                Direction direction = Direction.values()[sideIndex];
                return getSideMode(direction).ordinal();
            }

            return 0;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                mode = value == 0 ? InterfaceMode.INPUT : InterfaceMode.OUTPUT;
                setChangedAndSync();
                return;
            }

            int sideIndex = index - 1;

            if (sideIndex >= 0 && sideIndex < Direction.values().length) {
                Direction direction = Direction.values()[sideIndex];
                SideMode[] values = SideMode.values();
                sideModes.put(direction, values[Math.floorMod(value, values.length)]);
                setChangedAndSync();
            }
        }

        @Override
        public int getCount() {
            return 1 + Direction.values().length;
        }
    };

    public StructureInterfaceNodeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STRUCTURE_INTERFACE_NODE_BE.get(), pos, state);

        for (Direction direction : Direction.values()) {
            sideModes.put(direction, SideMode.DISABLED);
            itemCaps.put(direction, LazyOptional.of(() -> new SidedItemHandler(direction)));
            fluidCaps.put(direction, LazyOptional.of(() -> new SidedFluidHandler(direction)));
        }
    }

    public static void serverTick(
            Level level,
            BlockPos pos,
            BlockState state,
            StructureInterfaceNodeBlockEntity node
    ) {
        if (level.isClientSide()) {
            return;
        }

        if (node.mode == InterfaceMode.OUTPUT) {
            node.pullAndPushItems();
            node.pullAndPushFluids();
        }
    }

    public InterfaceMode getMode() {
        return mode;
    }

    public SideMode getSideMode(Direction direction) {
        return sideModes.getOrDefault(direction, SideMode.DISABLED);
    }

    public void toggleMode() {
        mode = mode.next();
        setChangedAndSync();
    }

    public void cycleSideMode(Direction direction) {
        sideModes.put(direction, getSideMode(direction).next());
        setChangedAndSync();
    }

    public ContainerData getInterfaceData() {
        return data;
    }

    private AbstractMultiblockMachineBlockEntity findCore() {
        if (level == null) {
            return null;
        }

        if (controllerPos != null) {
            BlockEntity be = level.getBlockEntity(controllerPos);

            if (be instanceof AbstractMultiblockMachineBlockEntity core && core.isFormed()) {
                return core;
            }
        }

        for (Direction direction : Direction.values()) {
            BlockEntity be = level.getBlockEntity(worldPosition.relative(direction));

            if (be instanceof AbstractMultiblockMachineBlockEntity core && core.isFormed()) {
                return core;
            }
        }

        return null;
    }

    private void pullAndPushItems() {
        if (level == null) {
            return;
        }

        AbstractMultiblockMachineBlockEntity core = findCore();

        if (core == null) {
            return;
        }

        IItemHandler coreHandler = core.getMachineItemHandler();

        for (Direction direction : Direction.values()) {
            SideMode sideMode = getSideMode(direction);

            if (!sideMode.allowsItem()) {
                continue;
            }

            BlockEntity target = level.getBlockEntity(worldPosition.relative(direction));

            if (target == null) {
                continue;
            }

            Direction targetSide = direction.getOpposite();

            target.getCapability(ForgeCapabilities.ITEM_HANDLER, targetSide).ifPresent(targetHandler -> {
                for (int coreSlot = 0; coreSlot < coreHandler.getSlots(); coreSlot++) {
                    ItemStack simulatedExtract = coreHandler.extractItem(
                            coreSlot,
                            64,
                            true
                    );

                    if (simulatedExtract.isEmpty()) {
                        continue;
                    }

                    ItemStack remaining = ItemHandlerHelper.insertItem(
                            targetHandler,
                            simulatedExtract.copy(),
                            true
                    );

                    int accepted = simulatedExtract.getCount() - remaining.getCount();

                    if (accepted <= 0) {
                        continue;
                    }

                    ItemStack extracted = coreHandler.extractItem(
                            coreSlot,
                            accepted,
                            false
                    );

                    ItemHandlerHelper.insertItem(targetHandler, extracted, false);
                }
            });
        }
    }

    private void pullAndPushFluids() {
        if (level == null) {
            return;
        }

        AbstractMultiblockMachineBlockEntity core = findCore();

        if (core == null) {
            return;
        }

        LazyOptional<IFluidHandler> coreCap = core.getCapability(ForgeCapabilities.FLUID_HANDLER);

        coreCap.ifPresent(coreFluidHandler -> {
            for (Direction direction : Direction.values()) {
                SideMode sideMode = getSideMode(direction);

                if (!sideMode.allowsFluid()) {
                    continue;
                }

                BlockEntity target = level.getBlockEntity(worldPosition.relative(direction));

                if (target == null) {
                    continue;
                }

                Direction targetSide = direction.getOpposite();

                target.getCapability(ForgeCapabilities.FLUID_HANDLER, targetSide).ifPresent(targetFluidHandler -> {
                    for (int tank = 0; tank < coreFluidHandler.getTanks(); tank++) {
                        FluidStack simulatedDrain = coreFluidHandler.drain(
                                coreFluidHandler.getFluidInTank(tank),
                                IFluidHandler.FluidAction.SIMULATE
                        );

                        if (simulatedDrain.isEmpty()) {
                            continue;
                        }

                        int accepted = targetFluidHandler.fill(
                                simulatedDrain.copy(),
                                IFluidHandler.FluidAction.SIMULATE
                        );

                        if (accepted <= 0) {
                            continue;
                        }

                        FluidStack drained = coreFluidHandler.drain(
                                accepted,
                                IFluidHandler.FluidAction.EXECUTE
                        );

                        if (!drained.isEmpty()) {
                            targetFluidHandler.fill(
                                    drained,
                                    IFluidHandler.FluidAction.EXECUTE
                            );
                        }
                    }
                });
            }
        });
    }

    private ItemStack insertItemIntoCore(ItemStack stack, boolean simulate) {
        AbstractMultiblockMachineBlockEntity core = findCore();

        if (core == null) {
            return stack;
        }

        IItemHandler handler = core.getMachineItemHandler();
        ItemStack remaining = stack.copy();

        for (int slot = 0; slot < handler.getSlots(); slot++) {
            remaining = handler.insertItem(slot, remaining, simulate);

            if (remaining.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }

        return remaining;
    }

    private int fillFluidIntoCore(FluidStack stack, IFluidHandler.FluidAction action) {
        AbstractMultiblockMachineBlockEntity core = findCore();

        if (core == null) {
            return 0;
        }

        LazyOptional<IFluidHandler> cap = core.getCapability(ForgeCapabilities.FLUID_HANDLER);

        return cap.map(handler -> handler.fill(stack, action)).orElse(0);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.imprint.structure_interface_node");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new StructureInterfaceNodeMenu(id, inventory, this, data);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        Direction direction = side == null ? Direction.NORTH : side;

        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return itemCaps.get(direction).cast();
        }

        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            return fluidCaps.get(direction).cast();
        }

        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();

        for (LazyOptional<IItemHandler> cap : itemCaps.values()) {
            cap.invalidate();
        }

        for (LazyOptional<IFluidHandler> cap : fluidCaps.values()) {
            cap.invalidate();
        }
    }

    private void setChangedAndSync() {
        setChanged();

        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putString("InterfaceMode", mode.name());

        CompoundTag sidesTag = new CompoundTag();

        for (Map.Entry<Direction, SideMode> entry : sideModes.entrySet()) {
            sidesTag.putString(entry.getKey().getName(), entry.getValue().name());
        }

        tag.put("SideModes", sidesTag);

        if (controllerPos != null) {
            tag.putLong("ControllerPos", controllerPos.asLong());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        if (tag.contains("InterfaceMode")) {
            try {
                mode = InterfaceMode.valueOf(tag.getString("InterfaceMode"));
            } catch (IllegalArgumentException ignored) {
                mode = InterfaceMode.INPUT;
            }
        }

        if (tag.contains("SideModes")) {
            CompoundTag sidesTag = tag.getCompound("SideModes");

            for (Direction direction : Direction.values()) {
                if (!sidesTag.contains(direction.getName())) {
                    continue;
                }

                try {
                    sideModes.put(direction, SideMode.valueOf(sidesTag.getString(direction.getName())));
                } catch (IllegalArgumentException ignored) {
                    sideModes.put(direction, SideMode.DISABLED);
                }
            }
        }

        controllerPos = tag.contains("ControllerPos")
                ? BlockPos.of(tag.getLong("ControllerPos"))
                : null;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null) {
            load(pkt.getTag());
        }
    }

    private class SidedItemHandler implements IItemHandler {

        private final Direction side;

        private SidedItemHandler(Direction side) {
            this.side = side;
        }

        @Override
        public int getSlots() {
            AbstractMultiblockMachineBlockEntity core = findCore();
            return core == null ? 0 : core.getMachineItemHandler().getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            AbstractMultiblockMachineBlockEntity core = findCore();

            if (core == null) {
                return ItemStack.EMPTY;
            }

            return core.getMachineItemHandler().getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }

            if (mode != InterfaceMode.INPUT) {
                return stack;
            }

            if (!getSideMode(side).allowsItem()) {
                return stack;
            }

            return insertItemIntoCore(stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (mode != InterfaceMode.OUTPUT) {
                return ItemStack.EMPTY;
            }

            if (!getSideMode(side).allowsItem()) {
                return ItemStack.EMPTY;
            }

            AbstractMultiblockMachineBlockEntity core = findCore();

            if (core == null) {
                return ItemStack.EMPTY;
            }

            return core.getMachineItemHandler().extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            AbstractMultiblockMachineBlockEntity core = findCore();

            if (core == null) {
                return 0;
            }

            return core.getMachineItemHandler().getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return mode == InterfaceMode.INPUT && getSideMode(side).allowsItem();
        }
    }

    private class SidedFluidHandler implements IFluidHandler {

        private final Direction side;

        private SidedFluidHandler(Direction side) {
            this.side = side;
        }

        private IFluidHandler getCoreFluidHandler() {
            AbstractMultiblockMachineBlockEntity core = findCore();

            if (core == null) {
                return null;
            }

            return core.getCapability(ForgeCapabilities.FLUID_HANDLER)
                    .orElse(null);
        }

        @Override
        public int getTanks() {
            IFluidHandler handler = getCoreFluidHandler();
            return handler == null ? 0 : handler.getTanks();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            IFluidHandler handler = getCoreFluidHandler();
            return handler == null ? FluidStack.EMPTY : handler.getFluidInTank(tank);
        }

        @Override
        public int getTankCapacity(int tank) {
            IFluidHandler handler = getCoreFluidHandler();
            return handler == null ? 0 : handler.getTankCapacity(tank);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            if (!getSideMode(side).allowsFluid()) {
                return false;
            }

            IFluidHandler handler = getCoreFluidHandler();
            return handler != null && handler.isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return 0;
            }

            if (mode != InterfaceMode.INPUT) {
                return 0;
            }

            if (!getSideMode(side).allowsFluid()) {
                return 0;
            }

            IFluidHandler handler = getCoreFluidHandler();

            if (handler == null) {
                return 0;
            }

            return handler.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (mode != InterfaceMode.OUTPUT) {
                return FluidStack.EMPTY;
            }

            if (!getSideMode(side).allowsFluid()) {
                return FluidStack.EMPTY;
            }

            IFluidHandler handler = getCoreFluidHandler();

            if (handler == null) {
                return FluidStack.EMPTY;
            }

            return handler.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (mode != InterfaceMode.OUTPUT) {
                return FluidStack.EMPTY;
            }

            if (!getSideMode(side).allowsFluid()) {
                return FluidStack.EMPTY;
            }

            IFluidHandler handler = getCoreFluidHandler();

            if (handler == null) {
                return FluidStack.EMPTY;
            }

            return handler.drain(maxDrain, action);
        }
    }

    public boolean isTakenOverByFormedStructure() {
        AbstractMultiblockMachineBlockEntity core = findCore();
        return core != null && core.isFormed();
    }

    public void setControllerPos(BlockPos controllerPos) {
        this.controllerPos = controllerPos.immutable();

        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();

            if (state.hasProperty(StructureInterfaceNodeBlock.FORMED)
                    && !state.getValue(StructureInterfaceNodeBlock.FORMED)) {
                level.setBlock(
                        worldPosition,
                        state.setValue(StructureInterfaceNodeBlock.FORMED, true),
                        3
                );
            }
        }

        setChangedAndSync();
    }

    public void clearControllerPos() {
        this.controllerPos = null;

        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();

            if (state.hasProperty(StructureInterfaceNodeBlock.FORMED)
                    && state.getValue(StructureInterfaceNodeBlock.FORMED)) {
                level.setBlock(
                        worldPosition,
                        state.setValue(StructureInterfaceNodeBlock.FORMED, false),
                        3
                );
            }
        }

        setChangedAndSync();
    }

    @Nullable
    public BlockPos getControllerPos() {
        return controllerPos;
    }
}