package org.kdvcs.imprint.container.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.kdvcs.imprint.blockentity.component.KnowledgeCrystalBlockEntity;
import org.kdvcs.imprint.init.ModMenuTypes;

public class KnowledgeCrystalMenu extends AbstractContainerMenu {

    private final KnowledgeCrystalBlockEntity blockEntity;
    private final ContainerData data;

    public KnowledgeCrystalMenu(int id, Inventory inventory, FriendlyByteBuf extraData) {
        this(id, inventory, inventory.player.level().getBlockEntity(extraData.readBlockPos()));
    }

    public KnowledgeCrystalMenu(int id, Inventory inventory, BlockEntity blockEntity) {
        super(ModMenuTypes.KNOWLEDGE_CRYSTAL_MENU.get(), id);

        if (!(blockEntity instanceof KnowledgeCrystalBlockEntity crystal)) {
            throw new IllegalStateException("Invalid block entity for KnowledgeCrystalMenu");
        }

        this.blockEntity = crystal;
        this.data = crystal.getContainerData();

        addDataSlots(this.data);
    }

    public int getCharge() {
        return data.get(0);
    }

    public int getMaxCharge() {
        return data.get(1);
    }

    public int getRecoveryThreshold() {
        return data.get(2);
    }

    public boolean isRepairing() {
        return data.get(3) != 0;
    }

    public boolean isSupplying() {
        return data.get(4) != 0;
    }

    public KnowledgeCrystalBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(
                blockEntity.getBlockPos().getX() + 0.5D,
                blockEntity.getBlockPos().getY() + 0.5D,
                blockEntity.getBlockPos().getZ() + 0.5D
        ) <= 64.0D;
    }
}