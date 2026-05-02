package org.kdvcs.imprint.compat.jei.multiblock;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record MultiblockCell(
        int x,
        int y,
        int z,
        ItemStack stack,
        boolean replaceable,
        List<ItemStack> alternatives,
        Component tooltip
) {
}