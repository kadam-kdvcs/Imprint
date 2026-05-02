package org.kdvcs.imprint.compat.jei.multiblock;

import net.minecraft.network.chat.Component;

import java.util.List;

public record MultiblockLayer(
        int y,
        int displayLayer,
        Component title,
        List<MultiblockCell> cells
) {
}