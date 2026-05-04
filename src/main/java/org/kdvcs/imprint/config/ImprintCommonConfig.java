package org.kdvcs.imprint.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class ImprintCommonConfig {

    public static final ForgeConfigSpec COMMON_SPEC;

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> KNOWLEDGE_CRYSTAL_REPAIR_BLOCKS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("knowledge_crystal");

        KNOWLEDGE_CRYSTAL_REPAIR_BLOCKS = builder
                .comment(
                        "Blocks that repair a Knowledge Crystal when placed below it.",
                        "Format: \"namespace:block_id,repair_amount\"",
                        "Example: \"minecraft:netherite_block,5\""
                )
                .defineListAllowEmpty(
                        List.of("knowledge_crystal_repair_blocks"),
                        List.of(),
                        value -> value instanceof String str && str.contains(",")
                );

        builder.pop();

        COMMON_SPEC = builder.build();
    }
}