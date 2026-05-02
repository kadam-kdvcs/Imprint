package org.kdvcs.imprint.compat.jei.knowledge;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public record KnowledgeExtractorInfoRecipe(
        ItemStack icon,
        List<KnowledgeExtractorInfoPage> pages
) {
    public static KnowledgeExtractorInfoRecipe create(ItemStack icon) {
        return new KnowledgeExtractorInfoRecipe(
                icon,
                List.of(
                        KnowledgeExtractorInfoPage.OVERVIEW,
                        KnowledgeExtractorInfoPage.OUTPUT_RULE,
                        KnowledgeExtractorInfoPage.BOTTLING,
                        KnowledgeExtractorInfoPage.MODULES
                )
        );
    }
}