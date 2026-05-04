package org.kdvcs.imprint.event;

import net.minecraft.world.level.Level;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.kdvcs.imprint.ritual.RitualProtectionManager;

public final class RitualProtectionEvents {

    private RitualProtectionEvents() {
    }

    @SubscribeEvent
    public static void onBreakBlock(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof Level level)) {
            return;
        }

        if (RitualProtectionManager.isProtectedDuringRitual(level, event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();

        if (level.isClientSide()) {
            return;
        }

        event.getAffectedBlocks().removeIf(pos ->
                RitualProtectionManager.isProtectedDuringRitual(level, pos)
        );
    }
}