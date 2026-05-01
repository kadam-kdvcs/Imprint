package org.kdvcs.imprint.container.menu.base;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.kdvcs.imprint.blockentity.base.AbstractMultiblockMachineBlockEntity;

public abstract class AbstractMachineMenu<T extends AbstractMultiblockMachineBlockEntity> extends AbstractContainerMenu {

    protected final T blockEntity;
    protected final Level level;
    protected final ContainerData data;

    protected final int machineSlotStart;
    protected final int machineSlotEnd;

    protected AbstractMachineMenu(
            MenuType<?> menuType,
            int id,
            Inventory playerInventory,
            BlockEntity blockEntity,
            ContainerData data
    ) {
        super(menuType, id);

        this.blockEntity = castBlockEntity(blockEntity);
        this.level = playerInventory.player.level();
        this.data = data;

        addPlayerInventory(playerInventory, getPlayerInventoryX(), getPlayerInventoryY());
        addPlayerHotbar(playerInventory, getPlayerHotbarX(), getPlayerHotbarY());

        this.machineSlotStart = this.slots.size();
        addMachineSlots(this.blockEntity.getMachineItemHandler());
        this.machineSlotEnd = this.slots.size();

        addDataSlots(data);
    }

    @SuppressWarnings("unchecked")
    private T castBlockEntity(BlockEntity blockEntity) {
        return (T) blockEntity;
    }

    protected abstract void addMachineSlots(IItemHandler handler);

    protected abstract Block getMachineBlock();

    protected int getPlayerInventoryX() {
        return 8;
    }

    protected int getPlayerInventoryY() {
        return 116;
    }

    protected int getPlayerHotbarX() {
        return 8;
    }

    protected int getPlayerHotbarY() {
        return 174;
    }

    public T getBlockEntity() {
        return blockEntity;
    }

    public boolean isFormed() {
        return data.get(0) == 1;
    }

    public boolean isWorking() {
        return data.get(1) == 1;
    }

    public boolean isCrafting() {
        return data.get(getProgressDataIndex()) > 0;
    }

    protected int getProgressDataIndex() {
        return 2;
    }

    protected int getMaxProgressDataIndex() {
        return 3;
    }

    public int getScaledProgress(int size) {
        int progress = data.get(getProgressDataIndex());
        int maxProgress = data.get(getMaxProgressDataIndex());

        return maxProgress != 0 && progress != 0
                ? progress * size / maxProgress
                : 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return isFormed()
                && stillValid(
                ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player,
                getMachineBlock()
        );
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);

        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        int playerSlotStart = 0;
        int playerSlotEnd = 36;

        if (index >= machineSlotStart && index < machineSlotEnd) {
            if (!moveItemStackTo(stack, playerSlotStart, playerSlotEnd, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index >= playerSlotStart && index < playerSlotEnd) {
            if (!moveItemToMachineSlots(stack)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        slot.onTake(player, stack);

        return copy;
    }

    protected boolean moveItemToMachineSlots(ItemStack stack) {
        return moveItemStackTo(stack, machineSlotStart, machineSlotEnd, false);
    }

    protected void addSlotItemHandler(IItemHandler handler, int slot, int x, int y) {
        this.addSlot(new SlotItemHandler(handler, slot, x, y));
    }

    private void addPlayerInventory(Inventory inv, int leftCol, int topRow) {
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(
                        inv,
                        col + row * 9 + 9,
                        leftCol + col * 18,
                        topRow + row * 18
                ));
            }
        }
    }

    private void addPlayerHotbar(Inventory inv, int leftCol, int topRow) {
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(
                    inv,
                    col,
                    leftCol + col * 18,
                    topRow
            ));
        }
    }

    public static BlockEntity getBlockEntityFromBuf(Inventory inventory, FriendlyByteBuf buf) {
        return inventory.player.level().getBlockEntity(buf.readBlockPos());
    }
}