package org.kdvcs.imprint.client.sound;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.imprint.block.machine.base.AbstractMultiblockMachineBlock;
import org.kdvcs.imprint.blockentity.multiblock.KnowledgeExtractorBlockEntity;
import org.kdvcs.imprint.init.ModSounds;

public class KnowledgeExtractorSoundInstance extends AbstractTickableSoundInstance {

    private final KnowledgeExtractorBlockEntity be;

    public KnowledgeExtractorSoundInstance(KnowledgeExtractorBlockEntity be) {
        super(ModSounds.KNOWLEDGE_EXTRACTOR.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());

        this.be = be;
        this.looping = true;
        this.delay = 0;

        this.volume = 0.8f;
        this.pitch = 1.0f;

        this.x = be.getBlockPos().getX() + 0.5;
        this.y = be.getBlockPos().getY() + 0.5;
        this.z = be.getBlockPos().getZ() + 0.5;
    }

    @Override
    public void tick() {
        if (be.isRemoved() || be.getLevel() == null) {
            stop();
            return;
        }

        BlockState state = be.getBlockState();

        if (!state.hasProperty(AbstractMultiblockMachineBlock.WORKING)
                || !state.getValue(AbstractMultiblockMachineBlock.WORKING)) {
            stop();
            return;
        }

        this.x = be.getBlockPos().getX() + 0.5;
        this.y = be.getBlockPos().getY() + 0.5;
        this.z = be.getBlockPos().getZ() + 0.5;
    }
}