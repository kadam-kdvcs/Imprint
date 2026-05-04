package org.kdvcs.imprint.block.component;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ScholarlyInsightCourtBlock extends Block {

    public ScholarlyInsightCourtBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(4.0F, 12.0F)
                .sound(SoundType.DEEPSLATE)
                .requiresCorrectToolForDrops()
        );
    }
}