package org.kdvcs.imprint.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.compat.jei.knowledge.KnowledgeExtractorInfoCategory;
import org.kdvcs.imprint.compat.jei.knowledge.KnowledgeExtractorInfoRecipe;
import org.kdvcs.imprint.compat.jei.multiblock.KnowledgeExtractorStructureInfo;
import org.kdvcs.imprint.compat.jei.multiblock.MultiblockStructureCategory;
import org.kdvcs.imprint.init.ModBlocks;
import org.kdvcs.imprint.recipe.KnowledgeExtractorRecipe;

import java.util.List;

@JeiPlugin
public class ImprintJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID =
            new ResourceLocation(Imprint.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var guiHelper = registration.getJeiHelpers().getGuiHelper();

        registration.addRecipeCategories(
                new MultiblockStructureCategory(guiHelper),
                new KnowledgeExtractorInfoCategory(guiHelper)
        );

    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();

        registration.addRecipes(
                MultiblockStructureCategory.TYPE,
                List.of(KnowledgeExtractorStructureInfo.create())
        );

        registration.addRecipes(
                KnowledgeExtractorInfoCategory.TYPE,
                List.of(
                        KnowledgeExtractorInfoRecipe.create(
                                new ItemStack(ModBlocks.KNOWLEDGE_EXTRACTOR.get())
                        )
                )
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                new ItemStack(ModBlocks.KNOWLEDGE_EXTRACTOR.get()),
                MultiblockStructureCategory.TYPE,
                KnowledgeExtractorInfoCategory.TYPE
        );
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {

    }

}