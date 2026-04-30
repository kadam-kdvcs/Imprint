package org.kdvcs.imprint.container.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.kdvcs.imprint.blockentity.ImprintCondenserBlockEntity;
import org.kdvcs.imprint.init.ModBlocks;
import org.kdvcs.imprint.init.ModMenuTypes;

public class ImprintCondenserMenu extends AbstractContainerMenu {
    public final ImprintCondenserBlockEntity blockEntity;

    private final Level level;
    private final ContainerData data;

    public ImprintCondenserMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv,
                inv.player.level().getBlockEntity(buf.readBlockPos()),
                new SimpleContainerData(3));
    }

    public ImprintCondenserMenu(int id, Inventory inv, BlockEntity entity, ContainerData data) {

        super(ModMenuTypes.IMPRINT_CONDENSER_MENU.get(), id);

        this.blockEntity = (ImprintCondenserBlockEntity) entity;
        this.level = inv.player.level();
        this.data = data;

        addPlayerInventory(inv, 8, 116);
        addPlayerHotbar(inv, 8, 174);
        this.addMachineSlots(blockEntity.getItemHandler());

        addDataSlots(data);
    }

    private void addMachineSlots(IItemHandler handler) {
        this.addSlot(new SlotItemHandler(handler, IN_1, 35, 70));
        this.addSlot(new SlotItemHandler(handler, IN_2, 80, 31));
        this.addSlot(new SlotItemHandler(handler, OUT, 125, 70));
    }

    public boolean isFormed() {
        return this.data.get(0) == 1;
    }

    private static final int IN_1 = 0;
    private static final int IN_2 = 1;
    private static final int OUT = 2;

    private static final int PLAYER_INV_START = 0;
    private static final int PLAYER_INV_END = 27;

    private static final int HOTBAR_START = 27;
    private static final int HOTBAR_END = 36;

    private static final int TE_START = 36;
    private static final int TE_END = 39;

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);

        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        final int IN_1_ABS = TE_START + IN_1;          // 36
        final int IN_2_ABS = TE_START + IN_2;   // 37
        final int OUT_ABS = TE_START + OUT;          // 38

        if (index >= TE_START && index < TE_END) {
            if (!this.moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)) {
                if (!this.moveItemStackTo(stack, PLAYER_INV_START, PLAYER_INV_END, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }

        else if (index >= PLAYER_INV_START && index < HOTBAR_END) {
            if (!this.moveItemStackTo(stack, IN_1_ABS, IN_1_ABS + 1, false)) {
                if (!this.moveItemStackTo(stack, IN_2_ABS, IN_2_ABS + 1, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }

        else {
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

    public boolean isCrafting() {
        return this.data.get(1) > 0;
    }

    public int getScaledProgress() {
        int progress = this.data.get(1);
        int maxProgress = this.data.get(2);
        int progressArrowSize = 48;

        return maxProgress != 0 && progress != 0
                ? progress * progressArrowSize / maxProgress
                : 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.data.get(0) == 1
                && stillValid(
                ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player,
                ModBlocks.IMPRINT_CONDENSER.get()
        );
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

    public ImprintCondenserBlockEntity getBlockEntity() {
        return this.blockEntity;
    }
}