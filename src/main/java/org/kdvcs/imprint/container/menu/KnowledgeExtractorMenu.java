package org.kdvcs.imprint.container.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.IItemHandler;
import org.kdvcs.imprint.blockentity.multiblock.KnowledgeExtractorBlockEntity;
import org.kdvcs.imprint.container.menu.base.AbstractMachineMenu;
import org.kdvcs.imprint.init.ModBlocks;
import org.kdvcs.imprint.init.ModMenuTypes;

public class KnowledgeExtractorMenu extends AbstractMachineMenu<KnowledgeExtractorBlockEntity> {

    private static final int INPUT = 0;
    private static final int OUTPUT = 1;

    public KnowledgeExtractorMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, getBlockEntityFromBuf(inv, buf), new SimpleContainerData(6));
    }

    public KnowledgeExtractorMenu(int id, Inventory inv, BlockEntity entity, ContainerData data) {
        super(ModMenuTypes.KNOWLEDGE_EXTRACTOR_MENU.get(), id, inv, entity, data);
    }

    @Override
    protected void addMachineSlots(IItemHandler handler) {
        addSlotItemHandler(handler, INPUT, 30, 39);
        addSlotItemHandler(handler, OUTPUT, 130, 39);
    }

    @Override
    protected Block getMachineBlock() {
        return ModBlocks.KNOWLEDGE_EXTRACTOR.get();
    }

    @Override
    protected int getPlayerInventoryY() {
        return 102;
    }

    @Override
    protected int getPlayerHotbarY() {
        return 160;
    }

    @Override
    protected boolean moveItemToMachineSlots(ItemStack stack) {
        int inputAbs = machineSlotStart + INPUT;

        return moveItemStackTo(stack, inputAbs, inputAbs + 1, false);
    }

    @Override
    public boolean isCrafting() {
        return data.get(2) > 0;
    }

    public int getScaledProgress() {
        return getScaledProgress(61);
    }

    public int getExperienceAmount() {
        return data.get(4);
    }

    public int getExperienceCapacity() {
        return 32000;
    }

    public int getScaledExperienceWidth(int width) {
        int amount = getExperienceAmount();
        int capacity = getExperienceCapacity();

        return capacity > 0 && amount > 0
                ? amount * width / capacity
                : 0;
    }

    public int getAcceleratorCount() {
        return data.get(5);
    }
}