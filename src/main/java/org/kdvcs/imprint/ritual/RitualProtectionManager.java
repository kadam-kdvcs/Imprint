package org.kdvcs.imprint.ritual;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.kdvcs.imprint.blockentity.multiblock.altar_base.AltarBaseBlockEntity;

public final class RitualProtectionManager {

    private RitualProtectionManager() {
    }

    public static boolean isProtectedDuringRitual(Level level, BlockPos pos) {
        if (level == null || level.isClientSide()) {
            return false;
        }

        int radius = 8;

        BlockPos min = pos.offset(-radius, -4, -radius);
        BlockPos max = pos.offset(radius, 4, radius);

        for (BlockPos checkPos : BlockPos.betweenClosed(min, max)) {
            if (level.getBlockEntity(checkPos) instanceof AltarBaseBlockEntity altar
                    && altar.isProcessing()
                    && altar.isInsideRitualProtectionArea(pos)) {
                return true;
            }
        }

        return false;
    }
}