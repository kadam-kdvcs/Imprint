package org.kdvcs.imprint.client.sound;

import net.minecraft.client.Minecraft;
import org.kdvcs.imprint.blockentity.multiblock.ImprintCondenserBlockEntity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class ClientCondenserSoundManager {

    private static final Map<ImprintCondenserBlockEntity, ImprintCondenserSoundInstance> SOUNDS = new HashMap<>();
    public static void playIfNeeded(ImprintCondenserBlockEntity be) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.level == null) {
            return;
        }

        Iterator<Map.Entry<ImprintCondenserBlockEntity, ImprintCondenserSoundInstance>> iterator =
                SOUNDS.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<ImprintCondenserBlockEntity, ImprintCondenserSoundInstance> entry = iterator.next();

            ImprintCondenserBlockEntity currentBe = entry.getKey();
            ImprintCondenserSoundInstance sound = entry.getValue();

            if (currentBe.isRemoved()
                    || currentBe.getLevel() == null
                    || !minecraft.getSoundManager().isActive(sound)) {
                iterator.remove();
            }
        }

        if (SOUNDS.containsKey(be)) {
            return;
        }

        ImprintCondenserSoundInstance sound = new ImprintCondenserSoundInstance(be);
        SOUNDS.put(be, sound);
        minecraft.getSoundManager().play(sound);
    }
}