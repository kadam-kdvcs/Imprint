package org.kdvcs.imprint.compat.jei.multiblock;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.init.ModBlocks;

import java.util.List;

public final class KnowledgeExtractorStructureInfo {

    private static final ResourceLocation FORMED_MODEL =
            new ResourceLocation(Imprint.MODID, "block/knowledge_extractor_formed");

    private KnowledgeExtractorStructureInfo() {
    }

    public static MultiblockStructureInfo create() {
        return new MultiblockStructureInfo(
                Component.translatable("jei.imprint.knowledge_extractor.title"),
                new ItemStack(ModBlocks.KNOWLEDGE_EXTRACTOR.get()),
                FORMED_MODEL,
                List.of(
                        layerMinusOne(),
                        layerZero()
                ),
                List.of(
                        Component.translatable("jei.imprint.knowledge_extractor.formed.desc.1"),
                        Component.translatable("jei.imprint.knowledge_extractor.formed.desc.2")
                ),
                List.of(
                        Component.translatable("jei.imprint.knowledge_extractor.guide.desc.1"),
                        Component.translatable("jei.imprint.knowledge_extractor.guide.desc.2")
                )
        );
    }

    private static MultiblockLayer layerMinusOne() {
        return new MultiblockLayer(
                -1,
                1,
                Component.translatable("jei.imprint.layer", 1),
                List.of(
                        baseCell(-1, -1, new ItemStack(Blocks.OBSIDIAN), true),
                        baseCell(0, -1, new ItemStack(Blocks.LAPIS_BLOCK), true),
                        baseCell(1, -1, new ItemStack(Blocks.OBSIDIAN), true),

                        baseCell(-1, 0, new ItemStack(Blocks.LAPIS_BLOCK), true),
                        baseCell(0, 0, new ItemStack(Blocks.OBSIDIAN), false),
                        baseCell(1, 0, new ItemStack(Blocks.LAPIS_BLOCK), true),

                        baseCell(-1, 1, new ItemStack(Blocks.OBSIDIAN), true),
                        baseCell(0, 1, new ItemStack(Blocks.LAPIS_BLOCK), true),
                        baseCell(1, 1, new ItemStack(Blocks.OBSIDIAN), true)
                )
        );
    }

    private static MultiblockLayer layerZero() {
        return new MultiblockLayer(
                0,
                2,
                Component.translatable("jei.imprint.layer", 2),
                List.of(
                        normalCell(-1, -1, new ItemStack(ModBlocks.AWAKENING_BOOKSHELF.get())),
                        normalCell(0, -1, new ItemStack(Blocks.AMETHYST_BLOCK)),
                        normalCell(1, -1, new ItemStack(ModBlocks.AWAKENING_BOOKSHELF.get())),

                        normalCell(-1, 0, new ItemStack(Blocks.AMETHYST_BLOCK)),
                        controllerCell(),
                        normalCell(1, 0, new ItemStack(Blocks.AMETHYST_BLOCK)),

                        normalCell(-1, 1, new ItemStack(ModBlocks.AWAKENING_BOOKSHELF.get())),
                        normalCell(0, 1, new ItemStack(Blocks.AMETHYST_BLOCK)),
                        normalCell(1, 1, new ItemStack(ModBlocks.AWAKENING_BOOKSHELF.get()))
                )
        );
    }

    private static MultiblockCell baseCell(int x, int z, ItemStack stack, boolean replaceable) {
        return new MultiblockCell(
                x,
                -1,
                z,
                stack,
                replaceable,
                replaceable
                        ? List.of(
                        new ItemStack(ModBlocks.ACCELERATOR.get()),
                        new ItemStack(ModBlocks.EXPERIENCE_VENT.get())
                )
                        : List.of(),
                replaceable
                        ? Component.translatable("jei.imprint.knowledge_extractor.replaceable")
                        : Component.empty()
        );
    }

    private static MultiblockCell normalCell(int x, int z, ItemStack stack) {
        return new MultiblockCell(
                x,
                0,
                z,
                stack,
                false,
                List.of(),
                Component.empty()
        );
    }

    private static MultiblockCell controllerCell() {
        return new MultiblockCell(
                0,
                0,
                0,
                new ItemStack(ModBlocks.KNOWLEDGE_EXTRACTOR.get()),
                false,
                List.of(),
                Component.translatable("jei.imprint.controller")
        );
    }
}