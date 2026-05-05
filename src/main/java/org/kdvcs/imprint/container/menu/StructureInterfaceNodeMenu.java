package org.kdvcs.imprint.container.menu;

import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.kdvcs.imprint.blockentity.interface_node.StructureInterfaceNodeBlockEntity;
import org.kdvcs.imprint.init.ModMenuTypes;

public class StructureInterfaceNodeMenu extends AbstractContainerMenu {

    public static final int BUTTON_UP = 0;
    public static final int BUTTON_DOWN = 1;
    public static final int BUTTON_NORTH = 2;
    public static final int BUTTON_SOUTH = 3;
    public static final int BUTTON_WEST = 4;
    public static final int BUTTON_EAST = 5;

    private final StructureInterfaceNodeBlockEntity blockEntity;
    private final ContainerData data;

    public StructureInterfaceNodeMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(
                id,
                inventory,
                getBlockEntity(inventory, buf),
                new SimpleContainerData(7)
        );
    }

    public StructureInterfaceNodeMenu(
            int id,
            Inventory inventory,
            BlockEntity blockEntity,
            ContainerData data
    ) {
        super(ModMenuTypes.STRUCTURE_INTERFACE_NODE_MENU.get(), id);

        this.blockEntity = (StructureInterfaceNodeBlockEntity) blockEntity;
        this.data = data;

        addDataSlots(data);
        addPlayerInventory(inventory, 8, 116);
        addPlayerHotbar(inventory, 8, 174);
    }

    private static BlockEntity getBlockEntity(Inventory inventory, FriendlyByteBuf buf) {
        return inventory.player.level().getBlockEntity(buf.readBlockPos());
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (blockEntity.getLevel() == null || blockEntity.getLevel().isClientSide()) {
            return false;
        }

        Direction direction = buttonToDirection(id);

        if (direction == null) {
            return false;
        }

        blockEntity.cycleSideMode(direction);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int i) {
        return ItemStack.EMPTY;
    }

    private Direction buttonToDirection(int id) {
        return switch (id) {
            case BUTTON_UP -> Direction.UP;
            case BUTTON_DOWN -> Direction.DOWN;
            case BUTTON_NORTH -> Direction.NORTH;
            case BUTTON_SOUTH -> Direction.SOUTH;
            case BUTTON_WEST -> Direction.WEST;
            case BUTTON_EAST -> Direction.EAST;
            default -> null;
        };
    }

    public int getInterfaceModeOrdinal() {
        return data.get(0);
    }

    public int getSideModeOrdinal(Direction direction) {
        return data.get(1 + direction.ordinal());
    }

    public StructureInterfaceNodeBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public boolean stillValid(Player player) {
        return ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                .evaluate((level, pos) -> player.distanceToSqr(
                        pos.getX() + 0.5D,
                        pos.getY() + 0.5D,
                        pos.getZ() + 0.5D
                ) <= 64.0D, true);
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
}