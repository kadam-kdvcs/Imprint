package org.kdvcs.imprint.client.sound;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.imprint.block.machine.ImprintCondenserBlock;
import org.kdvcs.imprint.blockentity.multiblock.ImprintCondenserBlockEntity;
import org.kdvcs.imprint.init.ModSounds;

public class ImprintCondenserSoundInstance extends AbstractTickableSoundInstance {

    private final ImprintCondenserBlockEntity be;

    public ImprintCondenserSoundInstance(ImprintCondenserBlockEntity be) {
        super(ModSounds.IMPRINT_CONDENSER.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());

        this.be = be;
        this.looping = true;
        this.delay = 0;
        this.volume = 1.0f;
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

        if (!state.hasProperty(ImprintCondenserBlock.WORKING)
                || !state.getValue(ImprintCondenserBlock.WORKING)) {
            stop();
            return;
        }

        this.x = be.getBlockPos().getX() + 0.5;
        this.y = be.getBlockPos().getY() + 0.5;
        this.z = be.getBlockPos().getZ() + 0.5;
    }
}