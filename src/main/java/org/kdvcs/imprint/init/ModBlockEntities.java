package org.kdvcs.imprint.init;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.blockentity.component.KnowledgeCrystalBlockEntity;
import org.kdvcs.imprint.blockentity.interface_node.StructureInterfaceNodeBlockEntity;
import org.kdvcs.imprint.blockentity.multiblock.altar_base.AltarBaseBlockEntity;
import org.kdvcs.imprint.blockentity.multiblock.FormedStructurePlaceholderBlockEntity;
import org.kdvcs.imprint.blockentity.multiblock.ImprintCondenserBlockEntity;
import org.kdvcs.imprint.blockentity.multiblock.KnowledgeExtractorBlockEntity;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Imprint.MODID);

    public static final RegistryObject<BlockEntityType<StructureInterfaceNodeBlockEntity>>
            STRUCTURE_INTERFACE_NODE_BE =
            BLOCK_ENTITIES.register("structure_interface_be", () ->

                    BlockEntityType.Builder.of(
                            StructureInterfaceNodeBlockEntity::new,
                            ModBlocks.STRUCTURE_INTERFACE_NODE.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<ImprintCondenserBlockEntity>>
            IMPRINT_CONDENSER_BE =
            BLOCK_ENTITIES.register("imprint_condenser_be", () ->

                    BlockEntityType.Builder.of(
                            ImprintCondenserBlockEntity::new,
                            ModBlocks.IMPRINT_CONDENSER.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<KnowledgeExtractorBlockEntity>>
            KNOWLEDGE_EXTRACTOR_BE =
            BLOCK_ENTITIES.register("knowledge_extractor_be", () ->

                    BlockEntityType.Builder.of(
                            KnowledgeExtractorBlockEntity::new,
                            ModBlocks.KNOWLEDGE_EXTRACTOR.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<FormedStructurePlaceholderBlockEntity>> FORMED_STRUCTURE_PLACEHOLDER_BE =
            BLOCK_ENTITIES.register("formed_structure_placeholder_be",
                    () -> BlockEntityType.Builder.of(
                            FormedStructurePlaceholderBlockEntity::new,
                            ModBlocks.FORMED_STRUCTURE_PLACEHOLDER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<KnowledgeCrystalBlockEntity>> KNOWLEDGE_CRYSTAL_BE =
            BLOCK_ENTITIES.register("knowledge_crystal_be",
                    () -> BlockEntityType.Builder.of(
                            KnowledgeCrystalBlockEntity::new,
                            ModBlocks.KNOWLEDGE_CRYSTAL.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<AltarBaseBlockEntity>> ALTAR_BASE_BE =
            BLOCK_ENTITIES.register("altar_base",
                    () -> BlockEntityType.Builder.of(
                            AltarBaseBlockEntity::new,
                            ModBlocks.ALTAR_BASE.get()
                    ).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}