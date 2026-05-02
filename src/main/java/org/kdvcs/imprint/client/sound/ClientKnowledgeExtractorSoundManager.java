package org.kdvcs.imprint.client.sound;

import net.minecraft.client.Minecraft;
import org.kdvcs.imprint.blockentity.multiblock.KnowledgeExtractorBlockEntity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class ClientKnowledgeExtractorSoundManager {

    private static final Map<KnowledgeExtractorBlockEntity, KnowledgeExtractorSoundInstance> SOUNDS = new HashMap<>();

    public static void playIfNeeded(KnowledgeExtractorBlockEntity be) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.level == null) {
            return;
        }

        Iterator<Map.Entry<KnowledgeExtractorBlockEntity, KnowledgeExtractorSoundInstance>> iterator =
                SOUNDS.entrySet().iterator();

        while (iterator.hasNext()) {
            var entry = iterator.next();

            KnowledgeExtractorBlockEntity currentBe = entry.getKey();
            KnowledgeExtractorSoundInstance sound = entry.getValue();

            if (currentBe.isRemoved()
                    || currentBe.getLevel() == null
                    || !minecraft.getSoundManager().isActive(sound)) {
                iterator.remove();
            }
        }

        if (SOUNDS.containsKey(be)) {
            return;
        }

        KnowledgeExtractorSoundInstance sound = new KnowledgeExtractorSoundInstance(be);
        SOUNDS.put(be, sound);
        minecraft.getSoundManager().play(sound);
    }
}