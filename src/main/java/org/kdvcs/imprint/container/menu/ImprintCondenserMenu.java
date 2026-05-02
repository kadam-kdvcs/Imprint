package org.kdvcs.imprint.container.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.IItemHandler;
import org.kdvcs.imprint.blockentity.multiblock.ImprintCondenserBlockEntity;
import org.kdvcs.imprint.container.menu.base.AbstractMachineMenu;
import org.kdvcs.imprint.init.ModBlocks;
import org.kdvcs.imprint.init.ModMenuTypes;

public class ImprintCondenserMenu extends AbstractMachineMenu<ImprintCondenserBlockEntity> {

    private static final int IN_1 = 0;
    private static final int IN_2 = 1;
    private static final int OUT = 2;

    public ImprintCondenserMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, getBlockEntityFromBuf(inv, buf), new SimpleContainerData(5));
    }

    public ImprintCondenserMenu(int id, Inventory inv, BlockEntity entity, ContainerData data) {
        super(ModMenuTypes.IMPRINT_CONDENSER_MENU.get(), id, inv, entity, data);
    }

    public int getAcceleratorCount() {
        return data.get(4);
    }

    @Override
    protected void addMachineSlots(IItemHandler handler) {
        addSlotItemHandler(handler, IN_1, 35, 70);
        addSlotItemHandler(handler, IN_2, 80, 31);
        addSlotItemHandler(handler, OUT, 125, 70);
    }

    @Override
    protected Block getMachineBlock() {
        return ModBlocks.IMPRINT_CONDENSER.get();
    }

    @Override
    protected boolean moveItemToMachineSlots(ItemStack stack) {
        int in1Abs = machineSlotStart + IN_1;
        int in2Abs = machineSlotStart + IN_2;

        if (!moveItemStackTo(stack, in1Abs, in1Abs + 1, false)) {
            return moveItemStackTo(stack, in2Abs, in2Abs + 1, false);
        }

        return true;
    }

    public int getScaledProgress() {
        return getScaledProgress(48);
    }
}