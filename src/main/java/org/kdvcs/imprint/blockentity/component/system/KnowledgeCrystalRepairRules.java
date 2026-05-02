package org.kdvcs.imprint.blockentity.component.system;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.imprint.init.ModBlocks;

import java.util.Map;

public final class KnowledgeCrystalRepairRules {

    private static final Map<Block, Integer> REPAIR_BLOCKS = Map.of(
            ModBlocks.EXPERIENCE_VENT.get(), 6,
            Blocks.NETHERITE_BLOCK, 5
    );

    private KnowledgeCrystalRepairRules() {
    }

    public static int getRepairAmount(BlockState state) {
        return REPAIR_BLOCKS.getOrDefault(state.getBlock(), 0);
    }
}