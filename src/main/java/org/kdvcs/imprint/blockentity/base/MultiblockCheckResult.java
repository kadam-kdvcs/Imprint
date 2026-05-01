package org.kdvcs.imprint.blockentity.base;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

public record MultiblockCheckResult(
        boolean valid,
        BlockPos offset,
        Block expected,
        Block actual
) {
}