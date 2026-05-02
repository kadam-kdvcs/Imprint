package org.kdvcs.imprint.compat.jei.multiblock;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record MultiblockStructureInfo(
        Component title,
        ItemStack icon,
        ResourceLocation formedModel,
        List<MultiblockLayer> layers,
        List<Component> formedDescription,
        List<Component> guideDescription
) {
}