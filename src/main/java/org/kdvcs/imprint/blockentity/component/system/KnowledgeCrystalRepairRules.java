package org.kdvcs.imprint.blockentity.component.system;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.imprint.config.ImprintCommonConfig;
import org.kdvcs.imprint.init.ModBlocks;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class KnowledgeCrystalRepairRules {

    private static final Map<Block, Integer> DEFAULT_RULES = Map.of(
            ModBlocks.EXPERIENCE_VENT.get(), 6,
            Blocks.NETHERITE_BLOCK, 5
    );

    private static final Map<Block, Integer> CACHE = new HashMap<>();
    private static List<? extends String> lastRawRules = null;

    private KnowledgeCrystalRepairRules() {
    }

    public static int getRepairAmount(BlockState state) {
        refreshCacheIfNeeded();
        return CACHE.getOrDefault(state.getBlock(), 0);
    }

    public static int getRepairAmount(Block block) {
        refreshCacheIfNeeded();
        return CACHE.getOrDefault(block, 0);
    }

    public static Component getRepairBlockName(BlockState state) {
        return state.getBlock().getName();
    }

    private static void refreshCacheIfNeeded() {
        List<? extends String> rawRules = ImprintCommonConfig.KNOWLEDGE_CRYSTAL_REPAIR_BLOCKS.get();

        if (rawRules == lastRawRules || rawRules.equals(lastRawRules)) {
            return;
        }

        CACHE.clear();
        CACHE.putAll(DEFAULT_RULES);

        for (String rawRule : rawRules) {
            parseRule(rawRule);
        }

        lastRawRules = rawRules;
    }

    private static void parseRule(String rawRule) {
        String[] parts = rawRule.split(",");

        if (parts.length != 2) {
            return;
        }

        String blockIdText = parts[0].trim();
        String amountText = parts[1].trim();

        ResourceLocation blockId = ResourceLocation.tryParse(blockIdText);

        if (blockId == null) {
            return;
        }

        if (!BuiltInRegistries.BLOCK.containsKey(blockId)) {
            return;
        }

        int amount;

        try {
            amount = Integer.parseInt(amountText);
        } catch (NumberFormatException ignored) {
            return;
        }

        if (amount <= 0) {
            return;
        }

        Block block = BuiltInRegistries.BLOCK.get(blockId);
        CACHE.put(block, amount);
    }

}