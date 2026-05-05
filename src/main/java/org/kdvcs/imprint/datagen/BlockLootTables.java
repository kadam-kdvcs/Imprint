package org.kdvcs.imprint.datagen;

import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.imprint.init.ModBlocks;

import java.util.Set;

public class BlockLootTables extends BlockLootSubProvider {
    public BlockLootTables() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {

        //dropSelf
        this.dropSelf(ModBlocks.IMPRINT_ASSEMBLY.get());
        this.dropSelf(ModBlocks.IMPRINT_CONDENSER.get());
        this.dropSelf(ModBlocks.KNOWLEDGE_EXTRACTOR.get());
        this.dropSelf(ModBlocks.EXPERIENCE_VENT.get());
        this.dropSelf(ModBlocks.ACCELERATOR.get());
        this.dropSelf(ModBlocks.KNOWLEDGE_CRYSTAL.get());
        this.dropSelf(ModBlocks.SCHOLARLY_INSIGHT_COURT.get());
        this.dropSelf(ModBlocks.ALTAR_BASE.get());
        this.dropSelf(ModBlocks.AWAKENING_BOOKSHELF.get());
        this.dropSelf(ModBlocks.DEPLETED_KNOWLEDGE_STONE.get());
        this.dropSelf(ModBlocks.STRUCTURE_INTERFACE_NODE.get());

    }

    protected LootTable.Builder createCopperLikeOreDrops(Block p_251306_, Item item) {
        return createSilkTouchDispatchTable(p_251306_,
                this.applyExplosionDecay(p_251306_,
                        LootItem.lootTableItem(item)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F)))
                                .apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE))));
    }

    protected LootTable.Builder createUniqueOreDrops(Block p_251306_, Item item) {
        return createSilkTouchDispatchTable(p_251306_,
                this.applyExplosionDecay(p_251306_,
                        LootItem.lootTableItem(item)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                                .apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(RegistryObject::get)::iterator;
    }
}
