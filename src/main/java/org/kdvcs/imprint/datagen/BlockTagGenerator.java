package org.kdvcs.imprint.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.init.ModBlocks;

import java.util.concurrent.CompletableFuture;

public class BlockTagGenerator extends BlockTagsProvider {
    public BlockTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                               @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Imprint.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.IMPRINT_ASSEMBLY.get(),
                        ModBlocks.IMPRINT_CONDENSER.get(),
                        ModBlocks.KNOWLEDGE_EXTRACTOR.get(),
                        ModBlocks.EXPERIENCE_VENT.get(),
                        ModBlocks.ACCELERATOR.get(),
                        ModBlocks.KNOWLEDGE_CRYSTAL.get(),
                        ModBlocks.SCHOLARLY_INSIGHT_COURT.get(),
                        ModBlocks.ALTAR_BASE.get(),
                        ModBlocks.AWAKENING_BOOKSHELF.get(),
                        ModBlocks.DEPLETED_KNOWLEDGE_STONE.get(),
                        ModBlocks.STRUCTURE_INTERFACE_NODE.get());

        this.tag(BlockTags.NEEDS_STONE_TOOL)
                .add(ModBlocks.KNOWLEDGE_CRYSTAL.get(),
                        ModBlocks.ALTAR_BASE.get(),
                        ModBlocks.AWAKENING_BOOKSHELF.get());

        this.tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(ModBlocks.IMPRINT_ASSEMBLY.get(),
                        ModBlocks.IMPRINT_CONDENSER.get(),
                        ModBlocks.KNOWLEDGE_EXTRACTOR.get(),
                        ModBlocks.EXPERIENCE_VENT.get(),
                        ModBlocks.DEPLETED_KNOWLEDGE_STONE.get(),
                        ModBlocks.ACCELERATOR.get(),
                        ModBlocks.SCHOLARLY_INSIGHT_COURT.get(),
                        ModBlocks.STRUCTURE_INTERFACE_NODE.get());

    }

}
