package org.kdvcs.imprint.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.block.component.AltarBaseBlock;
import org.kdvcs.imprint.block.component.KnowledgeCrystalBlock;
import org.kdvcs.imprint.block.component.ScholarlyInsightCourtBlock;
import org.kdvcs.imprint.block.interface_node.StructureInterfaceNodeBlock;
import org.kdvcs.imprint.block.machine.FormedStructurePlaceholderBlock;
import org.kdvcs.imprint.block.machine.ImprintCondenserBlock;
import org.kdvcs.imprint.block.machine.KnowledgeExtractorBlock;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Imprint.MODID);

    public static final RegistryObject<Block> IMPRINT_ASSEMBLY =
            registerBlock("imprint_assembly",
                    () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                            .requiresCorrectToolForDrops()
                            .strength(4f)
                    ));

    public static final RegistryObject<Block> MACHINE_CASING =
            registerBlock("machine_casing",
                    () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                            .noLootTable()
                    ));

    public static final RegistryObject<Block> EXPERIENCE_VENT =
            registerBlock("experience_vent",
                    () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)
                            .requiresCorrectToolForDrops()
                            .strength(2f)
                    ));

    public static final RegistryObject<Block> ACCELERATOR =
            registerBlock("accelerator",
                    () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)
                            .requiresCorrectToolForDrops()
                            .strength(2f)
                    ));

    public static final RegistryObject<Block> AWAKENING_BOOKSHELF =
            registerBlock("awakening_bookshelf",
                    () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)
                            .requiresCorrectToolForDrops()
                            .strength(3f)
                    ));

    public static final RegistryObject<Block> DEPLETED_KNOWLEDGE_STONE =
            registerBlock("depleted_knowledge_stone",
                    () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)
                            .requiresCorrectToolForDrops()
                            .strength(2f)
                    ));

    public static final RegistryObject<Block> STRUCTURE_INTERFACE_NODE =
            registerBlock("structure_interface_node", StructureInterfaceNodeBlock::new);

    public static final RegistryObject<Block> KNOWLEDGE_CRYSTAL =
            registerBlockWithoutItem("knowledge_crystal", KnowledgeCrystalBlock::new);

    public static final RegistryObject<Block> IMPRINT_CONDENSER =
            registerBlock("imprint_condenser", ImprintCondenserBlock::new);

    public static final RegistryObject<Block> KNOWLEDGE_EXTRACTOR =
            registerBlock("knowledge_extractor", KnowledgeExtractorBlock::new);

    public static final RegistryObject<Block> ALTAR_BASE =
            registerBlock("altar_base", AltarBaseBlock::new);

    public static final RegistryObject<Block> SCHOLARLY_INSIGHT_COURT =
            registerBlock("scholarly_insight_court", ScholarlyInsightCourtBlock::new);

    //  this is only for the multiblock structure
    public static final RegistryObject<Block> KNOWLEDGE_EXTRACTOR_FORMED = BLOCKS.register(
            "knowledge_extractor_formed",
            () -> new Block(BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .noLootTable()
                    .strength(-1.0F, 3600000.0F))
    );
    public static final RegistryObject<Block> KNOWLEDGE_EXTRACTOR_FORMED_WORKING = BLOCKS.register(
            "knowledge_extractor_formed_working",
            () -> new Block(BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .noLootTable()
                    .strength(-1.0F, 3600000.0F))
    );
    public static final RegistryObject<Block> FORMED_STRUCTURE_PLACEHOLDER =
            BLOCKS.register("formed_structure_placeholder", FormedStructurePlaceholderBlock::new);

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block){
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block){
        return ModItems.ITEMS.register(
                name,
                () -> new BlockItem(block.get(), new Item.Properties())
        );
    }

    private static <T extends Block> RegistryObject<T> registerBlockWithoutItem(String name, Supplier<T> block) {
        return BLOCKS.register(name, block);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}